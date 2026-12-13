# FROCKSMOTION — Aturan Pengembangan, AI Bridge & MCP Connector

Dokumen ini adalah panduan wajib setiap kali aplikasi **FROCKSMOTION** diperbarui (menambah efek, font, animasi, preset, parameter timeline, atau tool baru) agar **AI Fullset Bridge** (salin-tempel JSON/Markdown) dan **External MCP Connector untuk Cyberorg / McpBase (AIDL v1)** tetap sinkron 100%.

---

## 1. Peta File Utama Bridge & MCP

### A. Jalur AI Bridge Manual (Salin Spec / Impor & Ekspor JSON)
| File | Fungsi |
|---|---|
| `app/src/main/java/com/example/studio/StudioModels.kt` | Struktur data inti (`StudioSnapshot`, `CompositionClip`, `TextLayer`, `TextStyleConfig`, `EffectClip`, `OverlayLayer`, `AudioClip`, enum katalog ringan). |
| `app/src/main/java/com/example/studio/data/StudioJson.kt` | Parser & writer JSON pure-Kotlin tanpa dependensi eksternal (aman di Android & JVM unit test). |
| `app/src/main/java/com/example/studio/data/StudioSnapshotCodec.kt` | Serialisasi/deserialisasi `StudioSnapshot` <-> JSON (termasuk toleransi hex `#RRGGBB` / `#AARRGGBB` dan clamping batas parameter). |
| `app/src/main/java/com/example/studio/StudioAiBlueprintKit.kt` | Generator dokumen **AI Fullset Spec** + decoder blueprint JSON (`decodeBlueprint` & `decodeFromJsonObject`). |
| `app/src/main/java/com/example/ui/screens/AiBridgeBottomSheet.kt` | UI Bridge di Studio & Dashboard untuk menyalin Spec ke AI luar dan menempel JSON hasil AI. |

### B. Jalur External MCP Connector (Cyberorg / McpBase AIDL v1)
| File | Fungsi |
|---|---|
| `app/src/main/aidl/io/github/hafefrock/mcpbase/connector/*.aidl` | Kontrak AIDL v1 (`IMcpConnector`, `IMcpToolListListener`, `IMcpToolResultCallback`). |
| `app/src/main/java/com/example/studio/StudioLiveBridge.kt` | Jembatan antara service MCP dan UI Studio aktif (`StudioViewModel`) + fallback database Room saat UI belum terbuka. |
| `app/src/main/java/com/example/mcp/McpBoundService.kt` | Base `Service` Binder (validasi caller `com.termux`, pembatalan coroutine `cancelTool`, batas ukuran Binder). |
| `app/src/main/java/com/example/mcp/FrocksmotionMcpSchemas.kt` | Daftar tool & `inputSchema` untuk `listTools()` (wajib `<= 64 KiB`). |
| `app/src/main/java/com/example/mcp/FrocksmotionMcpPatchHelper.kt` | Mutator timeline per-item (`patch_timeline`) dengan tetap menjaga `mediaPath` klip galeri. |
| `app/src/main/java/com/example/mcp/FrocksmotionMcpToolEngine.kt` | Eksekutor tool (`ping`, `get_schema_overview`, `get_catalog`, `list_projects`, `get_project_state`, `create_project`, `open_project`, `apply_blueprint`, `patch_timeline`, `export_video`). |
| `app/src/main/java/com/example/mcp/FrocksmotionMcpService.kt` | Implementasi concrete service dengan `connectorId = "frocksmotion"`. |
| `app/src/main/AndroidManifest.xml` | Deklarasi `<service>` exported dengan action `com.hafefrock.mcpbase.MCP_TOOL_SERVICE` dan `<meta-data>` `com.hafefrock.mcpbase.connector.*`. |

---

## 2. Aturan Wajib Saat Menambahkan Fitur Baru

Gunakan checklist di bawah sesuai jenis perubahan yang kamu lakukan.

### Aturan 1 — Menambah Efek Baru (Video FX / Camera FX / Color FX)
1. Tambahkan enum di `EffectType` dan entri `StudioEffect(...)` di `StudioEffectCatalog.kt` (`allEffects`).
2. **Aturan ID**: `id` WAJIB unik, huruf kecil + angka + underscore saja (contoh `"neon_streak"`), jangan pernah diubah setelah rilis agar proyek lama dan prompt AI tetap kompatibel.
3. Implementasikan render efek tersebut di renderer preview & ekspor video (`StudioEffectOverlay` / `StudioVideoExporter`) agar bukan sekadar nama di katalog.
4. **Yang otomatis ikut sinkron**:
   - `StudioAiBlueprintKit.buildFullsetAiSpec()` otomatis menuliskan ID baru.
   - `StudioSnapshotCodec` otomatis bisa memuat/menyimpan `effectId` baru.
   - MCP `get_catalog(category = "video_fx" | "camera_fx" | "color_fx")` & `ping` (`catalogCounts`) otomatis menampilkan efek baru.
5. **Batas MCP**: Jika satu kategori kelak melebihi ~120 efek, tetap gunakan pagination `offset` / `limit` (maksimal `120`) pada `get_catalog` agar setiap respons selalu jauh di bawah batas Binder **256 KiB**.

### Aturan 2 — Menambah Font, Animasi Teks, Preset Teks, Bentuk Overlay, Transisi, atau Beat
1. Daftarkan item baru ke katalog resminya dengan `id` unik & stabil:
   - Font: `StudioFontCatalog.allFonts` (+ file `.ttf` lokal di `res/font/`).
   - Animasi teks: `AnimEffect` + `StudioAnimationCatalog.allAnimations`.
   - Preset teks: `TextPresetCatalog.allPresets` (pastikan `fontId` dan `animationId` merujuk ke ID valid di katalog).
   - Klip animasi / transisi / bentuk stiker: enum `ClipAnimType`, `ClipTransitionType`, `OverlayShape` (`id` unik).
   - Audio beat bawaan: `BuiltInBeatCatalog.allBeats` + generator audio di `StudioMediaHelper.ensureBuiltInBeatWav(...)`.
   - Gradien teks: `TextStylePalette.gradientOptions`.
2. **DILARANG** meletakkan daftar panjang ID katalog ke `FrocksmotionMcpSchemas.kt` (`listTools()`). Biarkan tetap diambil dinamis lewat tool `get_catalog`.

### Aturan 3 — Menambah Field / Parameter Baru pada Timeline atau Layer
Jika kamu menambah properti baru pada `StudioSnapshot`, `CompositionClip`, `TextLayer`, `TextStyleConfig`, `EffectClip`, `OverlayLayer`, atau `AudioClip`, **WAJIB perbarui 6 tempat ini sekaligus**:
1. **`StudioModels.kt`**: Beri nilai default yang aman agar draft lama di Room dan JSON parsial tetap bisa dibuka tanpa crash.
2. **`StudioSnapshotCodec.kt`**: Tambahkan read/write field baru di `encodeToJsonObject()` dan `decodeFromJsonObject()` + clamping rentang nilai aman.
3. **`StudioAiBlueprintKit.kt`**: Jelaskan field baru di bagian *DETAIL SKEMA PER TRACK* dalam `buildFullsetAiSpec()`. Naikkan `SCHEMA_VERSION` hanya jika ada perubahan yang memutus kompatibilitas lama.
4. **`FrocksmotionMcpToolEngine.kt`**: Update daftar field & batas nilai di `handleGetSchemaOverview()`.
5. **`FrocksmotionMcpPatchHelper.kt`**: Update `upsert_*` / `update_*` yang relevan agar AI eksternal bisa mengubah field baru tersebut lewat `patch_timeline`.
6. **`EffectFeaturesUnitTest.kt`**: Tambahkan test encode/decode JSON dan patch MCP untuk field baru tersebut.

### Aturan 4 — Menambah Tool Baru atau Action Baru di MCP (`patch_timeline`)
Setiap menambah tool di `FrocksmotionMcpSchemas.kt` atau action di `patch_timeline`, **WAJIB patuhi kontrak v1**:
1. **Penamaan Tool**:
   - Nama tool di `FrocksmotionMcpSchemas` WAJIB lokal (huruf kecil, cocok dengan `^[a-z][a-z0-9_-]{0,63}$`).
   - **DILARANG** memberi awalan `frocksmotion_` (host Cyberorg/McpBase yang otomatis menambahkan `frocksmotion_<tool_name>`).
2. **Aturan JSON Schema (`listTools()`)**:
   - Root `inputSchema` WAJIB `"type": "object"`.
   - **DILARANG** menggunakan `$ref`, kedalaman schema > 32, atau lebih dari 128 tool.
   - Total ukuran UTF-8 `listTools()` **WAJIB <= 64 KiB** (upayakan tetap ringkas < 16 KiB).
3. **Aturan Eksekusi & State (`FrocksmotionMcpToolEngine.kt`)**:
   - Validasi seluruh argumen terlebih dahulu; lempar `IllegalArgumentException` untuk mengembalikan kode `INVALID_ARGUMENTS` yang aman (tanpa stack trace atau path sensitif).
   - Semua edit timeline WAJIB melalui `StudioLiveBridge.mutateCurrentProject` atau `StudioLiveBridge.applyBlueprint` agar UI live langsung berubah, mendukung **Undo/Redo**, dan tersimpan ke Room.
   - Saat mengubah klip di `compositionClips` (`update_clip`), **JANGAN PERNAH** menghapus atau menimpa `mediaType` & `mediaPath` klip foto/video milik user dari galeri kecuali memang disengaja.
   - Jika tool menghasilkan file (video/gambar/aset), kembalikan via `resource_link` dengan URI **`content://` dari `FileProvider`** (`${applicationId}.fileprovider`) + `grantUriPermission` ke `callerPackages`. **DILARANG** mengirim `file://` atau byte biner mentah lewat Binder.
   - Total `resultJson` **WAJIB <= 256 KiB**.
4. **Identitas Service di `AndroidManifest.xml`**:
   - Pertahankan `com.hafefrock.mcpbase.connector.ID` = `"frocksmotion"` (jangan diganti setelah rilis).
   - Semua metadata WAJIB memakai prefix `com.hafefrock.mcpbase.connector.*` (`ID`, `APP_NAME`, `CONTRACT_VERSION`, `DISPLAY_NAME`, `CAPABILITIES`, `REQUIRES_APPROVAL`).
   - Jangan menambahkan permission `signature` di `<service>` connector (McpBase memverifikasi package + SHA-256 signer di host).

---

## 3. Verifikasi Wajib Sebelum Selesai Mengedit

Jalankan dua perintah berikut setelah melakukan perubahan pada katalog, codec, bridge, atau MCP:

1. Build APK / kompilasi Gradle (memastikan AIDL + Kotlin valid):
   ```bash
   ./gradlew :app:compileDebugKotlin
   ```
2. Jalankan unit test kontrak MCP, codec JSON, AI spec, dan live bridge:
   ```bash
   ./gradlew :app:testDebugUnitTest --tests "com.example.EffectFeaturesUnitTest" --tests "com.example.ExampleUnitTest"
   ```

---

## 4. Kapan Folder `docs/` Perlu Diperbarui?

Folder `docs/` (`CONNECTOR_STARTER_KIT.md`, `EXTERNAL_CONNECTOR_CONTRACT.md`, dan `docs/connector-template/`) adalah **dokumen kontrak protokol milik host Cyberorg / McpBase**, bukan dokumen daftar fitur editor FROCKSMOTION.

- **Saat kamu memperbarui FROCKSMOTION** (menambah efek, font, animasi, parameter timeline, preset, atau menambah tool MCP baru yang masih mengikuti Contract v1):
  - Folder `docs/` **TIDAK PERLU diperbarui**.
  - Yang perlu diperbarui sesuai aturan di `README.md` ini hanya kode Bridge / MCP di dalam `app/src/` (dan rebuild/install ulang APK FROCKSMOTION).
- **Kapan `docs/` perlu diperbarui?**
  - Hanya jika pengembang **Cyberorg / McpBase** merilis **versi kontrak protokol baru** (misalnya **Contract v2** yang menambah method baru di `.aidl`, mengubah batas payload, atau mengubah key `<meta-data>` manifest). Jika itu terjadi, perbarui `docs/` sebagai referensi lalu sesuaikan `app/src/main/aidl/` dan `McpBoundService.kt`.
