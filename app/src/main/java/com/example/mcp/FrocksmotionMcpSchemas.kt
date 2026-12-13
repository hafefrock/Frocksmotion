package com.example.mcp

import com.example.studio.data.StudioJson

/**
 * Generates compact JSON Schema descriptors (< 64 KiB) for all FROCKSMOTION MCP tools.
 * Uses only McpBase v1 supported JSON Schema keywords (no $ref) and local names without prefix.
 */
object FrocksmotionMcpSchemas {

    fun buildToolDescriptors(): StudioJson.JsonObj {
        val tools = StudioJson.JsonArr().apply {
            put(
                tool(
                    name = "ping",
                    description = "Cek status FROCKSMOTION Studio, proyek aktif, dan ringkasan kapasitas katalog.",
                    schema = objSchema(additionalProps = false)
                )
            )
            put(
                tool(
                    name = "get_schema_overview",
                    description = "Ambil panduan lengkap schema JSON blueprint v1, rentang parameter, format warna, dan struktur track.",
                    schema = objSchema(additionalProps = false)
                )
            )
            put(
                tool(
                    name = "get_catalog",
                    description = "Ambil daftar ID & nama katalog resmi FROCKSMOTION per kategori agar tetap di bawah batas payload.",
                    schema = objSchema(
                        props = mapOf(
                            "category" to enumProp(
                                "Kategori katalog yang diminta.",
                                listOf(
                                    "video_fx",
                                    "camera_fx",
                                    "color_fx",
                                    "fonts",
                                    "text_animations",
                                    "text_presets",
                                    "clip_animations",
                                    "transitions",
                                    "overlay_shapes",
                                    "beats",
                                    "gradients"
                                )
                            ),
                            "family" to strProp("Opsional filter family efek (mis. retro, glitch, zoom, shake, cinema, neon)."),
                            "query" to strProp("Opsional kata kunci pencarian ID atau nama."),
                            "offset" to intProp("Mulai indeks item (default 0).", min = 0),
                            "limit" to intProp("Jumlah maksimum item (1..120, default 105).", min = 1, max = 120)
                        ),
                        required = listOf("category"),
                        additionalProps = false
                    )
                )
            )
            put(
                tool(
                    name = "list_projects",
                    description = "Daftar seluruh draft proyek tersimpan beserta rasio, durasi, ringkasan track, dan status aktif.",
                    schema = objSchema(additionalProps = false)
                )
            )
            put(
                tool(
                    name = "get_project_state",
                    description = "Baca isi lengkap proyek aktif (atau projectId tertentu): klip galeri, durasi, mediaPath, teks, efek, overlay, audio, dan keyframe.",
                    schema = objSchema(
                        props = mapOf(
                            "projectId" to strProp("Opsional ID draft; kosongkan untuk proyek yang sedang dibuka."),
                            "compact" to boolProp("Jika true, ringkas keyframe agar lebih hemat byte.")
                        ),
                        additionalProps = false
                    )
                )
            )
            put(
                tool(
                    name = "create_project",
                    description = "Buat proyek baru di Studio dari 0, dari starterTemplate neon_velocity, atau langsung dari objek blueprint JSON.",
                    schema = objSchema(
                        props = mapOf(
                            "title" to strProp("Judul proyek baru."),
                            "aspectRatio" to enumProp(
                                "Rasio kanvas awal.",
                                listOf("LANDSCAPE_16_9", "PORTRAIT_9_16", "SQUARE_1_1", "CINEMATIC")
                            ),
                            "starterTemplate" to enumProp(
                                "Opsional template siap pakai.",
                                listOf("empty", "neon_velocity")
                            ),
                            "blueprint" to StudioJson.JsonObj().apply {
                                put("type", "object")
                                put("description", "Opsional blueprint lengkap (format schemaVersion 1 atau snapshot langsung).")
                            }
                        ),
                        additionalProps = false
                    )
                )
            )
            put(
                tool(
                    name = "open_project",
                    description = "Buka draft proyek tersimpan di editor Studio berdasarkan projectId.",
                    schema = objSchema(
                        props = mapOf(
                            "projectId" to strProp("ID proyek dari list_projects.")
                        ),
                        required = listOf("projectId"),
                        additionalProps = false
                    )
                )
            )
            put(
                tool(
                    name = "apply_blueprint",
                    description = "Terapkan blueprint JSON lengkap ke proyek aktif (mendukung Undo) atau buka sebagai draft baru.",
                    schema = objSchema(
                        props = mapOf(
                            "blueprint" to StudioJson.JsonObj().apply {
                                put("type", "object")
                                put("description", "Objek JSON blueprint (schemaVersion 1 atau snapshot langsung).")
                            },
                            "asNewProject" to boolProp("true = buat draft baru, false = perbarui proyek aktif dengan Undo.")
                        ),
                        required = listOf("blueprint"),
                        additionalProps = false
                    )
                )
            )
            put(
                tool(
                    name = "patch_timeline",
                    description = "Edit presisi per elemen tanpa menulis ulang seluruh JSON: tambah/ubah/hapus teks, efek, overlay, audio beat, update klip galeri, rasio, atau seek.",
                    schema = objSchema(
                        props = mapOf(
                            "action" to enumProp(
                                "Operasi yang dijalankan pada proyek aktif.",
                                listOf(
                                    "set_aspect_ratio",
                                    "upsert_text",
                                    "delete_text",
                                    "upsert_effect",
                                    "delete_effect",
                                    "upsert_overlay",
                                    "delete_overlay",
                                    "update_clip",
                                    "add_beat",
                                    "delete_audio",
                                    "seek"
                                )
                            ),
                            "payload" to StudioJson.JsonObj().apply {
                                put("type", "object")
                                put("description", "Parameter sesuai action: mis. id/text/fontId/effectId/startMs/endMs/keyframes/aspectRatio/timeMs.")
                            }
                        ),
                        required = listOf("action", "payload"),
                        additionalProps = false
                    )
                )
            )
            put(
                tool(
                    name = "export_video",
                    description = "Render komposisi aktif ke file MP4 dan kembalikan URI content:// yang aman dibaca oleh MCP host.",
                    schema = objSchema(
                        props = mapOf(
                            "resolution" to enumProp("Resolusi render.", listOf("720p", "1080p")),
                            "fps" to enumProp("Frame rate render.", listOf("30", "60"))
                        ),
                        additionalProps = false
                    )
                )
            )
        }
        return StudioJson.JsonObj().apply {
            put("tools", tools)
        }
    }

    private fun tool(
        name: String,
        description: String,
        schema: StudioJson.JsonObj
    ): StudioJson.JsonObj = StudioJson.JsonObj().apply {
        put("name", name)
        put("description", description)
        put("inputSchema", schema)
    }

    private fun objSchema(
        props: Map<String, StudioJson.JsonObj> = emptyMap(),
        required: List<String> = emptyList(),
        additionalProps: Boolean = true
    ): StudioJson.JsonObj = StudioJson.JsonObj().apply {
        put("type", "object")
        if (props.isNotEmpty()) {
            put("properties", StudioJson.JsonObj().apply {
                props.forEach { (k, v) -> put(k, v) }
            })
        }
        if (required.isNotEmpty()) {
            put("required", StudioJson.JsonArr().apply { required.forEach { put(it) } })
        }
        put("additionalProperties", additionalProps)
    }

    private fun strProp(desc: String): StudioJson.JsonObj = StudioJson.JsonObj().apply {
        put("type", "string")
        put("description", desc)
    }

    private fun boolProp(desc: String): StudioJson.JsonObj = StudioJson.JsonObj().apply {
        put("type", "boolean")
        put("description", desc)
    }

    private fun intProp(desc: String, min: Int? = null, max: Int? = null): StudioJson.JsonObj =
        StudioJson.JsonObj().apply {
            put("type", "integer")
            put("description", desc)
            if (min != null) put("minimum", min)
            if (max != null) put("maximum", max)
        }

    private fun enumProp(desc: String, values: List<String>): StudioJson.JsonObj =
        StudioJson.JsonObj().apply {
            put("type", "string")
            put("description", desc)
            put("enum", StudioJson.JsonArr().apply { values.forEach { put(it) } })
        }
}
