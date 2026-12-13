package com.example.studio

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class GradientFillOption(
    val id: String,
    val name: String,
    val colors: List<Color>
)

data class StudioTextPreset(
    val id: String,
    val displayName: String,
    val fontId: String,
    val animationId: String,
    val styleConfig: TextStyleConfig
)

object TextStylePalette {
    val solidColors: List<Long> = listOf(
        0xFFF4F6FB, // Crisp White
        0xFF00E5FF, // Electric Cyan
        0xFFFF4D6D, // Motion Coral
        0xFFFFD166, // Amber Gold
        0xFF39FF88, // Neon Mint
        0xFFA855F7, // Vivid Violet
        0xFF38BDF8, // Sky Pulse
        0xFFFF6B35, // Solar Orange
        0xFFFB7185, // Rose Pink
        0xFF090A0F  // Obsidian Black
    )

    val strokeColors: List<Long> = listOf(
        0xFF000000,
        0xFFF4F6FB,
        0xFF00E5FF,
        0xFFFF4D6D,
        0xFFFFD166,
        0xFF7C3AED,
        0xFF39FF88,
        0xFFFF6B35
    )

    val bgColors: List<Long> = listOf(
        0xFF0F1322,
        0xFF000000,
        0xFFF4F6FB,
        0xFFFF4D6D,
        0xFF00E5FF,
        0xFF7C3AED,
        0xFFFFD166,
        0xFF10B981
    )

    val gradientOptions: List<GradientFillOption> = listOf(
        GradientFillOption(
            id = "cyan_coral",
            name = "Cyber",
            colors = listOf(Color(0xFF00E5FF), Color(0xFFFF4D6D))
        ),
        GradientFillOption(
            id = "sunset_gold",
            name = "Emas",
            colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFFB5607))
        ),
        GradientFillOption(
            id = "violet_neon",
            name = "Vapor",
            colors = listOf(Color(0xFFE0AAFF), Color(0xFF9D4EDD), Color(0xFF00E5FF))
        ),
        GradientFillOption(
            id = "emerald",
            name = "Mint",
            colors = listOf(Color(0xFF39FF88), Color(0xFF00BBF9))
        ),
        GradientFillOption(
            id = "fire",
            name = "Api",
            colors = listOf(Color(0xFFFFEA00), Color(0xFFFF5400), Color(0xFFFF0054))
        ),
        GradientFillOption(
            id = "chrome",
            name = "Krom",
            colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFFF8FAFC))
        )
    )

    fun brushFor(id: String): Brush? {
        val option = gradientOptions.find { it.id == id } ?: return null
        return Brush.horizontalGradient(option.colors)
    }

    fun accentColorsFor(style: TextStyleConfig): List<Color> {
        val grad = gradientOptions.find { it.id == style.fillBrushId }
        return grad?.colors ?: listOf(Color(style.fillColorArgb), Color(style.glowColorArgb))
    }
}

object TextPresetCatalog {
    private fun font(id: String): StudioFontStyle =
        StudioFontCatalog.allFonts.find { it.id == id } ?: StudioFontCatalog.defaultFont

    private fun anim(id: String): StudioTextAnimation =
        StudioAnimationCatalog.allAnimations.find { it.id == id } ?: StudioAnimationCatalog.defaultAnimation

    val allPresets: List<StudioTextPreset> = listOf(
        StudioTextPreset(
            id = "cyber_neon",
            displayName = "Cyber Neon",
            fontId = "orbitron",
            animationId = "cyber_glitch",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFF00E5FF,
                fillBrushId = "cyan_coral",
                strokeColorArgb = 0xFF090A0F,
                strokeWidthDp = 1.5f,
                glowColorArgb = 0xFF00E5FF,
                glowRadiusDp = 12f
            )
        ),
        StudioTextPreset(
            id = "tiktok_pop",
            displayName = "Viral Pop",
            fontId = "fredoka",
            animationId = "pop_elastic",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFFFFFFF,
                strokeColorArgb = 0xFF000000,
                strokeWidthDp = 4f,
                glowColorArgb = 0xFFFFD166,
                glowRadiusDp = 6f
            )
        ),
        StudioTextPreset(
            id = "cinema_gold",
            displayName = "Cinema Emas",
            fontId = "cinzel",
            animationId = "curtain_center",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFFFD166,
                fillBrushId = "sunset_gold",
                strokeColorArgb = 0xFF1A1205,
                strokeWidthDp = 1f,
                glowColorArgb = 0xFFFFB703,
                glowRadiusDp = 10f
            )
        ),
        StudioTextPreset(
            id = "breaking_news",
            displayName = "Headline",
            fontId = "bebas_neue",
            animationId = "wipe_left",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF4F6FB,
                bgColorArgb = 0xFFFF4D6D,
                bgAlpha = 0.95f,
                bgCornerDp = 6f
            )
        ),
        StudioTextPreset(
            id = "matrix_decode",
            displayName = "Matrix Code",
            fontId = "jetbrains_mono",
            animationId = "decode_scramble",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFF39FF88,
                glowColorArgb = 0xFF39FF88,
                glowRadiusDp = 10f,
                bgColorArgb = 0xFF090A0F,
                bgAlpha = 0.82f,
                bgCornerDp = 8f
            )
        ),
        StudioTextPreset(
            id = "vapor_wave",
            displayName = "Vapor Glow",
            fontId = "monoton",
            animationId = "neon_flicker",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFE0AAFF,
                fillBrushId = "violet_neon",
                glowColorArgb = 0xFFA855F7,
                glowRadiusDp = 15f
            )
        ),
        StudioTextPreset(
            id = "vhs_arcade",
            displayName = "Retro CRT",
            fontId = "press_start",
            animationId = "crt_tv",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFF00E5FF,
                strokeColorArgb = 0xFF090A0F,
                strokeWidthDp = 2.5f,
                glowColorArgb = 0xFF00E5FF,
                glowRadiusDp = 9f
            )
        ),
        StudioTextPreset(
            id = "street_slam",
            displayName = "Impact Slam",
            fontId = "anton",
            animationId = "slam_recoil",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFFFD166,
                strokeColorArgb = 0xFF000000,
                strokeWidthDp = 4.5f
            )
        ),
        StudioTextPreset(
            id = "clean_pill",
            displayName = "Kapsul Bersih",
            fontId = "jakarta",
            animationId = "slide_up",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFF090A0F,
                bgColorArgb = 0xFFF4F6FB,
                bgAlpha = 0.96f,
                bgCornerDp = 20f
            )
        ),
        StudioTextPreset(
            id = "kinetic_wave",
            displayName = "Gelombang",
            fontId = "syne",
            animationId = "char_wave",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFF00E5FF,
                fillBrushId = "cyan_coral",
                glowColorArgb = 0xFF00E5FF,
                glowRadiusDp = 8f
            )
        ),
        StudioTextPreset(
            id = "laser_scan",
            displayName = "Laser Tech",
            fontId = "chakra_petch",
            animationId = "laser_scan",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF4F6FB,
                strokeColorArgb = 0xFF00E5FF,
                strokeWidthDp = 1.5f,
                glowColorArgb = 0xFF00E5FF,
                glowRadiusDp = 11f
            )
        ),
        StudioTextPreset(
            id = "editorial_serif",
            displayName = "Editorial",
            fontId = "playfair",
            animationId = "fade_smooth",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF4F6FB,
                glowColorArgb = 0xFFFFFFFF,
                glowRadiusDp = 4f
            )
        ),
        StudioTextPreset(
            id = "comic_burst",
            displayName = "Komik Pop",
            fontId = "bangers",
            animationId = "char_pop_stagger",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFFFEA00,
                fillBrushId = "fire",
                strokeColorArgb = 0xFF000000,
                strokeWidthDp = 4f
            )
        ),
        StudioTextPreset(
            id = "echo_motion",
            displayName = "Jejak Gerak",
            fontId = "exo2",
            animationId = "echo_trail",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF4F6FB,
                glowColorArgb = 0xFF00E5FF,
                glowRadiusDp = 7f
            )
        ),
        StudioTextPreset(
            id = "typewriter_doc",
            displayName = "Mesin Ketik",
            fontId = "courier_prime",
            animationId = "typewriter_fwd",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF4F6FB,
                bgColorArgb = 0xFF0F1322,
                bgAlpha = 0.78f,
                bgCornerDp = 8f
            )
        ),
        StudioTextPreset(
            id = "chrome_3d",
            displayName = "Krom 3D",
            fontId = "space_grotesk",
            animationId = "unfold_bottom_3d",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF8FAFC,
                fillBrushId = "chrome",
                strokeColorArgb = 0xFF090A0F,
                strokeWidthDp = 2f,
                glowColorArgb = 0xFF38BDF8,
                glowRadiusDp = 8f
            )
        ),
        StudioTextPreset(
            id = "split_studio",
            displayName = "Belah Studio",
            fontId = "oswald",
            animationId = "split_lock",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFF4F6FB,
                bgColorArgb = 0xFF7C3AED,
                bgAlpha = 0.85f,
                bgCornerDp = 10f
            )
        ),
        StudioTextPreset(
            id = "emerald_mint",
            displayName = "Mint Segar",
            fontId = "outfit",
            animationId = "underline_draw",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFF39FF88,
                fillBrushId = "emerald",
                glowColorArgb = 0xFF39FF88,
                glowRadiusDp = 8f
            )
        ),
        StudioTextPreset(
            id = "rubber_fun",
            displayName = "Karet Elastis",
            fontId = "luckiest_guy",
            animationId = "rubber_band",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFFF4D6D,
                strokeColorArgb = 0xFFFFFFFF,
                strokeWidthDp = 3.5f
            )
        ),
        StudioTextPreset(
            id = "seismic_fire",
            displayName = "Gempa Api",
            fontId = "black_ops_one",
            animationId = "seismic_quake",
            styleConfig = TextStyleConfig(
                fillColorArgb = 0xFFFF5400,
                fillBrushId = "fire",
                strokeColorArgb = 0xFF000000,
                strokeWidthDp = 3f,
                glowColorArgb = 0xFFFF6B35,
                glowRadiusDp = 12f
            )
        )
    )

    fun resolveFont(preset: StudioTextPreset): StudioFontStyle = font(preset.fontId)
    fun resolveAnimation(preset: StudioTextPreset): StudioTextAnimation = anim(preset.animationId)
}
