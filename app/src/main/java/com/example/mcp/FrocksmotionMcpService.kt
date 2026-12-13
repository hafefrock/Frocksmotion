package com.example.mcp

import android.os.Build
import com.example.studio.StudioLiveBridge
import com.example.studio.data.StudioJson

class FrocksmotionMcpService : McpBoundService() {

    override val connectorId: String = "frocksmotion"

    override val appVersion: String
        get() = runCatching {
            val info = packageManager.getPackageInfo(packageName, 0)
            info.versionName ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode.toString()
            } else {
                "1.0"
            }
        }.getOrDefault("1.0")

    override fun onCreate() {
        super.onCreate()
        StudioLiveBridge.bindAppContext(applicationContext)
    }

    override fun toolDescriptors(): StudioJson.JsonObj = FrocksmotionMcpSchemas.buildToolDescriptors()

    override suspend fun executeTool(
        toolName: String,
        arguments: StudioJson.JsonObj,
        callerPackages: List<String>
    ): StudioJson.JsonObj = FrocksmotionMcpToolEngine.executeTool(
        context = applicationContext,
        callerPackages = callerPackages,
        toolName = toolName,
        arguments = arguments
    )
}
