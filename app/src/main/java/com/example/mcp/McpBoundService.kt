package com.example.mcp

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Process
import com.example.studio.data.StudioJson
import io.github.hafefrock.mcpbase.connector.IMcpConnector
import io.github.hafefrock.mcpbase.connector.IMcpToolListListener
import io.github.hafefrock.mcpbase.connector.IMcpToolResultCallback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet

/**
 * Base BoundService compliant with McpBase External Connector Contract v1.
 * Supports coroutine cancellation, caller verification, and Binder size limits.
 */
abstract class McpBoundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val jobs = ConcurrentHashMap<String, Job>()
    private val listeners = CopyOnWriteArraySet<IMcpToolListListener>()

    protected abstract val connectorId: String
    protected open val appVersion: String = "1.0"

    protected abstract fun toolDescriptors(): StudioJson.JsonObj

    protected abstract suspend fun executeTool(
        toolName: String,
        arguments: StudioJson.JsonObj,
        callerPackages: List<String>
    ): StudioJson.JsonObj

    protected open fun isCallerAllowed(callingUid: Int): Boolean {
        if (callingUid == Process.myUid()) return true
        val pkgs = runCatching { packageManager.getPackagesForUid(callingUid)?.toList() }
            .getOrNull().orEmpty()
        return pkgs.any { pkg ->
            pkg == "com.termux" ||
                pkg.startsWith("com.termux.") ||
                pkg.contains("mcpbase") ||
                pkg.contains("cyberorg")
        }
    }

    private fun resolveCallerPackages(callingUid: Int): List<String> {
        return runCatching { packageManager.getPackagesForUid(callingUid)?.toList() }
            .getOrNull().orEmpty()
    }

    private fun requireAllowedCaller(): Int {
        val uid = Binder.getCallingUid()
        if (!isCallerAllowed(uid)) {
            throw SecurityException("Caller tidak diizinkan mengakses connector.")
        }
        return uid
    }

    private val binder = object : IMcpConnector.Stub() {
        override fun getContractVersion(): Int {
            requireAllowedCaller()
            return CONTRACT_VERSION
        }

        override fun listTools(): String {
            requireAllowedCaller()
            val obj = toolDescriptors().apply {
                put("contractVersion", CONTRACT_VERSION)
            }
            return obj.toJsonString()
        }

        override fun getStatus(): String {
            requireAllowedCaller()
            return StudioJson.JsonObj().apply {
                put("available", true)
                put("appVersion", appVersion)
                put("contractVersion", CONTRACT_VERSION)
            }.toJsonString()
        }

        override fun callTool(
            requestId: String,
            toolName: String,
            argumentsJson: String,
            callback: IMcpToolResultCallback
        ) {
            val uid = requireAllowedCaller()
            require(requestId.isNotBlank()) { "requestId wajib diisi" }
            require(argumentsJson.toByteArray(Charsets.UTF_8).size <= MAX_ARGUMENTS_BYTES) {
                "argumentsJson melebihi batas 64 KiB"
            }
            val callerPkgs = resolveCallerPackages(uid)

            val newJob = serviceScope.launch {
                val resultObj = try {
                    val parsedArgs = if (argumentsJson.isBlank()) {
                        StudioJson.JsonObj()
                    } else {
                        StudioJson.parseObject(argumentsJson)
                    }
                    executeTool(toolName.trim().lowercase(), parsedArgs, callerPkgs)
                } catch (_: CancellationException) {
                    errorResult("TIMEOUT", "Eksekusi tool dibatalkan atau melebihi batas waktu.")
                } catch (iae: IllegalArgumentException) {
                    errorResult("INVALID_ARGUMENTS", iae.message ?: "Argumen tool tidak valid.")
                } catch (_: Exception) {
                    errorResult("APP_EXCEPTION", "Aplikasi gagal menjalankan tool.")
                }

                val safePayload = ensureMaxResultBytes(resultObj)
                try {
                    callback.onToolResult(requestId, safePayload)
                } finally {
                    jobs.remove(requestId)
                }
            }

            jobs.put(requestId, newJob)?.cancel()
        }

        override fun cancelTool(requestId: String): Boolean {
            requireAllowedCaller()
            val active = jobs.remove(requestId) ?: return false
            active.cancel()
            return true
        }

        override fun registerToolListListener(listener: IMcpToolListListener) {
            requireAllowedCaller()
            listeners += listener
        }

        override fun unregisterToolListListener(listener: IMcpToolListListener) {
            requireAllowedCaller()
            listeners -= listener
        }
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onDestroy() {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        listeners.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    protected fun notifyToolListChanged() {
        listeners.forEach { listener -> runCatching { listener.onToolListChanged() } }
    }

    private fun ensureMaxResultBytes(obj: StudioJson.JsonObj): String {
        val encoded = obj.toJsonString()
        if (encoded.toByteArray(Charsets.UTF_8).size <= MAX_RESULT_BYTES) {
            return encoded
        }
        return errorResult(
            "INTERNAL_ERROR",
            "Ukuran respons melebihi batas Binder 256 KiB; gunakan filter atau ringkasan lebih kecil."
        ).toJsonString()
    }

    companion object {
        const val CONTRACT_VERSION = 1
        const val MAX_LIST_TOOLS_BYTES = 64 * 1024
        const val MAX_ARGUMENTS_BYTES = 64 * 1024
        const val MAX_RESULT_BYTES = 256 * 1024

        fun successResult(
            text: String,
            structuredContent: StudioJson.JsonObj? = null,
            resourceLinks: List<StudioJson.JsonObj> = emptyList()
        ): StudioJson.JsonObj = StudioJson.JsonObj().apply {
            val contentArr = StudioJson.JsonArr().apply {
                put(StudioJson.JsonObj().apply {
                    put("type", "text")
                    put("text", text)
                })
                resourceLinks.forEach { put(it) }
            }
            put("content", contentArr)
            if (structuredContent != null) {
                put("structuredContent", structuredContent)
            }
            put("isError", false)
        }

        fun errorResult(code: String, message: String): StudioJson.JsonObj = StudioJson.JsonObj().apply {
            put("content", StudioJson.JsonArr().apply {
                put(StudioJson.JsonObj().apply {
                    put("type", "text")
                    put("text", message)
                })
            })
            put("isError", true)
            put("error", StudioJson.JsonObj().apply {
                put("code", code)
                put("message", message)
            })
        }
    }
}
