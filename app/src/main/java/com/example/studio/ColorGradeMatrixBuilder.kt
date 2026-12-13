package com.example.studio

import androidx.compose.ui.graphics.ColorMatrix

/**
 * Generates calibrated 4x5 [ColorMatrix] filters for all 100 Color Grades in [EffectCategory.COLOR].
 * Each preset builds a full-strength target matrix and interpolates smoothly from the identity matrix
 * according to [intensity] (0f..1f), keeping intensity sliders predictable across saturation,
 * duotone, channel-swap, hue-shift, and inversion transforms.
 */
internal fun buildColorGradeMatrix(type: EffectType, intensity: Float): ColorMatrix {
    val k = intensity.coerceIn(0f, 1f)
    if (k <= 0.001f) return ColorMatrix()

    val target = when (type) {
        // ==================== 1. CINEMA (10) ====================
        EffectType.WARM_CINEMA -> grade(
            sat = 1.22f, contrast = 1.10f, brightness = 4f,
            rGain = 1.24f, gGain = 1.06f, bGain = 0.80f,
            rBias = 14f, gBias = 5f, bBias = -12f
        )
        EffectType.TEAL_ORANGE -> composeMatrices(
            saturationMatrix(1.32f),
            contrastMatrix(1.14f, 0f),
            ColorMatrix(
                floatArrayOf(
                    1.24f, 0.06f, -0.14f, 0f, 10f,
                    -0.02f, 1.05f, 0.14f, 0f, 2f,
                    -0.16f, 0.18f, 1.22f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.KODAK_PORTRA -> grade(
            sat = 0.94f, contrast = 1.04f, brightness = 8f,
            rGain = 1.12f, gGain = 1.04f, bGain = 0.92f,
            rBias = 10f, gBias = 6f, bBias = 2f
        )
        EffectType.FUJI_VELVIA -> grade(
            sat = 1.52f, contrast = 1.18f, brightness = -2f,
            rGain = 1.10f, gGain = 1.08f, bGain = 1.16f,
            rBias = 4f, gBias = 4f, bBias = 6f
        )
        EffectType.CINESTILL_800T -> grade(
            sat = 1.18f, contrast = 1.12f, brightness = -4f,
            rGain = 1.16f, gGain = 0.98f, bGain = 1.26f,
            rBias = 10f, gBias = 2f, bBias = 22f
        )
        EffectType.BLEACH_BYPASS -> grade(
            sat = 0.38f, contrast = 1.48f, brightness = -6f,
            rGain = 1.06f, gGain = 1.04f, bGain = 1.02f,
            rBias = 0f, gBias = 0f, bBias = -2f
        )
        EffectType.CROSS_PROCESS -> composeMatrices(
            saturationMatrix(1.28f),
            contrastMatrix(1.16f, 0f),
            ColorMatrix(
                floatArrayOf(
                    1.15f, -0.10f, 0.05f, 0f, -4f,
                    0.04f, 1.18f, -0.06f, 0f, 12f,
                    -0.08f, 0.12f, 1.20f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.FADED_MATTE_FILM -> grade(
            sat = 0.80f, contrast = 0.84f, brightness = 16f,
            rGain = 1.04f, gGain = 1.00f, bGain = 0.94f,
            rBias = 18f, gBias = 15f, bBias = 12f
        )
        EffectType.HOLLYWOOD_MATRIX -> grade(
            sat = 0.72f, contrast = 1.28f, brightness = -10f,
            rGain = 0.78f, gGain = 1.22f, bGain = 0.84f,
            rBias = -12f, gBias = 16f, bBias = -6f
        )
        EffectType.BLOCKBUSTER_STEEL -> grade(
            sat = 0.68f, contrast = 1.26f, brightness = -4f,
            rGain = 0.88f, gGain = 1.02f, bGain = 1.22f,
            rBias = -8f, gBias = 2f, bBias = 16f
        )

        // ==================== 2. NEON (10) ====================
        EffectType.CYBERPUNK_NEON -> composeMatrices(
            saturationMatrix(1.65f),
            contrastMatrix(1.18f, 0f),
            ColorMatrix(
                floatArrayOf(
                    1.14f, 0f, 0.20f, 0f, -6f,
                    0f, 1.06f, 0.14f, 0f, 0f,
                    0.18f, 0.12f, 1.34f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.VAPOR_PINK -> grade(
            sat = 1.35f, contrast = 1.05f, brightness = 6f,
            rGain = 1.28f, gGain = 0.88f, bGain = 1.30f,
            rBias = 20f, gBias = 0f, bBias = 22f
        )
        EffectType.OUTRUN_84 -> composeMatrices(
            saturationMatrix(1.55f),
            contrastMatrix(1.26f, -4f),
            ColorMatrix(
                floatArrayOf(
                    1.34f, 0.10f, 0f, 0f, 14f,
                    -0.06f, 0.86f, 0.14f, 0f, -6f,
                    0.24f, 0f, 1.36f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.ELECTRIC_LIME -> grade(
            sat = 1.48f, contrast = 1.22f, brightness = -2f,
            rGain = 0.90f, gGain = 1.38f, bGain = 0.82f,
            rBias = -6f, gBias = 18f, bBias = -12f
        )
        EffectType.HYPER_MAGENTA -> grade(
            sat = 1.56f, contrast = 1.18f, brightness = 2f,
            rGain = 1.36f, gGain = 0.72f, bGain = 1.34f,
            rBias = 16f, gBias = -14f, bBias = 14f
        )
        EffectType.ULTRAVIOLET_UV -> grade(
            sat = 1.42f, contrast = 1.24f, brightness = -8f,
            rGain = 0.94f, gGain = 0.72f, bGain = 1.48f,
            rBias = 8f, gBias = -16f, bBias = 32f
        )
        EffectType.TOKYO_NIGHT -> composeMatrices(
            saturationMatrix(1.30f),
            contrastMatrix(1.22f, -8f),
            ColorMatrix(
                floatArrayOf(
                    0.96f, 0f, 0.14f, 0f, -4f,
                    0f, 1.10f, 0.16f, 0f, 4f,
                    0.06f, 0.14f, 1.34f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.ACID_TRANCE -> composeMatrices(
            saturationMatrix(1.75f),
            hueRotationMatrix(38f),
            contrastMatrix(1.22f, 4f)
        )
        EffectType.LASER_RED_BLACK -> composeMatrices(
            saturationMatrix(1.10f),
            contrastMatrix(1.42f, -12f),
            ColorMatrix(
                floatArrayOf(
                    1.45f, 0.10f, 0f, 0f, 12f,
                    0f, 0.56f, 0f, 0f, -18f,
                    0f, 0f, 0.58f, 0f, -16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.GAMER_RGB_POP -> grade(
            sat = 1.80f, contrast = 1.28f, brightness = 4f,
            rGain = 1.14f, gGain = 1.10f, bGain = 1.18f,
            rBias = 4f, gBias = 2f, bBias = 8f
        )

        // ==================== 3. MONOCHROME (10) ====================
        EffectType.NOIR_BW -> composeMatrices(
            saturationMatrix(0f),
            contrastMatrix(1.38f, -6f)
        )
        EffectType.SILVER_HALIDE -> composeMatrices(
            ColorMatrix(
                floatArrayOf(
                    0.34f, 0.52f, 0.14f, 0f, 0f,
                    0.34f, 0.52f, 0.14f, 0f, 0f,
                    0.34f, 0.52f, 0.14f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            ),
            contrastMatrix(1.18f, 6f)
        )
        EffectType.HIGH_KEY_WHITE -> composeMatrices(
            saturationMatrix(0f),
            contrastMatrix(1.12f, 34f)
        )
        EffectType.CHARCOAL_DARK -> composeMatrices(
            saturationMatrix(0f),
            contrastMatrix(1.48f, -26f)
        )
        EffectType.INK_HARD_BW -> composeMatrices(
            saturationMatrix(0f),
            contrastMatrix(2.15f, -4f)
        )
        EffectType.BLUE_CYANOTYPE -> tintedMonoMatrix(
            rMul = 0.72f, gMul = 0.96f, bMul = 1.28f,
            rAdd = -10f, gAdd = 8f, bAdd = 38f,
            contrast = 1.22f
        )
        EffectType.COPPER_MONO -> tintedMonoMatrix(
            rMul = 1.26f, gMul = 0.92f, bMul = 0.72f,
            rAdd = 22f, gAdd = 2f, bAdd = -14f,
            contrast = 1.18f
        )
        EffectType.VIOLET_NOIR -> tintedMonoMatrix(
            rMul = 1.06f, gMul = 0.80f, bMul = 1.22f,
            rAdd = 8f, gAdd = -10f, bAdd = 22f,
            contrast = 1.28f
        )
        EffectType.EMERALD_MONO -> tintedMonoMatrix(
            rMul = 0.72f, gMul = 1.22f, bMul = 0.86f,
            rAdd = -12f, gAdd = 16f, bAdd = -2f,
            contrast = 1.20f
        )
        EffectType.ROSE_MONO -> tintedMonoMatrix(
            rMul = 1.24f, gMul = 0.86f, bMul = 0.98f,
            rAdd = 24f, gAdd = -4f, bAdd = 10f,
            contrast = 1.12f
        )

        // ==================== 4. VINTAGE (10) ====================
        EffectType.VINTAGE_SEPIA -> ColorMatrix(
            floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.POLAROID_70S -> grade(
            sat = 0.84f, contrast = 0.92f, brightness = 12f,
            rGain = 1.12f, gGain = 1.08f, bGain = 0.86f,
            rBias = 14f, gBias = 10f, bBias = 8f
        )
        EffectType.AGFA_ANALOG -> grade(
            sat = 1.08f, contrast = 1.14f, brightness = 2f,
            rGain = 1.14f, gGain = 0.96f, bGain = 0.88f,
            rBias = 8f, gBias = 2f, bBias = -4f
        )
        EffectType.KODACHROME_64 -> grade(
            sat = 1.28f, contrast = 1.22f, brightness = 0f,
            rGain = 1.18f, gGain = 1.02f, bGain = 0.84f,
            rBias = 10f, gBias = 4f, bBias = -10f
        )
        EffectType.AGED_NEWSPAPER -> composeMatrices(
            saturationMatrix(0.22f),
            contrastMatrix(1.16f, 14f),
            ColorMatrix(
                floatArrayOf(
                    1.14f, 0.08f, 0f, 0f, 18f,
                    0f, 1.04f, 0f, 0f, 12f,
                    0f, 0f, 0.78f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.RUST_MEMORY -> grade(
            sat = 0.88f, contrast = 1.18f, brightness = -4f,
            rGain = 1.32f, gGain = 0.88f, bGain = 0.68f,
            rBias = 20f, gBias = -4f, bBias = -14f
        )
        EffectType.FADED_BLUEJEANS -> grade(
            sat = 0.74f, contrast = 0.94f, brightness = 10f,
            rGain = 0.86f, gGain = 0.98f, bGain = 1.18f,
            rBias = 6f, gBias = 12f, bBias = 26f
        )
        EffectType.RETRO_CREAM -> grade(
            sat = 0.82f, contrast = 0.90f, brightness = 16f,
            rGain = 1.12f, gGain = 1.06f, bGain = 0.88f,
            rBias = 22f, gBias = 18f, bBias = 4f
        )
        EffectType.LOMO_PUNCH -> grade(
            sat = 1.44f, contrast = 1.34f, brightness = -4f,
            rGain = 1.10f, gGain = 1.14f, bGain = 0.94f,
            rBias = 6f, gBias = 4f, bBias = -8f
        )
        EffectType.SUN_FADED_80 -> grade(
            sat = 0.78f, contrast = 0.86f, brightness = 18f,
            rGain = 1.20f, gGain = 1.04f, bGain = 0.96f,
            rBias = 24f, gBias = 14f, bBias = 14f
        )

        // ==================== 5. NATURE (10) ====================
        EffectType.ARCTIC_ICE -> grade(
            sat = 0.82f, contrast = 1.08f, brightness = 8f,
            rGain = 0.80f, gGain = 1.08f, bGain = 1.36f,
            rBias = -10f, gBias = 8f, bBias = 24f
        )
        EffectType.SOLAR_BURN -> grade(
            sat = 1.68f, contrast = 1.24f, brightness = 2f,
            rGain = 1.36f, gGain = 0.94f, bGain = 0.72f,
            rBias = 18f, gBias = 0f, bBias = -14f
        )
        EffectType.GOLDEN_HOUR -> grade(
            sat = 1.28f, contrast = 1.06f, brightness = 10f,
            rGain = 1.28f, gGain = 1.10f, bGain = 0.72f,
            rBias = 22f, gBias = 10f, bBias = -14f
        )
        EffectType.BLUE_HOUR -> grade(
            sat = 1.08f, contrast = 1.14f, brightness = -6f,
            rGain = 0.78f, gGain = 0.96f, bGain = 1.32f,
            rBias = -12f, gBias = 2f, bBias = 28f
        )
        EffectType.AUTUMN_MAPLE -> composeMatrices(
            saturationMatrix(1.26f),
            contrastMatrix(1.12f, 2f),
            ColorMatrix(
                floatArrayOf(
                    1.28f, 0.14f, 0f, 0f, 12f,
                    0.06f, 0.96f, -0.04f, 0f, 0f,
                    0f, -0.06f, 0.72f, 0f, -14f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.SPRING_MEADOW -> grade(
            sat = 1.34f, contrast = 1.04f, brightness = 8f,
            rGain = 0.94f, gGain = 1.24f, bGain = 0.90f,
            rBias = 0f, gBias = 14f, bBias = -4f
        )
        EffectType.TROPICAL_AQUA -> grade(
            sat = 1.36f, contrast = 1.08f, brightness = 6f,
            rGain = 0.80f, gGain = 1.22f, bGain = 1.24f,
            rBias = -12f, gBias = 14f, bBias = 18f
        )
        EffectType.DESERT_MIRAGE -> grade(
            sat = 1.06f, contrast = 1.14f, brightness = 12f,
            rGain = 1.26f, gGain = 1.08f, bGain = 0.78f,
            rBias = 24f, gBias = 14f, bBias = -8f
        )
        EffectType.DEEP_OCEAN -> grade(
            sat = 1.14f, contrast = 1.20f, brightness = -10f,
            rGain = 0.62f, gGain = 0.98f, bGain = 1.36f,
            rBias = -20f, gBias = 2f, bBias = 26f
        )
        EffectType.VOLCANO_LAVA -> grade(
            sat = 1.46f, contrast = 1.34f, brightness = -10f,
            rGain = 1.46f, gGain = 0.80f, bGain = 0.62f,
            rBias = 22f, gBias = -12f, bBias = -22f
        )

        // ==================== 6. PASTEL (10) ====================
        EffectType.COTTON_CANDY -> grade(
            sat = 0.90f, contrast = 0.88f, brightness = 18f,
            rGain = 1.14f, gGain = 0.98f, bGain = 1.16f,
            rBias = 28f, gBias = 14f, bBias = 28f
        )
        EffectType.PEACH_MILK -> grade(
            sat = 0.86f, contrast = 0.88f, brightness = 20f,
            rGain = 1.18f, gGain = 1.04f, bGain = 0.90f,
            rBias = 30f, gBias = 16f, bBias = 8f
        )
        EffectType.MATCHA_LATTE -> grade(
            sat = 0.84f, contrast = 0.90f, brightness = 16f,
            rGain = 0.96f, gGain = 1.12f, bGain = 0.88f,
            rBias = 12f, gBias = 22f, bBias = 8f
        )
        EffectType.LAVENDER_HAZE -> grade(
            sat = 0.86f, contrast = 0.88f, brightness = 16f,
            rGain = 1.08f, gGain = 0.94f, bGain = 1.20f,
            rBias = 22f, gBias = 12f, bBias = 32f
        )
        EffectType.MINT_BREEZE -> grade(
            sat = 0.88f, contrast = 0.90f, brightness = 18f,
            rGain = 0.88f, gGain = 1.16f, bGain = 1.08f,
            rBias = 6f, gBias = 26f, bBias = 20f
        )
        EffectType.BUTTER_GLOW -> grade(
            sat = 0.92f, contrast = 0.92f, brightness = 22f,
            rGain = 1.14f, gGain = 1.12f, bGain = 0.82f,
            rBias = 26f, gBias = 24f, bBias = 2f
        )
        EffectType.SAKURA_DREAM -> grade(
            sat = 0.94f, contrast = 0.90f, brightness = 18f,
            rGain = 1.20f, gGain = 0.96f, bGain = 1.06f,
            rBias = 32f, gBias = 12f, bBias = 20f
        )
        EffectType.NORDIC_MINIMAL -> grade(
            sat = 0.56f, contrast = 0.94f, brightness = 14f,
            rGain = 0.96f, gGain = 1.02f, bGain = 1.08f,
            rBias = 12f, gBias = 14f, bBias = 18f
        )
        EffectType.BERRY_SORBET -> grade(
            sat = 1.06f, contrast = 0.92f, brightness = 14f,
            rGain = 1.18f, gGain = 0.88f, bGain = 1.14f,
            rBias = 24f, gBias = 6f, bBias = 22f
        )
        EffectType.CLOUD_SOFT -> grade(
            sat = 0.78f, contrast = 0.82f, brightness = 26f,
            rGain = 1.02f, gGain = 1.04f, bGain = 1.06f,
            rBias = 24f, gBias = 24f, bBias = 26f
        )

        // ==================== 7. ARTISTIC (10) ====================
        EffectType.NIGHT_VISION -> composeMatrices(
            saturationMatrix(0.15f),
            ColorMatrix(
                floatArrayOf(
                    0.45f, 0f, 0f, 0f, -15f,
                    0.30f, 1.45f, 0.25f, 0f, 22f,
                    0f, 0f, 0.55f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.NEGATIVE_INVERT -> ColorMatrix(
            floatArrayOf(
                -1f, 0f, 0f, 0f, 255f,
                0f, -1f, 0f, 0f, 255f,
                0f, 0f, -1f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.SOLARIZE_POP -> composeMatrices(
            saturationMatrix(1.65f),
            ColorMatrix(
                floatArrayOf(
                    -1.25f, 0.35f, 0f, 0f, 210f,
                    0f, 1.45f, -0.20f, 0f, -20f,
                    0.25f, 0f, -1.20f, 0f, 220f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.DUOTONE_CYAN_RED -> duotoneMatrix(
            shadowR = 220f, shadowG = 28f, shadowB = 56f,
            highR = 24f, highG = 240f, highB = 255f
        )
        EffectType.DUOTONE_GOLD_NAVY -> duotoneMatrix(
            shadowR = 12f, shadowG = 30f, shadowB = 112f,
            highR = 255f, highG = 212f, highB = 64f
        )
        EffectType.INFRARED_AERO -> ColorMatrix(
            floatArrayOf(
                0.20f, 1.28f, -0.25f, 0f, 10f,
                0.85f, 0.15f, 0.10f, 0f, -8f,
                0.35f, 0.10f, 0.85f, 0f, 8f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.THERMAL_HEATMAP -> ColorMatrix(
            floatArrayOf(
                1.65f, 0.45f, -0.80f, 0f, 12f,
                -0.25f, 1.40f, -0.35f, 0f, 4f,
                -0.85f, -0.20f, 1.85f, 0f, 24f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.POP_ART_SWAP -> composeMatrices(
            saturationMatrix(1.85f),
            contrastMatrix(1.55f, -4f),
            ColorMatrix(
                floatArrayOf(
                    0.10f, 0.95f, 0f, 0f, 12f,
                    0f, 0.15f, 0.95f, 0f, 4f,
                    0.95f, 0f, 0.15f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.SWAP_RB_CHROMA -> ColorMatrix(
            floatArrayOf(
                0f, 0f, 1f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                1f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.XRAY_BLUE -> composeMatrices(
            saturationMatrix(0f),
            ColorMatrix(
                floatArrayOf(
                    -0.78f, 0f, 0f, 0f, 200f,
                    0f, -0.95f, 0f, 0f, 240f,
                    0f, 0f, -1.10f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )

        // ==================== 8. CONTRAST & LIGHT (10) ====================
        EffectType.HDR_PUNCH -> grade(
            sat = 1.48f, contrast = 1.34f, brightness = 4f,
            rGain = 1.06f, gGain = 1.06f, bGain = 1.06f,
            rBias = 0f, gBias = 0f, bBias = 0f
        )
        EffectType.DARK_MOODY -> grade(
            sat = 0.72f, contrast = 1.38f, brightness = -24f,
            rGain = 0.94f, gGain = 0.96f, bGain = 1.04f,
            rBias = -12f, gBias = -10f, bBias = -4f
        )
        EffectType.SUNLIGHT_BOOST -> grade(
            sat = 1.18f, contrast = 1.08f, brightness = 28f,
            rGain = 1.14f, gGain = 1.08f, bGain = 0.94f,
            rBias = 16f, gBias = 12f, bBias = 0f
        )
        EffectType.VELVET_SHADOWS -> grade(
            sat = 0.92f, contrast = 1.24f, brightness = -10f,
            rGain = 1.06f, gGain = 0.96f, bGain = 1.08f,
            rBias = 8f, gBias = 2f, bBias = 10f
        )
        EffectType.CRISPY_CRUSH -> grade(
            sat = 1.12f, contrast = 1.56f, brightness = -8f,
            rGain = 1.04f, gGain = 1.04f, bGain = 1.04f,
            rBias = -4f, gBias = -4f, bBias = -4f
        )
        EffectType.MOONLIGHT_SILVER -> grade(
            sat = 0.44f, contrast = 1.22f, brightness = -6f,
            rGain = 0.88f, gGain = 0.98f, bGain = 1.16f,
            rBias = -6f, gBias = 0f, bBias = 16f
        )
        EffectType.LOW_SAT_LUXURY -> grade(
            sat = 0.42f, contrast = 1.20f, brightness = 2f,
            rGain = 1.08f, gGain = 1.02f, bGain = 0.92f,
            rBias = 8f, gBias = 4f, bBias = -4f
        )
        EffectType.HYPER_SAT_VIVID -> grade(
            sat = 1.95f, contrast = 1.14f, brightness = 4f,
            rGain = 1.04f, gGain = 1.04f, bGain = 1.04f,
            rBias = 0f, gBias = 0f, bBias = 0f
        )
        EffectType.WARM_TUNGSTEN -> grade(
            sat = 1.08f, contrast = 1.06f, brightness = 4f,
            rGain = 1.32f, gGain = 1.04f, bGain = 0.66f,
            rBias = 20f, gBias = 6f, bBias = -22f
        )
        EffectType.COOL_FLUORESCENT -> grade(
            sat = 0.96f, contrast = 1.10f, brightness = 4f,
            rGain = 0.82f, gGain = 1.16f, bGain = 1.22f,
            rBias = -12f, gBias = 10f, bBias = 16f
        )

        // ==================== 9. TONE & TINT (10) ====================
        EffectType.AMBER_WHISKEY -> grade(
            sat = 1.08f, contrast = 1.16f, brightness = 0f,
            rGain = 1.34f, gGain = 0.98f, bGain = 0.58f,
            rBias = 22f, gBias = 2f, bBias = -24f
        )
        EffectType.COBALT_DEEP -> grade(
            sat = 1.10f, contrast = 1.18f, brightness = -6f,
            rGain = 0.68f, gGain = 0.92f, bGain = 1.44f,
            rBias = -18f, gBias = -4f, bBias = 32f
        )
        EffectType.FOREST_PINE -> grade(
            sat = 0.98f, contrast = 1.16f, brightness = -4f,
            rGain = 0.72f, gGain = 1.24f, bGain = 0.82f,
            rBias = -14f, gBias = 16f, bBias = -10f
        )
        EffectType.CRIMSON_WINE -> grade(
            sat = 1.12f, contrast = 1.22f, brightness = -8f,
            rGain = 1.36f, gGain = 0.74f, bGain = 0.88f,
            rBias = 24f, gBias = -16f, bBias = -2f
        )
        EffectType.VIOLET_DUSK -> grade(
            sat = 1.14f, contrast = 1.14f, brightness = -4f,
            rGain = 1.12f, gGain = 0.80f, bGain = 1.34f,
            rBias = 12f, gBias = -10f, bBias = 26f
        )
        EffectType.TEAL_CYBER -> grade(
            sat = 1.18f, contrast = 1.16f, brightness = 0f,
            rGain = 0.66f, gGain = 1.24f, bGain = 1.26f,
            rBias = -20f, gBias = 16f, bBias = 20f
        )
        EffectType.OLIVE_MILITARY -> grade(
            sat = 0.74f, contrast = 1.18f, brightness = -4f,
            rGain = 1.08f, gGain = 1.14f, bGain = 0.72f,
            rBias = 6f, gBias = 10f, bBias = -18f
        )
        EffectType.CORAL_BLUSH -> grade(
            sat = 1.14f, contrast = 1.02f, brightness = 8f,
            rGain = 1.28f, gGain = 0.96f, bGain = 0.92f,
            rBias = 24f, gBias = 4f, bBias = 2f
        )
        EffectType.INDIGO_NIGHT -> grade(
            sat = 1.04f, contrast = 1.24f, brightness = -12f,
            rGain = 0.84f, gGain = 0.82f, bGain = 1.38f,
            rBias = -4f, gBias = -10f, bBias = 30f
        )
        EffectType.CHAMPAGNE_GOLD -> grade(
            sat = 0.88f, contrast = 1.06f, brightness = 12f,
            rGain = 1.22f, gGain = 1.12f, bGain = 0.78f,
            rBias = 18f, gBias = 12f, bBias = -8f
        )

        // ==================== 10. EXPERIMENTAL SPECTRUM (10) ====================
        EffectType.HUE_SHIFT_60 -> hueRotationMatrix(60f)
        EffectType.HUE_SHIFT_120 -> hueRotationMatrix(120f)
        EffectType.HUE_SHIFT_180 -> hueRotationMatrix(180f)
        EffectType.HUE_SHIFT_240 -> hueRotationMatrix(240f)
        EffectType.MATRIX_SWAP_GBR -> ColorMatrix(
            floatArrayOf(
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                1f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.MATRIX_SWAP_BRG -> ColorMatrix(
            floatArrayOf(
                0f, 0f, 1f, 0f, 0f,
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.NEGATIVE_WARM -> ColorMatrix(
            floatArrayOf(
                -0.85f, 0f, 0f, 0f, 255f,
                0f, -1.00f, 0f, 0f, 224f,
                0f, 0f, -1.12f, 0f, 192f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.NEGATIVE_CYBER -> ColorMatrix(
            floatArrayOf(
                -1.08f, 0f, 0.25f, 0f, 228f,
                0f, -0.90f, 0f, 0f, 245f,
                0.20f, 0f, -0.82f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        EffectType.CHROMATIC_SPLIT_TONE -> composeMatrices(
            saturationMatrix(1.42f),
            ColorMatrix(
                floatArrayOf(
                    1.22f, -0.18f, 0.16f, 0f, 14f,
                    -0.12f, 1.06f, 0.14f, 0f, -4f,
                    0.20f, -0.12f, 1.24f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        EffectType.TRIPPY_PRISM -> composeMatrices(
            saturationMatrix(1.85f),
            hueRotationMatrix(145f),
            contrastMatrix(1.26f, 4f)
        )

        else -> ColorMatrix()
    }

    return lerpFromIdentity(target, k)
}

private fun saturationMatrix(sat: Float): ColorMatrix =
    ColorMatrix().apply { setToSaturation(sat) }

private fun contrastMatrix(contrast: Float, brightnessOffset: Float): ColorMatrix {
    val t = (-0.5f * contrast + 0.5f) * 255f + brightnessOffset
    return ColorMatrix(
        floatArrayOf(
            contrast, 0f, 0f, 0f, t,
            0f, contrast, 0f, 0f, t,
            0f, 0f, contrast, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

private fun hueRotationMatrix(degrees: Float): ColorMatrix {
    val rad = degrees * (kotlin.math.PI / 180.0)
    val cosA = kotlin.math.cos(rad).toFloat()
    val sinA = kotlin.math.sin(rad).toFloat()
    val lumR = 0.213f
    val lumG = 0.715f
    val lumB = 0.072f
    return ColorMatrix(
        floatArrayOf(
            lumR + cosA * (1f - lumR) + sinA * (-lumR),
            lumG + cosA * (-lumG) + sinA * (-lumG),
            lumB + cosA * (-lumB) + sinA * (1f - lumB),
            0f,
            0f,

            lumR + cosA * (-lumR) + sinA * 0.143f,
            lumG + cosA * (1f - lumG) + sinA * 0.140f,
            lumB + cosA * (-lumB) + sinA * (-0.283f),
            0f,
            0f,

            lumR + cosA * (-lumR) + sinA * (-(1f - lumR)),
            lumG + cosA * (-lumG) + sinA * lumG,
            lumB + cosA * (1f - lumB) + sinA * lumB,
            0f,
            0f,

            0f, 0f, 0f, 1f, 0f
        )
    )
}

private fun grade(
    sat: Float,
    contrast: Float,
    brightness: Float,
    rGain: Float,
    gGain: Float,
    bGain: Float,
    rBias: Float,
    gBias: Float,
    bBias: Float
): ColorMatrix = composeMatrices(
    saturationMatrix(sat),
    contrastMatrix(contrast, brightness),
    ColorMatrix(
        floatArrayOf(
            rGain, 0f, 0f, 0f, rBias,
            0f, gGain, 0f, 0f, gBias,
            0f, 0f, bGain, 0f, bBias,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private fun tintedMonoMatrix(
    rMul: Float,
    gMul: Float,
    bMul: Float,
    rAdd: Float,
    gAdd: Float,
    bAdd: Float,
    contrast: Float
): ColorMatrix = composeMatrices(
    saturationMatrix(0f),
    contrastMatrix(contrast, 0f),
    ColorMatrix(
        floatArrayOf(
            rMul, 0f, 0f, 0f, rAdd,
            0f, gMul, 0f, 0f, gAdd,
            0f, 0f, bMul, 0f, bAdd,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private fun duotoneMatrix(
    shadowR: Float,
    shadowG: Float,
    shadowB: Float,
    highR: Float,
    highG: Float,
    highB: Float
): ColorMatrix {
    val lR = 0.299f
    val lG = 0.587f
    val lB = 0.114f
    val dR = (highR - shadowR) / 255f
    val dG = (highG - shadowG) / 255f
    val dB = (highB - shadowB) / 255f
    return ColorMatrix(
        floatArrayOf(
            lR * dR, lG * dR, lB * dR, 0f, shadowR,
            lR * dG, lG * dG, lB * dG, 0f, shadowG,
            lR * dB, lG * dB, lB * dB, 0f, shadowB,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

/**
 * Composes matrices in pipeline order: `first` is applied to the pixel first, then `second`.
 */
private fun composeMatrices(first: ColorMatrix, second: ColorMatrix): ColorMatrix {
    val out = ColorMatrix(second.values.copyOf())
    out.timesAssign(first)
    return out
}

/**
 * Composes matrices in pipeline order: `first` -> `second` -> `third`.
 */
private fun composeMatrices(
    first: ColorMatrix,
    second: ColorMatrix,
    third: ColorMatrix
): ColorMatrix = composeMatrices(composeMatrices(first, second), third)

private fun lerpFromIdentity(target: ColorMatrix, k: Float): ColorMatrix {
    val id = ColorMatrix().values
    val dst = target.values
    val out = FloatArray(20) { idx ->
        id[idx] + (dst[idx] - id[idx]) * k
    }
    return ColorMatrix(out)
}
