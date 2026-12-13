package com.example.studio

import androidx.compose.ui.graphics.Color

enum class EffectCategory {
    VIDEO,
    CAMERA,
    COLOR
}

enum class VideoFxFamily(val label: String) {
    ALL("Semua"),
    RETRO("Retro"),
    GLITCH("Glitch"),
    LIGHT("Cahaya"),
    PARTICLE("Alam"),
    BOKEH("Kilau"),
    FRAME("Bingkai"),
    ENERGY("Energi"),
    GEOMETRY("Geometri"),
    TEXTURE("Tekstur"),
    ATMOS("Atmosfer")
}

enum class CameraFxFamily(val label: String) {
    ALL("Semua"),
    ZOOM("Zoom"),
    SHAKE("Guncang"),
    PAN("Pan & Whip"),
    ROTATE("Putar"),
    THREE_D("3D Tilt"),
    ORBIT("Orbit"),
    CINEMA("Sinema"),
    OPTIC("Optik"),
    STEP("Patah"),
    ACTION("Aksi")
}

enum class ColorFxFamily(val label: String) {
    ALL("Semua"),
    CINEMA("Sinema"),
    NEON("Neon"),
    MONO("Monokrom"),
    VINTAGE("Vintage"),
    NATURE("Alam"),
    PASTEL("Pastel"),
    ARTISTIC("Artistik"),
    CONTRAST("Kontras"),
    TINT("Tone"),
    EXPERIM("Spektrum")
}

enum class EffectType {
    // --- VIDEO FX (100 distinct overlay & visual effects) ---
    VHS_SCANLINE, CRT_MONITOR, TV_STATIC_ROLL, SUPER8_FILM, CCTV_CAM,
    VIEWFINDER_REC, BETAMAX_TAPE, GAMEBOY_LCD, OLD_PROJECTOR, THERMAL_RADAR,
    RGB_SHIFT, SLICE_GLITCH, DATAMOSH_BLOCKS, MATRIX_CODE, SIGNAL_NOISE,
    CHROMATIC_EDGE, SPLIT_MIRROR_2, QUAD_GRID_4, KALEIDO_PRISM, BITCRUSH_CHECKER,
    LIGHT_LEAK, ANAMORPHIC_FLARE, SUNBURST_RAYS, PRISM_RAINBOW, ANGEL_HALO,
    STAGE_SPOTLIGHT, FROSTED_MIST_LENS, STARBURST_GLINT, GOD_RAYS, NEON_RIM_BORDER,
    RAIN_STREAKS, SNOW_PARTICLES, HEAVY_STORM, VOLCANIC_EMBERS, FIREFLIES_GLOW,
    AUTUMN_LEAVES, SAKURA_PETALS, SOAP_BUBBLES, COSMIC_DUST, FOUNTAIN_SPARKS,
    BOKEH_FLOAT, BOKEH_HEARTS, BOKEH_HEXAGONS, DIAMOND_SPARKLES, PARTY_CONFETTI,
    GOLD_STREAMERS, SHOOTING_STARS, FAIRY_SPIRAL, NIGHT_LANTERNS, GLASS_SHEEN,
    VIGNETTE_PULSE, CINEMA_LETTERBOX, PILLAR_FRAME, POLAROID_BORDER, FILM_SPROCKETS,
    CYBER_BRACKETS, SHATTERED_GLASS, KEYHOLE_IRIS, BURNING_EDGE, COMIC_INK_FRAME,
    BLUE_LIGHTNING, PLASMA_ARCS, SHOCKWAVE_RINGS, FIRE_AURA_BOTTOM, SPINNING_PLASMA_RING,
    SONAR_PULSE, CROSS_LASERS, VORTEX_SWIRL, HEX_SHIELD_PULSE, NOVA_BURST,
    LASER_GRID, NEON_TUNNEL_BOX, CIRCLE_TUNNEL, DOT_WAVE_MATRIX, ANIME_SPEED_LINES,
    AUDIO_EQ_BARS, SYNTH_MOUNTAINS, TRIANGLE_MESH, HYPNO_SPIRAL, HUD_TELEMETRY,
    FILM_GRAIN, PIXEL_MOSAIC, HALFTONE_DOTS, PENCIL_HATCH, CANVAS_WEAVE,
    CRUMPLED_FOLDS, PAINT_DRIPS, CRAYON_DOODLE, FROST_CRYSTALS, INK_BLOT_FRAME,
    MORNING_FOG, STAGE_SMOKE, AURORA_CURTAIN, BEAT_FLASH_FX, SHUTTER_BLINK,
    LIGHT_CURTAINS, SCANNER_BEAM, HEAT_SHIMMER, LENS_WATER_DROPS, DOUBLE_RAINBOW,

    // --- CAMERA MOTION FX (100 distinct motion & optical camera rigs) ---
    BEAT_ZOOM, DOLLY_ZOOM, CRASH_ZOOM_IN, PULL_BACK_SNAP, BREATHE_SLOW,
    TRIPLE_PUMP, ELASTIC_ZOOM, CORNER_ZOOM_TL, CORNER_ZOOM_BR, VERTIGO_Z,
    HANDHELD_SHAKE, QUAKE_IMPACT, HEART_THROB, BASS_KICK_LOW, SNARE_POP,
    MICRO_JITTERS, EARTH_SHOCK_X, TURBULENCE_JET, DROP_BOUNCE_CAM, PUNCH_IMPACT_CW,
    SPEED_WHIP, WHIP_UP_DOWN, WHIP_DIAGONAL, SLIDE_LEFT_SNAP, SLIDE_RIGHT_SNAP,
    PAN_PATROL_H, ELEVATOR_SCAN_V, L_SHAPE_GLIDE, SNAP_PAN_RUSH, DRONE_STRAFE,
    PENDULUM_SWAY, SPIN_360_CW, SPIN_360_CCW, DUTCH_TILT_LOCK, METRONOME_TICK,
    BARREL_ROLL, TORNADO_TWIST, ANCHOR_SWING_TOP, ANCHOR_SWING_BOT, ZIGZAG_ROCK,
    TILT_3D, PITCH_NOD_3D, YAW_TURN_3D, CARD_FLIP_3D, DOOR_SWING_L,
    DOOR_SWING_R, HERO_LOW_ANGLE, TOP_DOWN_LOOK, ISOMETRIC_FLOAT, GYRO_TUMBLE_3D,
    CIRCLE_ORBIT_CW, CIRCLE_ORBIT_CCW, FIGURE_EIGHT, LISSAJOUS_3_2, SPIRAL_IN_ORBIT,
    SPIRAL_OUT_ORBIT, ELLIPSE_WIDE, ELLIPSE_TALL, SQUARE_PATROL, DIAMOND_LOOP,
    KEN_BURNS_IN_R, KEN_BURNS_OUT_L, DRIFT_FLOAT_UP, CRANE_DESCEND, CINE_BREATHE_PAN,
    PARALLAX_SHIFT, DOLLY_VERTIGO_REV, SLOW_TILT_REVEAL, SMOOTH_CREEP_Z, HORIZON_GLIDE,
    STROBE_FLASH, PAPARAZZI_BURST, SHUTTER_SLAM, RACK_FOCUS_PULSE, ANAMORPHIC_SQUISH,
    SQUASH_STRETCH_V, SQUASH_STRETCH_H, FISHEYE_BULGE, VIGNETTE_BREATHE_CAM, CHROMATIC_JOLT,
    STOPMOTION_6FPS, CHOPPY_WALK, GLITCH_SNAP_CAM, STEP_ZOOM_4, TYPEWRITER_JERK,
    TICK_TOCK_SNAP, BLINK_CUT_JUMP, STUTTER_REWIND, PIXEL_STEP_PAN, FRAME_FREEZE_POP,
    PARKOUR_ROLL, DRIFT_CORNER, IMPACT_SLAM_DOWN, LAUNCH_ROCKET, VORTEX_SUCTION,
    REBOUND_SPRING, WAVE_SURF, PENDULUM_DROP, DRONE_DIVE_FPV, CHAOS_BOUNCE,

    // --- COLOR GRADE / FILTER (100 distinct LUTs & artistic grades) ---
    // 1. Cinema (10)
    WARM_CINEMA, TEAL_ORANGE, KODAK_PORTRA, FUJI_VELVIA, CINESTILL_800T,
    BLEACH_BYPASS, CROSS_PROCESS, FADED_MATTE_FILM, HOLLYWOOD_MATRIX, BLOCKBUSTER_STEEL,
    // 2. Neon (10)
    CYBERPUNK_NEON, VAPOR_PINK, OUTRUN_84, ELECTRIC_LIME, HYPER_MAGENTA,
    ULTRAVIOLET_UV, TOKYO_NIGHT, ACID_TRANCE, LASER_RED_BLACK, GAMER_RGB_POP,
    // 3. Monochrome (10)
    NOIR_BW, SILVER_HALIDE, HIGH_KEY_WHITE, CHARCOAL_DARK, INK_HARD_BW,
    BLUE_CYANOTYPE, COPPER_MONO, VIOLET_NOIR, EMERALD_MONO, ROSE_MONO,
    // 4. Vintage (10)
    VINTAGE_SEPIA, POLAROID_70S, AGFA_ANALOG, KODACHROME_64, AGED_NEWSPAPER,
    RUST_MEMORY, FADED_BLUEJEANS, RETRO_CREAM, LOMO_PUNCH, SUN_FADED_80,
    // 5. Nature (10)
    ARCTIC_ICE, SOLAR_BURN, GOLDEN_HOUR, BLUE_HOUR, AUTUMN_MAPLE,
    SPRING_MEADOW, TROPICAL_AQUA, DESERT_MIRAGE, DEEP_OCEAN, VOLCANO_LAVA,
    // 6. Pastel (10)
    COTTON_CANDY, PEACH_MILK, MATCHA_LATTE, LAVENDER_HAZE, MINT_BREEZE,
    BUTTER_GLOW, SAKURA_DREAM, NORDIC_MINIMAL, BERRY_SORBET, CLOUD_SOFT,
    // 7. Artistic (10)
    NIGHT_VISION, NEGATIVE_INVERT, SOLARIZE_POP, DUOTONE_CYAN_RED, DUOTONE_GOLD_NAVY,
    INFRARED_AERO, THERMAL_HEATMAP, POP_ART_SWAP, SWAP_RB_CHROMA, XRAY_BLUE,
    // 8. Contrast & Light (10)
    HDR_PUNCH, DARK_MOODY, SUNLIGHT_BOOST, VELVET_SHADOWS, CRISPY_CRUSH,
    MOONLIGHT_SILVER, LOW_SAT_LUXURY, HYPER_SAT_VIVID, WARM_TUNGSTEN, COOL_FLUORESCENT,
    // 9. Tone & Tint (10)
    AMBER_WHISKEY, COBALT_DEEP, FOREST_PINE, CRIMSON_WINE, VIOLET_DUSK,
    TEAL_CYBER, OLIVE_MILITARY, CORAL_BLUSH, INDIGO_NIGHT, CHAMPAGNE_GOLD,
    // 10. Experimental Spectrum (10)
    HUE_SHIFT_60, HUE_SHIFT_120, HUE_SHIFT_180, HUE_SHIFT_240, MATRIX_SWAP_GBR,
    MATRIX_SWAP_BRG, NEGATIVE_WARM, NEGATIVE_CYBER, CHROMATIC_SPLIT_TONE, TRIPPY_PRISM
}

data class StudioEffect(
    val id: String,
    val displayName: String,
    val category: EffectCategory,
    val type: EffectType,
    val accentStart: Color,
    val accentEnd: Color,
    val restingPoseProgress: Float = 0.45f,
    val videoFamily: VideoFxFamily = VideoFxFamily.ALL,
    val cameraFamily: CameraFxFamily = CameraFxFamily.ALL,
    val colorFamily: ColorFxFamily = ColorFxFamily.ALL
)

object StudioEffectCatalog {
    val allEffects: List<StudioEffect> = listOf(
        // ==================== VIDEO FX (100) ====================
        StudioEffect("vhs_scan", "VHS Retro", EffectCategory.VIDEO, EffectType.VHS_SCANLINE, Color(0xFF00E5FF), Color(0xFFFF4D6D), 0.42f, VideoFxFamily.RETRO),
        StudioEffect("crt_screen", "CRT Layar", EffectCategory.VIDEO, EffectType.CRT_MONITOR, Color(0xFF38BDF8), Color(0xFF6366F1), 0.48f, VideoFxFamily.RETRO),
        StudioEffect("tv_static", "TV Rusak", EffectCategory.VIDEO, EffectType.TV_STATIC_ROLL, Color(0xFFCBD5E1), Color(0xFF475569), 0.36f, VideoFxFamily.RETRO),
        StudioEffect("super8", "Super 8 Film", EffectCategory.VIDEO, EffectType.SUPER8_FILM, Color(0xFFF59E0B), Color(0xFF78350F), 0.44f, VideoFxFamily.RETRO),
        StudioEffect("cctv_cam", "Kamera CCTV", EffectCategory.VIDEO, EffectType.CCTV_CAM, Color(0xFFEF4444), Color(0xFF94A3B8), 0.25f, VideoFxFamily.RETRO),
        StudioEffect("viewfinder", "Rekam REC", EffectCategory.VIDEO, EffectType.VIEWFINDER_REC, Color(0xFFFF3D6B), Color(0xFFF8FAFC), 0.30f, VideoFxFamily.RETRO),
        StudioEffect("betamax", "Pita Betamax", EffectCategory.VIDEO, EffectType.BETAMAX_TAPE, Color(0xFFA855F7), Color(0xFF00E5FF), 0.52f, VideoFxFamily.RETRO),
        StudioEffect("gameboy_lcd", "Layar Piksel", EffectCategory.VIDEO, EffectType.GAMEBOY_LCD, Color(0xFF84CC16), Color(0xFF365314), 0.45f, VideoFxFamily.RETRO),
        StudioEffect("projector_old", "Proyektor Tua", EffectCategory.VIDEO, EffectType.OLD_PROJECTOR, Color(0xFFFDE68A), Color(0xFF92400E), 0.38f, VideoFxFamily.RETRO),
        StudioEffect("thermal_radar", "Radar Termal", EffectCategory.VIDEO, EffectType.THERMAL_RADAR, Color(0xFF39FF88), Color(0xFF065F46), 0.35f, VideoFxFamily.RETRO),

        StudioEffect("rgb_shift", "RGB Shift", EffectCategory.VIDEO, EffectType.RGB_SHIFT, Color(0xFF00E5FF), Color(0xFFFF2A85), 0.38f, VideoFxFamily.GLITCH),
        StudioEffect("slice_glitch", "Slice Glitch", EffectCategory.VIDEO, EffectType.SLICE_GLITCH, Color(0xFFFF007F), Color(0xFF00E5FF), 0.42f, VideoFxFamily.GLITCH),
        StudioEffect("datamosh", "Data Mosh", EffectCategory.VIDEO, EffectType.DATAMOSH_BLOCKS, Color(0xFF39FF88), Color(0xFFA855F7), 0.46f, VideoFxFamily.GLITCH),
        StudioEffect("matrix_code", "Kode Matrix", EffectCategory.VIDEO, EffectType.MATRIX_CODE, Color(0xFF22C55E), Color(0xFF14532D), 0.40f, VideoFxFamily.GLITCH),
        StudioEffect("signal_noise", "Sinyal Noise", EffectCategory.VIDEO, EffectType.SIGNAL_NOISE, Color(0xFFE2E8F0), Color(0xFF334155), 0.35f, VideoFxFamily.GLITCH),
        StudioEffect("chroma_edge", "Chroma Tepi", EffectCategory.VIDEO, EffectType.CHROMATIC_EDGE, Color(0xFF06B6D4), Color(0xFFF43F5E), 0.50f, VideoFxFamily.GLITCH),
        StudioEffect("split_2", "Belah 2 Layar", EffectCategory.VIDEO, EffectType.SPLIT_MIRROR_2, Color(0xFF00E5FF), Color(0xFF6366F1), 0.50f, VideoFxFamily.GLITCH),
        StudioEffect("quad_4", "Grid 4 Layar", EffectCategory.VIDEO, EffectType.QUAD_GRID_4, Color(0xFFA855F7), Color(0xFFEC4899), 0.50f, VideoFxFamily.GLITCH),
        StudioEffect("kaleido_6", "Prisma 6 Sisi", EffectCategory.VIDEO, EffectType.KALEIDO_PRISM, Color(0xFF38BDF8), Color(0xFFF472B6), 0.34f, VideoFxFamily.GLITCH),
        StudioEffect("bitcrush", "Bitcrush Blok", EffectCategory.VIDEO, EffectType.BITCRUSH_CHECKER, Color(0xFF10B981), Color(0xFF06B6D4), 0.44f, VideoFxFamily.GLITCH),

        StudioEffect("light_leak", "Light Leak", EffectCategory.VIDEO, EffectType.LIGHT_LEAK, Color(0xFFFF9E00), Color(0xFFFF4D6D), 0.45f, VideoFxFamily.LIGHT),
        StudioEffect("anamorphic", "Flare Biru", EffectCategory.VIDEO, EffectType.ANAMORPHIC_FLARE, Color(0xFF00E5FF), Color(0xFF3B82F6), 0.50f, VideoFxFamily.LIGHT),
        StudioEffect("sunburst", "Sinar Surya", EffectCategory.VIDEO, EffectType.SUNBURST_RAYS, Color(0xFFFBBF24), Color(0xFFF97316), 0.40f, VideoFxFamily.LIGHT),
        StudioEffect("prism_band", "Prisma Pelangi", EffectCategory.VIDEO, EffectType.PRISM_RAINBOW, Color(0xFFFF4D6D), Color(0xFF00E5FF), 0.45f, VideoFxFamily.LIGHT),
        StudioEffect("angel_halo", "Halo Cahaya", EffectCategory.VIDEO, EffectType.ANGEL_HALO, Color(0xFFFEF08A), Color(0xFFF59E0B), 0.42f, VideoFxFamily.LIGHT),
        StudioEffect("spotlight", "Sorot Panggung", EffectCategory.VIDEO, EffectType.STAGE_SPOTLIGHT, Color(0xFFE0F2FE), Color(0xFF6366F1), 0.38f, VideoFxFamily.LIGHT),
        StudioEffect("lens_mist", "Lensa Embun", EffectCategory.VIDEO, EffectType.FROSTED_MIST_LENS, Color(0xFFF1F5F9), Color(0xFF94A3B8), 0.55f, VideoFxFamily.LIGHT),
        StudioEffect("starburst", "Kilau Bintang", EffectCategory.VIDEO, EffectType.STARBURST_GLINT, Color(0xFFFFFFFF), Color(0xFF38BDF8), 0.35f, VideoFxFamily.LIGHT),
        StudioEffect("god_rays", "Sinar Ilahi", EffectCategory.VIDEO, EffectType.GOD_RAYS, Color(0xFFFDE047), Color(0xFFFB923C), 0.45f, VideoFxFamily.LIGHT),
        StudioEffect("neon_rim", "Tepi Neon", EffectCategory.VIDEO, EffectType.NEON_RIM_BORDER, Color(0xFF00E5FF), Color(0xFFFF007F), 0.40f, VideoFxFamily.LIGHT),

        StudioEffect("rain_streaks", "Hujan Neon", EffectCategory.VIDEO, EffectType.RAIN_STREAKS, Color(0xFF38BDF8), Color(0xFF00E5FF), 0.35f, VideoFxFamily.PARTICLE),
        StudioEffect("snow_dust", "Salju Halus", EffectCategory.VIDEO, EffectType.SNOW_PARTICLES, Color(0xFFE0F2FE), Color(0xFF93C5FD), 0.40f, VideoFxFamily.PARTICLE),
        StudioEffect("heavy_storm", "Hujan Deras", EffectCategory.VIDEO, EffectType.HEAVY_STORM, Color(0xFFCBD5E1), Color(0xFF3B82F6), 0.42f, VideoFxFamily.PARTICLE),
        StudioEffect("embers", "Bara Api", EffectCategory.VIDEO, EffectType.VOLCANIC_EMBERS, Color(0xFFFF5400), Color(0xFFFFD166), 0.46f, VideoFxFamily.PARTICLE),
        StudioEffect("fireflies", "Kunang-Kunang", EffectCategory.VIDEO, EffectType.FIREFLIES_GLOW, Color(0xFFBEF264), Color(0xFFFACC15), 0.48f, VideoFxFamily.PARTICLE),
        StudioEffect("autumn_leaf", "Daun Gugur", EffectCategory.VIDEO, EffectType.AUTUMN_LEAVES, Color(0xFFF97316), Color(0xFFB45309), 0.44f, VideoFxFamily.PARTICLE),
        StudioEffect("sakura", "Kelopak Sakura", EffectCategory.VIDEO, EffectType.SAKURA_PETALS, Color(0xFFF9A8D4), Color(0xFFF43F5E), 0.42f, VideoFxFamily.PARTICLE),
        StudioEffect("bubbles", "Gelembung", EffectCategory.VIDEO, EffectType.SOAP_BUBBLES, Color(0xFF67E8F9), Color(0xFFC084FC), 0.45f, VideoFxFamily.PARTICLE),
        StudioEffect("cosmic_dust", "Debu Kosmik", EffectCategory.VIDEO, EffectType.COSMIC_DUST, Color(0xFFE0E7FF), Color(0xFF818CF8), 0.50f, VideoFxFamily.PARTICLE),
        StudioEffect("sparks_up", "Percikan Api", EffectCategory.VIDEO, EffectType.FOUNTAIN_SPARKS, Color(0xFFFDE047), Color(0xFFFF5400), 0.40f, VideoFxFamily.PARTICLE),

        StudioEffect("bokeh_float", "Bokeh Glow", EffectCategory.VIDEO, EffectType.BOKEH_FLOAT, Color(0xFFFFD166), Color(0xFFA855F7), 0.45f, VideoFxFamily.BOKEH),
        StudioEffect("bokeh_heart", "Bokeh Hati", EffectCategory.VIDEO, EffectType.BOKEH_HEARTS, Color(0xFFFF4D6D), Color(0xFFF472B6), 0.42f, VideoFxFamily.BOKEH),
        StudioEffect("bokeh_hex", "Bokeh Hexa", EffectCategory.VIDEO, EffectType.BOKEH_HEXAGONS, Color(0xFF38BDF8), Color(0xFF818CF8), 0.48f, VideoFxFamily.BOKEH),
        StudioEffect("diamond_spark", "Kilau Berlian", EffectCategory.VIDEO, EffectType.DIAMOND_SPARKLES, Color(0xFFFFFFFF), Color(0xFF00E5FF), 0.36f, VideoFxFamily.BOKEH),
        StudioEffect("confetti", "Konfeti Pesta", EffectCategory.VIDEO, EffectType.PARTY_CONFETTI, Color(0xFFFF4D6D), Color(0xFF39FF88), 0.45f, VideoFxFamily.BOKEH),
        StudioEffect("gold_ribbon", "Pita Emas", EffectCategory.VIDEO, EffectType.GOLD_STREAMERS, Color(0xFFFACC15), Color(0xFFD97706), 0.44f, VideoFxFamily.BOKEH),
        StudioEffect("shooting_star", "Bintang Jatuh", EffectCategory.VIDEO, EffectType.SHOOTING_STARS, Color(0xFFE0F2FE), Color(0xFF38BDF8), 0.38f, VideoFxFamily.BOKEH),
        StudioEffect("fairy_dust", "Bubuk Peri", EffectCategory.VIDEO, EffectType.FAIRY_SPIRAL, Color(0xFFF0ABFC), Color(0xFF67E8F9), 0.42f, VideoFxFamily.BOKEH),
        StudioEffect("lanterns", "Lampion Malam", EffectCategory.VIDEO, EffectType.NIGHT_LANTERNS, Color(0xFFFB923C), Color(0xFFDC2626), 0.50f, VideoFxFamily.BOKEH),
        StudioEffect("glass_sheen", "Kilap Kaca", EffectCategory.VIDEO, EffectType.GLASS_SHEEN, Color(0xFFFFFFFF), Color(0xFF94A3B8), 0.48f, VideoFxFamily.BOKEH),

        StudioEffect("vignette_pulse", "Vignette", EffectCategory.VIDEO, EffectType.VIGNETTE_PULSE, Color(0xFF5B6CFF), Color(0xFF00E5FF), 0.55f, VideoFxFamily.FRAME),
        StudioEffect("letterbox", "Sinema 2.39", EffectCategory.VIDEO, EffectType.CINEMA_LETTERBOX, Color(0xFF94A3B8), Color(0xFF0F172A), 0.60f, VideoFxFamily.FRAME),
        StudioEffect("pillar_frame", "Pilar Emas", EffectCategory.VIDEO, EffectType.PILLAR_FRAME, Color(0xFFFBBF24), Color(0xFF1E293B), 0.55f, VideoFxFamily.FRAME),
        StudioEffect("polaroid", "Bingkai Foto", EffectCategory.VIDEO, EffectType.POLAROID_BORDER, Color(0xFFF8FAFC), Color(0xFFCBD5E1), 0.50f, VideoFxFamily.FRAME),
        StudioEffect("film_35mm", "Rol Film 35mm", EffectCategory.VIDEO, EffectType.FILM_SPROCKETS, Color(0xFFF59E0B), Color(0xFF1E293B), 0.42f, VideoFxFamily.FRAME),
        StudioEffect("cyber_frame", "Sudut Cyber", EffectCategory.VIDEO, EffectType.CYBER_BRACKETS, Color(0xFF00E5FF), Color(0xFFA855F7), 0.40f, VideoFxFamily.FRAME),
        StudioEffect("glass_crack", "Kaca Pecah", EffectCategory.VIDEO, EffectType.SHATTERED_GLASS, Color(0xFFE2E8F0), Color(0xFF38BDF8), 0.50f, VideoFxFamily.FRAME),
        StudioEffect("iris_mask", "Masker Iris", EffectCategory.VIDEO, EffectType.KEYHOLE_IRIS, Color(0xFF818CF8), Color(0xFF090A0F), 0.50f, VideoFxFamily.FRAME),
        StudioEffect("burn_edge", "Tepi Terbakar", EffectCategory.VIDEO, EffectType.BURNING_EDGE, Color(0xFFFF5400), Color(0xFF451A03), 0.45f, VideoFxFamily.FRAME),
        StudioEffect("comic_frame", "Bingkai Komik", EffectCategory.VIDEO, EffectType.COMIC_INK_FRAME, Color(0xFFFACC15), Color(0xFFFF3D6B), 0.48f, VideoFxFamily.FRAME),

        StudioEffect("lightning_blue", "Petir Biru", EffectCategory.VIDEO, EffectType.BLUE_LIGHTNING, Color(0xFF00E5FF), Color(0xFF3B82F6), 0.32f, VideoFxFamily.ENERGY),
        StudioEffect("plasma_arc", "Busur Plasma", EffectCategory.VIDEO, EffectType.PLASMA_ARCS, Color(0xFFC084FC), Color(0xFF00E5FF), 0.38f, VideoFxFamily.ENERGY),
        StudioEffect("shockwave", "Gelombang Kejut", EffectCategory.VIDEO, EffectType.SHOCKWAVE_RINGS, Color(0xFF38BDF8), Color(0xFFFFFFFF), 0.40f, VideoFxFamily.ENERGY),
        StudioEffect("fire_aura", "Aura Api", EffectCategory.VIDEO, EffectType.FIRE_AURA_BOTTOM, Color(0xFFFF5400), Color(0xFFFACC15), 0.44f, VideoFxFamily.ENERGY),
        StudioEffect("plasma_ring", "Cincin Energi", EffectCategory.VIDEO, EffectType.SPINNING_PLASMA_RING, Color(0xFF00E5FF), Color(0xFFFF3D6B), 0.35f, VideoFxFamily.ENERGY),
        StudioEffect("sonar_pulse", "Pulsa Sonar", EffectCategory.VIDEO, EffectType.SONAR_PULSE, Color(0xFF39FF88), Color(0xFF00E5FF), 0.45f, VideoFxFamily.ENERGY),
        StudioEffect("cross_laser", "Laser Silang", EffectCategory.VIDEO, EffectType.CROSS_LASERS, Color(0xFFFF0055), Color(0xFF00E5FF), 0.36f, VideoFxFamily.ENERGY),
        StudioEffect("vortex_swirl", "Pusaran Vortex", EffectCategory.VIDEO, EffectType.VORTEX_SWIRL, Color(0xFFA855F7), Color(0xFF38BDF8), 0.42f, VideoFxFamily.ENERGY),
        StudioEffect("hex_shield", "Perisai Hexa", EffectCategory.VIDEO, EffectType.HEX_SHIELD_PULSE, Color(0xFF00E5FF), Color(0xFF22D3EE), 0.48f, VideoFxFamily.ENERGY),
        StudioEffect("nova_burst", "Ledakan Nova", EffectCategory.VIDEO, EffectType.NOVA_BURST, Color(0xFFFDE047), Color(0xFFFF4D6D), 0.34f, VideoFxFamily.ENERGY),

        StudioEffect("laser_grid", "Grid Laser", EffectCategory.VIDEO, EffectType.LASER_GRID, Color(0xFF00E5FF), Color(0xFFA855F7), 0.45f, VideoFxFamily.GEOMETRY),
        StudioEffect("tunnel_box", "Terowong Kotak", EffectCategory.VIDEO, EffectType.NEON_TUNNEL_BOX, Color(0xFFFF007F), Color(0xFF00E5FF), 0.40f, VideoFxFamily.GEOMETRY),
        StudioEffect("tunnel_ring", "Terowong Cincin", EffectCategory.VIDEO, EffectType.CIRCLE_TUNNEL, Color(0xFF38BDF8), Color(0xFFA855F7), 0.42f, VideoFxFamily.GEOMETRY),
        StudioEffect("dot_matrix", "Matriks Gelombang", EffectCategory.VIDEO, EffectType.DOT_WAVE_MATRIX, Color(0xFF39FF88), Color(0xFF00E5FF), 0.38f, VideoFxFamily.GEOMETRY),
        StudioEffect("speed_lines", "Garis Aksi", EffectCategory.VIDEO, EffectType.ANIME_SPEED_LINES, Color(0xFFFFFFFF), Color(0xFF00E5FF), 0.34f, VideoFxFamily.GEOMETRY),
        StudioEffect("eq_bars", "Spektrum Beat", EffectCategory.VIDEO, EffectType.AUDIO_EQ_BARS, Color(0xFF00E5FF), Color(0xFFFF3D6B), 0.36f, VideoFxFamily.GEOMETRY),
        StudioEffect("synth_wave", "Gunung Synth", EffectCategory.VIDEO, EffectType.SYNTH_MOUNTAINS, Color(0xFFFF4D6D), Color(0xFFA855F7), 0.45f, VideoFxFamily.GEOMETRY),
        StudioEffect("tri_mesh", "Kisi Segitiga", EffectCategory.VIDEO, EffectType.TRIANGLE_MESH, Color(0xFF818CF8), Color(0xFF38BDF8), 0.48f, VideoFxFamily.GEOMETRY),
        StudioEffect("hypno_spiral", "Spiral Hipnotis", EffectCategory.VIDEO, EffectType.HYPNO_SPIRAL, Color(0xFFF472B6), Color(0xFF6366F1), 0.40f, VideoFxFamily.GEOMETRY),
        StudioEffect("hud_target", "Target HUD", EffectCategory.VIDEO, EffectType.HUD_TELEMETRY, Color(0xFF00E5FF), Color(0xFF39FF88), 0.35f, VideoFxFamily.GEOMETRY),

        StudioEffect("film_grain", "Film Grain", EffectCategory.VIDEO, EffectType.FILM_GRAIN, Color(0xFF94A3B8), Color(0xFFE2E8F0), 0.50f, VideoFxFamily.TEXTURE),
        StudioEffect("pixel_mosaic", "Mozaik", EffectCategory.VIDEO, EffectType.PIXEL_MOSAIC, Color(0xFF39FF88), Color(0xFF00E5FF), 0.50f, VideoFxFamily.TEXTURE),
        StudioEffect("halftone_dots", "Halftone", EffectCategory.VIDEO, EffectType.HALFTONE_DOTS, Color(0xFFFF4D6D), Color(0xFFFFD166), 0.50f, VideoFxFamily.TEXTURE),
        StudioEffect("pencil_sketch", "Sketsa Pensil", EffectCategory.VIDEO, EffectType.PENCIL_HATCH, Color(0xFFE2E8F0), Color(0xFF64748B), 0.48f, VideoFxFamily.TEXTURE),
        StudioEffect("canvas_weave", "Kanvas Lukis", EffectCategory.VIDEO, EffectType.CANVAS_WEAVE, Color(0xFFFDE68A), Color(0xFFD97706), 0.50f, VideoFxFamily.TEXTURE),
        StudioEffect("paper_fold", "Kertas Lipat", EffectCategory.VIDEO, EffectType.CRUMPLED_FOLDS, Color(0xFFF1F5F9), Color(0xFF94A3B8), 0.45f, VideoFxFamily.TEXTURE),
        StudioEffect("paint_drip", "Tetesan Cat", EffectCategory.VIDEO, EffectType.PAINT_DRIPS, Color(0xFFFF3D6B), Color(0xFF00E5FF), 0.55f, VideoFxFamily.TEXTURE),
        StudioEffect("crayon_doodle", "Coretan Pop", EffectCategory.VIDEO, EffectType.CRAYON_DOODLE, Color(0xFFFACC15), Color(0xFFEC4899), 0.42f, VideoFxFamily.TEXTURE),
        StudioEffect("ice_crystals", "Kristal Es", EffectCategory.VIDEO, EffectType.FROST_CRYSTALS, Color(0xFFBAE6FD), Color(0xFFFFFFFF), 0.52f, VideoFxFamily.TEXTURE),
        StudioEffect("ink_blot", "Tinta Hitam", EffectCategory.VIDEO, EffectType.INK_BLOT_FRAME, Color(0xFF475569), Color(0xFF090A0F), 0.50f, VideoFxFamily.TEXTURE),

        StudioEffect("morning_fog", "Kabut Pagi", EffectCategory.VIDEO, EffectType.MORNING_FOG, Color(0xFFE2E8F0), Color(0xFF94A3B8), 0.45f, VideoFxFamily.ATMOS),
        StudioEffect("stage_smoke", "Asap Panggung", EffectCategory.VIDEO, EffectType.STAGE_SMOKE, Color(0xFFA855F7), Color(0xFF00E5FF), 0.42f, VideoFxFamily.ATMOS),
        StudioEffect("aurora", "Aurora Langit", EffectCategory.VIDEO, EffectType.AURORA_CURTAIN, Color(0xFF39FF88), Color(0xFFA855F7), 0.46f, VideoFxFamily.ATMOS),
        StudioEffect("flash_beat", "Flash Beat", EffectCategory.VIDEO, EffectType.BEAT_FLASH_FX, Color(0xFFFFFFFF), Color(0xFFFFD166), 0.16f, VideoFxFamily.ATMOS),
        StudioEffect("shutter_blink", "Kedip Rana", EffectCategory.VIDEO, EffectType.SHUTTER_BLINK, Color(0xFF64748B), Color(0xFF090A0F), 0.18f, VideoFxFamily.ATMOS),
        StudioEffect("light_curtain", "Tirai Cahaya", EffectCategory.VIDEO, EffectType.LIGHT_CURTAINS, Color(0xFF38BDF8), Color(0xFFFDE047), 0.40f, VideoFxFamily.ATMOS),
        StudioEffect("scanner_beam", "Sinar Scan", EffectCategory.VIDEO, EffectType.SCANNER_BEAM, Color(0xFF00E5FF), Color(0xFF39FF88), 0.35f, VideoFxFamily.ATMOS),
        StudioEffect("heat_haze", "Fatamorgana", EffectCategory.VIDEO, EffectType.HEAT_SHIMMER, Color(0xFFFB923C), Color(0xFFFDE047), 0.44f, VideoFxFamily.ATMOS),
        StudioEffect("water_drops", "Embun Kaca", EffectCategory.VIDEO, EffectType.LENS_WATER_DROPS, Color(0xFFBAE6FD), Color(0xFF38BDF8), 0.48f, VideoFxFamily.ATMOS),
        StudioEffect("double_rainbow", "Pelangi Ganda", EffectCategory.VIDEO, EffectType.DOUBLE_RAINBOW, Color(0xFFFF4D6D), Color(0xFF38BDF8), 0.50f, VideoFxFamily.ATMOS),

        // ==================== CAMERA FX (100) ====================
        StudioEffect("beat_zoom", "Beat Zoom", EffectCategory.CAMERA, EffectType.BEAT_ZOOM, Color(0xFFFF4D6D), Color(0xFF00E5FF), 0.25f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("dolly_zoom", "Dolly Push", EffectCategory.CAMERA, EffectType.DOLLY_ZOOM, Color(0xFF00E5FF), Color(0xFF39FF88), 0.65f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("crash_zoom", "Crash Zoom", EffectCategory.CAMERA, EffectType.CRASH_ZOOM_IN, Color(0xFFFF3D6B), Color(0xFFFACC15), 0.80f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("pull_back", "Tarik Mundur", EffectCategory.CAMERA, EffectType.PULL_BACK_SNAP, Color(0xFF38BDF8), Color(0xFF6366F1), 0.22f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("breathe_slow", "Napas Lensa", EffectCategory.CAMERA, EffectType.BREATHE_SLOW, Color(0xFF39FF88), Color(0xFF06B6D4), 0.30f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("triple_pump", "Pompa 3x", EffectCategory.CAMERA, EffectType.TRIPLE_PUMP, Color(0xFFFF5400), Color(0xFFFF007F), 0.40f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("elastic_zoom", "Zoom Elastis", EffectCategory.CAMERA, EffectType.ELASTIC_ZOOM, Color(0xFFA855F7), Color(0xFF00E5FF), 0.36f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("zoom_tl", "Zoom Kiri Atas", EffectCategory.CAMERA, EffectType.CORNER_ZOOM_TL, Color(0xFF38BDF8), Color(0xFFF472B6), 0.55f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("zoom_br", "Zoom Kanan Bawah", EffectCategory.CAMERA, EffectType.CORNER_ZOOM_BR, Color(0xFFF59E0B), Color(0xFFEC4899), 0.55f, cameraFamily = CameraFxFamily.ZOOM),
        StudioEffect("vertigo_z", "Efek Vertigo", EffectCategory.CAMERA, EffectType.VERTIGO_Z, Color(0xFF00E5FF), Color(0xFF818CF8), 0.45f, cameraFamily = CameraFxFamily.ZOOM),

        StudioEffect("handheld_shake", "Handheld", EffectCategory.CAMERA, EffectType.HANDHELD_SHAKE, Color(0xFF38BDF8), Color(0xFF818CF8), 0.32f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("quake_impact", "Gempa Beat", EffectCategory.CAMERA, EffectType.QUAKE_IMPACT, Color(0xFFFF5400), Color(0xFFFFD166), 0.28f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("heart_throb", "Detak Pump", EffectCategory.CAMERA, EffectType.HEART_THROB, Color(0xFFFF4D6D), Color(0xFFE11D48), 0.22f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("bass_kick", "Tendang Bass", EffectCategory.CAMERA, EffectType.BASS_KICK_LOW, Color(0xFFEF4444), Color(0xFFF59E0B), 0.20f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("snare_pop", "Sentak Snare", EffectCategory.CAMERA, EffectType.SNARE_POP, Color(0xFF00E5FF), Color(0xFF39FF88), 0.24f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("micro_jitter", "Getar Mikro", EffectCategory.CAMERA, EffectType.MICRO_JITTERS, Color(0xFFE2E8F0), Color(0xFF38BDF8), 0.35f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("shock_x", "Hentak Samping", EffectCategory.CAMERA, EffectType.EARTH_SHOCK_X, Color(0xFFFF007F), Color(0xFFA855F7), 0.26f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("turbulence", "Turbulensi", EffectCategory.CAMERA, EffectType.TURBULENCE_JET, Color(0xFF6366F1), Color(0xFF38BDF8), 0.38f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("drop_bounce", "Jatuh Mantul", EffectCategory.CAMERA, EffectType.DROP_BOUNCE_CAM, Color(0xFFFACC15), Color(0xFFFF5400), 0.30f, cameraFamily = CameraFxFamily.SHAKE),
        StudioEffect("punch_cw", "Pukul Putar", EffectCategory.CAMERA, EffectType.PUNCH_IMPACT_CW, Color(0xFFFF3D6B), Color(0xFF00E5FF), 0.22f, cameraFamily = CameraFxFamily.SHAKE),

        StudioEffect("speed_whip", "Whip Pan", EffectCategory.CAMERA, EffectType.SPEED_WHIP, Color(0xFF00E5FF), Color(0xFFFF9E00), 0.35f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("whip_vertical", "Whip Vertikal", EffectCategory.CAMERA, EffectType.WHIP_UP_DOWN, Color(0xFF38BDF8), Color(0xFFA855F7), 0.35f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("whip_diag", "Whip Diagonal", EffectCategory.CAMERA, EffectType.WHIP_DIAGONAL, Color(0xFFFF4D6D), Color(0xFF00E5FF), 0.32f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("slide_left", "Geser Kiri", EffectCategory.CAMERA, EffectType.SLIDE_LEFT_SNAP, Color(0xFF39FF88), Color(0xFF06B6D4), 0.25f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("slide_right", "Geser Kanan", EffectCategory.CAMERA, EffectType.SLIDE_RIGHT_SNAP, Color(0xFFA855F7), Color(0xFFF472B6), 0.25f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("pan_patrol", "Patroli Lateral", EffectCategory.CAMERA, EffectType.PAN_PATROL_H, Color(0xFF38BDF8), Color(0xFFE0F2FE), 0.30f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("scan_vert", "Slider Naik", EffectCategory.CAMERA, EffectType.ELEVATOR_SCAN_V, Color(0xFFFBBF24), Color(0xFFF59E0B), 0.30f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("l_glide", "Gerak L-Shape", EffectCategory.CAMERA, EffectType.L_SHAPE_GLIDE, Color(0xFF818CF8), Color(0xFF00E5FF), 0.42f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("snap_rush", "Luncur Cepat", EffectCategory.CAMERA, EffectType.SNAP_PAN_RUSH, Color(0xFFFF0055), Color(0xFFFDE047), 0.60f, cameraFamily = CameraFxFamily.PAN),
        StudioEffect("drone_strafe", "Strafe Drone", EffectCategory.CAMERA, EffectType.DRONE_STRAFE, Color(0xFF22D3EE), Color(0xFF3B82F6), 0.34f, cameraFamily = CameraFxFamily.PAN),

        StudioEffect("pendulum_sway", "Ayun Kamera", EffectCategory.CAMERA, EffectType.PENDULUM_SWAY, Color(0xFFA855F7), Color(0xFF38BDF8), 0.25f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("spin_cw", "Putar 360°", EffectCategory.CAMERA, EffectType.SPIN_360_CW, Color(0xFF00E5FF), Color(0xFF6366F1), 0.20f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("spin_ccw", "Putar Balik 360°", EffectCategory.CAMERA, EffectType.SPIN_360_CCW, Color(0xFFFF3D6B), Color(0xFFA855F7), 0.20f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("dutch_tilt", "Miring Sinema", EffectCategory.CAMERA, EffectType.DUTCH_TILT_LOCK, Color(0xFFFACC15), Color(0xFFEF4444), 0.30f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("metronome", "Tik Metronom", EffectCategory.CAMERA, EffectType.METRONOME_TICK, Color(0xFF39FF88), Color(0xFF38BDF8), 0.28f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("barrel_roll", "Barrel Roll", EffectCategory.CAMERA, EffectType.BARREL_ROLL, Color(0xFFFF5400), Color(0xFF00E5FF), 0.32f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("tornado_twist", "Putar Tornado", EffectCategory.CAMERA, EffectType.TORNADO_TWIST, Color(0xFFC084FC), Color(0xFF06B6D4), 0.45f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("swing_top", "Gantung Atas", EffectCategory.CAMERA, EffectType.ANCHOR_SWING_TOP, Color(0xFFF472B6), Color(0xFF818CF8), 0.28f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("swing_bot", "Poros Bawah", EffectCategory.CAMERA, EffectType.ANCHOR_SWING_BOT, Color(0xFF38BDF8), Color(0xFF39FF88), 0.28f, cameraFamily = CameraFxFamily.ROTATE),
        StudioEffect("zigzag_rock", "Goyang Zigzag", EffectCategory.CAMERA, EffectType.ZIGZAG_ROCK, Color(0xFFFB923C), Color(0xFFFACC15), 0.34f, cameraFamily = CameraFxFamily.ROTATE),

        StudioEffect("tilt_3d", "Orbit 3D", EffectCategory.CAMERA, EffectType.TILT_3D, Color(0xFF818CF8), Color(0xFF00E5FF), 0.30f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("pitch_nod", "Angguk 3D", EffectCategory.CAMERA, EffectType.PITCH_NOD_3D, Color(0xFF38BDF8), Color(0xFFA855F7), 0.26f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("yaw_turn", "Toleh 3D", EffectCategory.CAMERA, EffectType.YAW_TURN_3D, Color(0xFFFF4D6D), Color(0xFF6366F1), 0.26f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("card_flip", "Balik Kartu 3D", EffectCategory.CAMERA, EffectType.CARD_FLIP_3D, Color(0xFF00E5FF), Color(0xFFFACC15), 0.14f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("door_left", "Ayun Pintu Kiri", EffectCategory.CAMERA, EffectType.DOOR_SWING_L, Color(0xFF39FF88), Color(0xFF3B82F6), 0.30f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("door_right", "Ayun Pintu Kanan", EffectCategory.CAMERA, EffectType.DOOR_SWING_R, Color(0xFFF472B6), Color(0xFFA855F7), 0.30f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("low_hero", "Sudut Hero 3D", EffectCategory.CAMERA, EffectType.HERO_LOW_ANGLE, Color(0xFFF59E0B), Color(0xFFFF3D6B), 0.50f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("top_down", "Sudut Atas 3D", EffectCategory.CAMERA, EffectType.TOP_DOWN_LOOK, Color(0xFF67E8F9), Color(0xFF818CF8), 0.50f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("iso_float", "Melayang Iso", EffectCategory.CAMERA, EffectType.ISOMETRIC_FLOAT, Color(0xFF00E5FF), Color(0xFF39FF88), 0.36f, cameraFamily = CameraFxFamily.THREE_D),
        StudioEffect("gyro_3d", "Giroskop 3D", EffectCategory.CAMERA, EffectType.GYRO_TUMBLE_3D, Color(0xFFA855F7), Color(0xFFFF4D6D), 0.24f, cameraFamily = CameraFxFamily.THREE_D),

        StudioEffect("orbit_cw", "Lingkar Kanan", EffectCategory.CAMERA, EffectType.CIRCLE_ORBIT_CW, Color(0xFF00E5FF), Color(0xFF3B82F6), 0.28f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("orbit_ccw", "Lingkar Kiri", EffectCategory.CAMERA, EffectType.CIRCLE_ORBIT_CCW, Color(0xFFF472B6), Color(0xFFA855F7), 0.28f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("figure_8", "Angka Delapan", EffectCategory.CAMERA, EffectType.FIGURE_EIGHT, Color(0xFF39FF88), Color(0xFF00E5FF), 0.22f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("lissajous_32", "Kurva Harmoni", EffectCategory.CAMERA, EffectType.LISSAJOUS_3_2, Color(0xFFFACC15), Color(0xFFEC4899), 0.30f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("spiral_in", "Spiral Masuk", EffectCategory.CAMERA, EffectType.SPIRAL_IN_ORBIT, Color(0xFF00E5FF), Color(0xFFA855F7), 0.58f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("spiral_out", "Spiral Keluar", EffectCategory.CAMERA, EffectType.SPIRAL_OUT_ORBIT, Color(0xFFFF5400), Color(0xFFFACC15), 0.42f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("ellipse_wide", "Elips Lebar", EffectCategory.CAMERA, EffectType.ELLIPSE_WIDE, Color(0xFF38BDF8), Color(0xFF818CF8), 0.25f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("ellipse_tall", "Elips Tinggi", EffectCategory.CAMERA, EffectType.ELLIPSE_TALL, Color(0xFFA855F7), Color(0xFFF43F5E), 0.25f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("square_patrol", "Patroli Kotak", EffectCategory.CAMERA, EffectType.SQUARE_PATROL, Color(0xFF39FF88), Color(0xFF06B6D4), 0.38f, cameraFamily = CameraFxFamily.ORBIT),
        StudioEffect("diamond_loop", "Lintas Berlian", EffectCategory.CAMERA, EffectType.DIAMOND_LOOP, Color(0xFFE0F2FE), Color(0xFF00E5FF), 0.32f, cameraFamily = CameraFxFamily.ORBIT),

        StudioEffect("kb_in_right", "Ken Burns Maju", EffectCategory.CAMERA, EffectType.KEN_BURNS_IN_R, Color(0xFFFBBF24), Color(0xFF38BDF8), 0.65f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("kb_out_left", "Ken Burns Mundur", EffectCategory.CAMERA, EffectType.KEN_BURNS_OUT_L, Color(0xFF94A3B8), Color(0xFF38BDF8), 0.30f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("drift_up", "Melayang Naik", EffectCategory.CAMERA, EffectType.DRIFT_FLOAT_UP, Color(0xFFBAE6FD), Color(0xFF6366F1), 0.55f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("crane_down", "Kamera Turun", EffectCategory.CAMERA, EffectType.CRANE_DESCEND, Color(0xFFFDE047), Color(0xFFF97316), 0.50f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("cine_pan", "Pan Sinematik", EffectCategory.CAMERA, EffectType.CINE_BREATHE_PAN, Color(0xFF00E5FF), Color(0xFF818CF8), 0.45f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("parallax_shift", "Geser Paralaks", EffectCategory.CAMERA, EffectType.PARALLAX_SHIFT, Color(0xFFA855F7), Color(0xFF38BDF8), 0.35f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("dolly_rev", "Dolly Tarik", EffectCategory.CAMERA, EffectType.DOLLY_VERTIGO_REV, Color(0xFF39FF88), Color(0xFF0EA5E9), 0.45f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("tilt_reveal", "Ungkap Miring", EffectCategory.CAMERA, EffectType.SLOW_TILT_REVEAL, Color(0xFFF472B6), Color(0xFF6366F1), 0.25f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("creep_in", "Merayap Dekat", EffectCategory.CAMERA, EffectType.SMOOTH_CREEP_Z, Color(0xFFEF4444), Color(0xFF1E293B), 0.72f, cameraFamily = CameraFxFamily.CINEMA),
        StudioEffect("horizon_glide", "Luncur Horizon", EffectCategory.CAMERA, EffectType.HORIZON_GLIDE, Color(0xFF67E8F9), Color(0xFFFBBF24), 0.30f, cameraFamily = CameraFxFamily.CINEMA),

        StudioEffect("strobe_flash", "Kilat Strobe", EffectCategory.CAMERA, EffectType.STROBE_FLASH, Color(0xFFFFFFFF), Color(0xFF00E5FF), 0.18f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("paparazzi", "Flash Paparazzi", EffectCategory.CAMERA, EffectType.PAPARAZZI_BURST, Color(0xFFFFFFFF), Color(0xFFFDE047), 0.20f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("shutter_slam", "Jepret Kamera", EffectCategory.CAMERA, EffectType.SHUTTER_SLAM, Color(0xFFCBD5E1), Color(0xFF0F172A), 0.22f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("rack_focus", "Fokus Napas", EffectCategory.CAMERA, EffectType.RACK_FOCUS_PULSE, Color(0xFF38BDF8), Color(0xFFF1F5F9), 0.32f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("anamorph_squish", "Squish Anamorfik", EffectCategory.CAMERA, EffectType.ANAMORPHIC_SQUISH, Color(0xFF00E5FF), Color(0xFFFF007F), 0.28f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("squash_v", "Karet Vertikal", EffectCategory.CAMERA, EffectType.SQUASH_STRETCH_V, Color(0xFFFACC15), Color(0xFF39FF88), 0.25f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("squash_h", "Karet Samping", EffectCategory.CAMERA, EffectType.SQUASH_STRETCH_H, Color(0xFFF472B6), Color(0xFF38BDF8), 0.25f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("fisheye_pop", "Pop Fisheye", EffectCategory.CAMERA, EffectType.FISHEYE_BULGE, Color(0xFF6366F1), Color(0xFF00E5FF), 0.38f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("cam_vignette", "Napasi Lensa", EffectCategory.CAMERA, EffectType.VIGNETTE_BREATHE_CAM, Color(0xFF818CF8), Color(0xFF090A0F), 0.48f, cameraFamily = CameraFxFamily.OPTIC),
        StudioEffect("chroma_jolt", "Sentak Prisma", EffectCategory.CAMERA, EffectType.CHROMATIC_JOLT, Color(0xFFFF3D6B), Color(0xFF00E5FF), 0.26f, cameraFamily = CameraFxFamily.OPTIC),

        StudioEffect("stopmo_6", "Stop Motion", EffectCategory.CAMERA, EffectType.STOPMOTION_6FPS, Color(0xFFF59E0B), Color(0xFFEC4899), 0.38f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("choppy_walk", "Langkah Patah", EffectCategory.CAMERA, EffectType.CHOPPY_WALK, Color(0xFF39FF88), Color(0xFF38BDF8), 0.30f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("glitch_cam", "Kamera Glitch", EffectCategory.CAMERA, EffectType.GLITCH_SNAP_CAM, Color(0xFF00E5FF), Color(0xFFFF007F), 0.34f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("step_zoom_4", "Zoom 4 Langkah", EffectCategory.CAMERA, EffectType.STEP_ZOOM_4, Color(0xFFA855F7), Color(0xFF00E5FF), 0.62f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("type_jerk", "Hentak Ketik", EffectCategory.CAMERA, EffectType.TYPEWRITER_JERK, Color(0xFFE2E8F0), Color(0xFF6366F1), 0.42f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("tick_tock", "Detik Jam", EffectCategory.CAMERA, EffectType.TICK_TOCK_SNAP, Color(0xFFFACC15), Color(0xFF38BDF8), 0.30f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("jump_cut", "Jump Cut", EffectCategory.CAMERA, EffectType.BLINK_CUT_JUMP, Color(0xFFFF4D6D), Color(0xFFFDE047), 0.40f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("stutter_rev", "Tersendat Maju", EffectCategory.CAMERA, EffectType.STUTTER_REWIND, Color(0xFF22D3EE), Color(0xFFA855F7), 0.48f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("pixel_step", "Geser Piksel", EffectCategory.CAMERA, EffectType.PIXEL_STEP_PAN, Color(0xFF10B981), Color(0xFF84CC16), 0.36f, cameraFamily = CameraFxFamily.STEP),
        StudioEffect("freeze_pop", "Beku Sentak", EffectCategory.CAMERA, EffectType.FRAME_FREEZE_POP, Color(0xFFBAE6FD), Color(0xFFFF3D6B), 0.72f, cameraFamily = CameraFxFamily.STEP),

        StudioEffect("parkour_roll", "Parkour Flip", EffectCategory.CAMERA, EffectType.PARKOUR_ROLL, Color(0xFFFF5400), Color(0xFF00E5FF), 0.24f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("car_drift", "Drift Tikung", EffectCategory.CAMERA, EffectType.DRIFT_CORNER, Color(0xFFFF3D6B), Color(0xFFFACC15), 0.30f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("slam_down", "Banting Layar", EffectCategory.CAMERA, EffectType.IMPACT_SLAM_DOWN, Color(0xFFEF4444), Color(0xFFFB923C), 0.22f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("rocket_launch", "Roket Meluncur", EffectCategory.CAMERA, EffectType.LAUNCH_ROCKET, Color(0xFFFDE047), Color(0xFF38BDF8), 0.55f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("vortex_suck", "Hisap Pusaran", EffectCategory.CAMERA, EffectType.VORTEX_SUCTION, Color(0xFFA855F7), Color(0xFFFF007F), 0.65f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("rebound_spring", "Pegas Kuat", EffectCategory.CAMERA, EffectType.REBOUND_SPRING, Color(0xFF39FF88), Color(0xFF00E5FF), 0.26f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("wave_surf", "Selancar Ombak", EffectCategory.CAMERA, EffectType.WAVE_SURF, Color(0xFF06B6D4), Color(0xFF3B82F6), 0.32f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("pendulum_drop", "Ayun Ekstrem", EffectCategory.CAMERA, EffectType.PENDULUM_DROP, Color(0xFFF472B6), Color(0xFF6366F1), 0.28f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("fpv_dive", "Selam FPV", EffectCategory.CAMERA, EffectType.DRONE_DIVE_FPV, Color(0xFF00E5FF), Color(0xFFFF4D6D), 0.45f, cameraFamily = CameraFxFamily.ACTION),
        StudioEffect("chaos_bounce", "Pantul Acak", EffectCategory.CAMERA, EffectType.CHAOS_BOUNCE, Color(0xFFFACC15), Color(0xFF39FF88), 0.36f, cameraFamily = CameraFxFamily.ACTION),

        // ==================== COLOR GRADE: 1. CINEMA (10) ====================
        StudioEffect("warm_cinema", "Cinema Emas", EffectCategory.COLOR, EffectType.WARM_CINEMA, Color(0xFFFFB703), Color(0xFFFB5607), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("teal_orange", "Teal Orange", EffectCategory.COLOR, EffectType.TEAL_ORANGE, Color(0xFF06B6D4), Color(0xFFF97316), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("kodak_portra", "Portra Lembut", EffectCategory.COLOR, EffectType.KODAK_PORTRA, Color(0xFFFDBA74), Color(0xFFFCE7F3), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("fuji_velvia", "Velvia Tajam", EffectCategory.COLOR, EffectType.FUJI_VELVIA, Color(0xFF10B981), Color(0xFFF43F5E), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("cinestill_800", "CineStill Malam", EffectCategory.COLOR, EffectType.CINESTILL_800T, Color(0xFF0EA5E9), Color(0xFFF43F5E), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("bleach_bypass", "Bleach Keras", EffectCategory.COLOR, EffectType.BLEACH_BYPASS, Color(0xFFCBD5E1), Color(0xFF334155), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("cross_proc", "Silang Retro", EffectCategory.COLOR, EffectType.CROSS_PROCESS, Color(0xFFA3E635), Color(0xFFA855F7), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("faded_matte", "Matte Pudar", EffectCategory.COLOR, EffectType.FADED_MATTE_FILM, Color(0xFF94A3B8), Color(0xFFE2E8F0), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("matrix_tint", "Hijau Matrix", EffectCategory.COLOR, EffectType.HOLLYWOOD_MATRIX, Color(0xFF22C55E), Color(0xFF064E3B), 0.50f, colorFamily = ColorFxFamily.CINEMA),
        StudioEffect("steel_drama", "Baja Drama", EffectCategory.COLOR, EffectType.BLOCKBUSTER_STEEL, Color(0xFF64748B), Color(0xFF1E3A8A), 0.50f, colorFamily = ColorFxFamily.CINEMA),

        // ==================== COLOR GRADE: 2. NEON (10) ====================
        StudioEffect("cyberpunk", "Cyberpunk", EffectCategory.COLOR, EffectType.CYBERPUNK_NEON, Color(0xFF00E5FF), Color(0xFFFF007F), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("vapor_pink", "Vapor Rose", EffectCategory.COLOR, EffectType.VAPOR_PINK, Color(0xFFF472B6), Color(0xFF9333EA), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("outrun_84", "Outrun 84", EffectCategory.COLOR, EffectType.OUTRUN_84, Color(0xFFEC4899), Color(0xFF3B82F6), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("lime_neon", "Neon Limau", EffectCategory.COLOR, EffectType.ELECTRIC_LIME, Color(0xFF84CC16), Color(0xFF0F172A), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("hyper_magenta", "Hiper Magenta", EffectCategory.COLOR, EffectType.HYPER_MAGENTA, Color(0xFFFF007F), Color(0xFF7E22CE), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("uv_glow", "Sinar UV", EffectCategory.COLOR, EffectType.ULTRAVIOLET_UV, Color(0xFF7C3AED), Color(0xFF00E5FF), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("tokyo_night", "Malam Tokyo", EffectCategory.COLOR, EffectType.TOKYO_NIGHT, Color(0xFF2563EB), Color(0xFFFF3D6B), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("acid_trance", "Acid Psikedelik", EffectCategory.COLOR, EffectType.ACID_TRANCE, Color(0xFF39FF88), Color(0xFFFACC15), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("laser_crimson", "Merah Laser", EffectCategory.COLOR, EffectType.LASER_RED_BLACK, Color(0xFFEF4444), Color(0xFF18181B), 0.50f, colorFamily = ColorFxFamily.NEON),
        StudioEffect("gamer_pop", "RGB Kontras", EffectCategory.COLOR, EffectType.GAMER_RGB_POP, Color(0xFF00E5FF), Color(0xFFFF4D6D), 0.50f, colorFamily = ColorFxFamily.NEON),

        // ==================== COLOR GRADE: 3. MONOCHROME (10) ====================
        StudioEffect("noir_bw", "Noir Hitam", EffectCategory.COLOR, EffectType.NOIR_BW, Color(0xFFF8FAFC), Color(0xFF475569), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("silver_halide", "Perak Klasik", EffectCategory.COLOR, EffectType.SILVER_HALIDE, Color(0xFFE2E8F0), Color(0xFF64748B), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("high_key", "Putih Cerah", EffectCategory.COLOR, EffectType.HIGH_KEY_WHITE, Color(0xFFFFFFFF), Color(0xFFCBD5E1), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("charcoal_dark", "Arang Gelap", EffectCategory.COLOR, EffectType.CHARCOAL_DARK, Color(0xFF475569), Color(0xFF090A0F), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("ink_contrast", "Tinta Ekstrem", EffectCategory.COLOR, EffectType.INK_HARD_BW, Color(0xFFF8FAFC), Color(0xFF020617), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("cyanotype", "Biru Sianotip", EffectCategory.COLOR, EffectType.BLUE_CYANOTYPE, Color(0xFF38BDF8), Color(0xFF1E3A8A), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("copper_mono", "Tembaga Mono", EffectCategory.COLOR, EffectType.COPPER_MONO, Color(0xFFFB923C), Color(0xFF7C2D12), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("violet_noir", "Noir Ungu", EffectCategory.COLOR, EffectType.VIOLET_NOIR, Color(0xFFC084FC), Color(0xFF3B0764), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("emerald_mono", "Zamrud Mono", EffectCategory.COLOR, EffectType.EMERALD_MONO, Color(0xFF34D399), Color(0xFF064E3B), 0.50f, colorFamily = ColorFxFamily.MONO),
        StudioEffect("rose_mono", "Mawar Mono", EffectCategory.COLOR, EffectType.ROSE_MONO, Color(0xFFFDA4AF), Color(0xFF881337), 0.50f, colorFamily = ColorFxFamily.MONO),

        // ==================== COLOR GRADE: 4. VINTAGE (10) ====================
        StudioEffect("vintage_sepia", "Sepia Film", EffectCategory.COLOR, EffectType.VINTAGE_SEPIA, Color(0xFFD97706), Color(0xFF78350F), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("polaroid_70s", "Polaroid 70an", EffectCategory.COLOR, EffectType.POLAROID_70S, Color(0xFFFDE68A), Color(0xFF65A30D), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("agfa_analog", "Analog Agfa", EffectCategory.COLOR, EffectType.AGFA_ANALOG, Color(0xFFF59E0B), Color(0xFF9A3412), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("kodachrome", "Kodak 64", EffectCategory.COLOR, EffectType.KODACHROME_64, Color(0xFFEF4444), Color(0xFFB45309), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("old_paper", "Kertas Tua", EffectCategory.COLOR, EffectType.AGED_NEWSPAPER, Color(0xFFD6D3D1), Color(0xFF78716C), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("rust_memory", "Karat Memori", EffectCategory.COLOR, EffectType.RUST_MEMORY, Color(0xFFEA580C), Color(0xFF431407), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("faded_denim", "Denim Pudar", EffectCategory.COLOR, EffectType.FADED_BLUEJEANS, Color(0xFF93C5FD), Color(0xFF1E3A8A), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("retro_cream", "Krim Retro", EffectCategory.COLOR, EffectType.RETRO_CREAM, Color(0xFFFEF08A), Color(0xFFD97706), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("lomo_punch", "Lomo Kontras", EffectCategory.COLOR, EffectType.LOMO_PUNCH, Color(0xFFFACC15), Color(0xFF2563EB), 0.50f, colorFamily = ColorFxFamily.VINTAGE),
        StudioEffect("sun_faded", "Terik 80an", EffectCategory.COLOR, EffectType.SUN_FADED_80, Color(0xFFFED7AA), Color(0xFFF97316), 0.50f, colorFamily = ColorFxFamily.VINTAGE),

        // ==================== COLOR GRADE: 5. NATURE (10) ====================
        StudioEffect("arctic_ice", "Es Arktik", EffectCategory.COLOR, EffectType.ARCTIC_ICE, Color(0xFFBAE6FD), Color(0xFF2563EB), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("solar_burn", "Solar Api", EffectCategory.COLOR, EffectType.SOLAR_BURN, Color(0xFFFF5400), Color(0xFFFF0054), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("golden_hour", "Senja Emas", EffectCategory.COLOR, EffectType.GOLDEN_HOUR, Color(0xFFFACC15), Color(0xFFEA580C), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("blue_hour", "Senja Biru", EffectCategory.COLOR, EffectType.BLUE_HOUR, Color(0xFF60A5FA), Color(0xFF1E3A8A), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("autumn_maple", "Daun Maple", EffectCategory.COLOR, EffectType.AUTUMN_MAPLE, Color(0xFFF97316), Color(0xFFDC2626), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("spring_meadow", "Semi Segar", EffectCategory.COLOR, EffectType.SPRING_MEADOW, Color(0xFF84CC16), Color(0xFF10B981), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("tropical_aqua", "Turkuois Tropis", EffectCategory.COLOR, EffectType.TROPICAL_AQUA, Color(0xFF2DD4BF), Color(0xFFF43F5E), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("desert_sand", "Gurun Pasir", EffectCategory.COLOR, EffectType.DESERT_MIRAGE, Color(0xFFFBBF24), Color(0xFFB45309), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("deep_ocean", "Laut Dalam", EffectCategory.COLOR, EffectType.DEEP_OCEAN, Color(0xFF06B6D4), Color(0xFF0F172A), 0.50f, colorFamily = ColorFxFamily.NATURE),
        StudioEffect("volcano_lava", "Magma Vulkan", EffectCategory.COLOR, EffectType.VOLCANO_LAVA, Color(0xFFDC2626), Color(0xFFF59E0B), 0.50f, colorFamily = ColorFxFamily.NATURE),

        // ==================== COLOR GRADE: 6. PASTEL (10) ====================
        StudioEffect("cotton_candy", "Kapas Manis", EffectCategory.COLOR, EffectType.COTTON_CANDY, Color(0xFFF9A8D4), Color(0xFF93C5FD), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("peach_milk", "Persik Susu", EffectCategory.COLOR, EffectType.PEACH_MILK, Color(0xFFFDBA74), Color(0xFFFEE2E2), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("matcha_latte", "Matcha Lembut", EffectCategory.COLOR, EffectType.MATCHA_LATTE, Color(0xFFBEF264), Color(0xFFECFCCB), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("lavender_haze", "Kabut Lavender", EffectCategory.COLOR, EffectType.LAVENDER_HAZE, Color(0xFFD8B4FE), Color(0xFFE0E7FF), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("mint_breeze", "Angin Mint", EffectCategory.COLOR, EffectType.MINT_BREEZE, Color(0xFF6EE7B7), Color(0xFFCFFAFE), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("butter_glow", "Mentega Hangat", EffectCategory.COLOR, EffectType.BUTTER_GLOW, Color(0xFFFEF08A), Color(0xFFFEF9C3), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("sakura_dream", "Mimpi Sakura", EffectCategory.COLOR, EffectType.SAKURA_DREAM, Color(0xFFFBCFE8), Color(0xFFFCE7F3), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("nordic_min", "Nordik Bersih", EffectCategory.COLOR, EffectType.NORDIC_MINIMAL, Color(0xFFCBD5E1), Color(0xFF94A3B8), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("berry_sorbet", "Sorbet Beri", EffectCategory.COLOR, EffectType.BERRY_SORBET, Color(0xFFF472B6), Color(0xFFA855F7), 0.50f, colorFamily = ColorFxFamily.PASTEL),
        StudioEffect("cloud_soft", "Awan Lembut", EffectCategory.COLOR, EffectType.CLOUD_SOFT, Color(0xFFF1F5F9), Color(0xFFE2E8F0), 0.50f, colorFamily = ColorFxFamily.PASTEL),

        // ==================== COLOR GRADE: 7. ARTISTIC (10) ====================
        StudioEffect("night_vision", "Night Vision", EffectCategory.COLOR, EffectType.NIGHT_VISION, Color(0xFF39FF88), Color(0xFF065F46), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("invert_neg", "Negatif Film", EffectCategory.COLOR, EffectType.NEGATIVE_INVERT, Color(0xFFE2E8F0), Color(0xFF00E5FF), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("solarize_pop", "Solarisasi", EffectCategory.COLOR, EffectType.SOLARIZE_POP, Color(0xFFFACC15), Color(0xFFEC4899), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("duo_cyan_red", "Duoton Sian-Merah", EffectCategory.COLOR, EffectType.DUOTONE_CYAN_RED, Color(0xFF00E5FF), Color(0xFFFF3D6B), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("duo_gold_navy", "Duoton Emas-Biru", EffectCategory.COLOR, EffectType.DUOTONE_GOLD_NAVY, Color(0xFFFACC15), Color(0xFF1E3A8A), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("infrared_aero", "Inframerah", EffectCategory.COLOR, EffectType.INFRARED_AERO, Color(0xFFFF007F), Color(0xFFFB7185), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("thermal_heat", "Peta Panas", EffectCategory.COLOR, EffectType.THERMAL_HEATMAP, Color(0xFFFF5400), Color(0xFF3B82F6), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("pop_swap", "Tukar RGB Pop", EffectCategory.COLOR, EffectType.POP_ART_SWAP, Color(0xFF39FF88), Color(0xFFA855F7), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("swap_rb", "Tukar Merah-Biru", EffectCategory.COLOR, EffectType.SWAP_RB_CHROMA, Color(0xFF00E5FF), Color(0xFFEF4444), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),
        StudioEffect("xray_blue", "Sinar-X", EffectCategory.COLOR, EffectType.XRAY_BLUE, Color(0xFF67E8F9), Color(0xFF0F172A), 0.50f, colorFamily = ColorFxFamily.ARTISTIC),

        // ==================== COLOR GRADE: 8. CONTRAST & LIGHT (10) ====================
        StudioEffect("hdr_punch", "HDR Tajam", EffectCategory.COLOR, EffectType.HDR_PUNCH, Color(0xFF00E5FF), Color(0xFFFACC15), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("dark_moody", "Gelap Dramatis", EffectCategory.COLOR, EffectType.DARK_MOODY, Color(0xFF475569), Color(0xFF090A0F), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("sun_boost", "Terang Surya", EffectCategory.COLOR, EffectType.SUNLIGHT_BOOST, Color(0xFFFDE047), Color(0xFFFB923C), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("velvet_dark", "Bayangan Beludru", EffectCategory.COLOR, EffectType.VELVET_SHADOWS, Color(0xFF6366F1), Color(0xFF1E1B4B), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("crispy_crush", "Kontras Tajam", EffectCategory.COLOR, EffectType.CRISPY_CRUSH, Color(0xFFE2E8F0), Color(0xFF18181B), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("moonlight", "Cahaya Bulan", EffectCategory.COLOR, EffectType.MOONLIGHT_SILVER, Color(0xFF93C5FD), Color(0xFF1E293B), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("lux_muted", "Mewah Redup", EffectCategory.COLOR, EffectType.LOW_SAT_LUXURY, Color(0xFFD6D3D1), Color(0xFF78716C), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("hyper_vivid", "Warna Ekstra", EffectCategory.COLOR, EffectType.HYPER_SAT_VIVID, Color(0xFFFF3D6B), Color(0xFF39FF88), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("tungsten", "Lampu Hangat", EffectCategory.COLOR, EffectType.WARM_TUNGSTEN, Color(0xFFFBBF24), Color(0xFFD97706), 0.50f, colorFamily = ColorFxFamily.CONTRAST),
        StudioEffect("fluorescent", "Neon Kantor", EffectCategory.COLOR, EffectType.COOL_FLUORESCENT, Color(0xFF67E8F9), Color(0xFF6EE7B7), 0.50f, colorFamily = ColorFxFamily.CONTRAST),

        // ==================== COLOR GRADE: 9. TONE & TINT (10) ====================
        StudioEffect("amber_whiskey", "Ambar Hangat", EffectCategory.COLOR, EffectType.AMBER_WHISKEY, Color(0xFFF59E0B), Color(0xFF78350F), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("cobalt_deep", "Kobalt Pekat", EffectCategory.COLOR, EffectType.COBALT_DEEP, Color(0xFF3B82F6), Color(0xFF1E3A8A), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("forest_pine", "Hutan Pinus", EffectCategory.COLOR, EffectType.FOREST_PINE, Color(0xFF10B981), Color(0xFF064E3B), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("crimson_wine", "Anggur Merah", EffectCategory.COLOR, EffectType.CRIMSON_WINE, Color(0xFFE11D48), Color(0xFF4C0519), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("violet_dusk", "Senja Ungu", EffectCategory.COLOR, EffectType.VIOLET_DUSK, Color(0xFFA855F7), Color(0xFF3B0764), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("teal_cyber", "Toska Pekat", EffectCategory.COLOR, EffectType.TEAL_CYBER, Color(0xFF14B8A6), Color(0xFF134E4A), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("olive_mil", "Zaitun Taktis", EffectCategory.COLOR, EffectType.OLIVE_MILITARY, Color(0xFF84CC16), Color(0xFF3F6212), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("coral_blush", "Koral Cerah", EffectCategory.COLOR, EffectType.CORAL_BLUSH, Color(0xFFFB7185), Color(0xFFF97316), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("indigo_night", "Malam Indigo", EffectCategory.COLOR, EffectType.INDIGO_NIGHT, Color(0xFF6366F1), Color(0xFF1E1B4B), 0.50f, colorFamily = ColorFxFamily.TINT),
        StudioEffect("champagne", "Sampanye", EffectCategory.COLOR, EffectType.CHAMPAGNE_GOLD, Color(0xFFFDE68A), Color(0xFFD97706), 0.50f, colorFamily = ColorFxFamily.TINT),

        // ==================== COLOR GRADE: 10. EXPERIMENTAL SPECTRUM (10) ====================
        StudioEffect("hue_60", "Geser Hue +60°", EffectCategory.COLOR, EffectType.HUE_SHIFT_60, Color(0xFFFACC15), Color(0xFF39FF88), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("hue_120", "Geser Hue +120°", EffectCategory.COLOR, EffectType.HUE_SHIFT_120, Color(0xFF39FF88), Color(0xFF00E5FF), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("hue_180", "Balik Hue 180°", EffectCategory.COLOR, EffectType.HUE_SHIFT_180, Color(0xFF00E5FF), Color(0xFFFF3D6B), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("hue_240", "Geser Hue 240°", EffectCategory.COLOR, EffectType.HUE_SHIFT_240, Color(0xFFA855F7), Color(0xFFF43F5E), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("swap_gbr", "Kanal G-B-R", EffectCategory.COLOR, EffectType.MATRIX_SWAP_GBR, Color(0xFF22C55E), Color(0xFF3B82F6), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("swap_brg", "Kanal B-R-G", EffectCategory.COLOR, EffectType.MATRIX_SWAP_BRG, Color(0xFF3B82F6), Color(0xFFEF4444), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("neg_warm", "Negatif Hangat", EffectCategory.COLOR, EffectType.NEGATIVE_WARM, Color(0xFFF97316), Color(0xFF451A03), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("neg_cyber", "Negatif Sian", EffectCategory.COLOR, EffectType.NEGATIVE_CYBER, Color(0xFF00E5FF), Color(0xFF7E22CE), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("split_violet_gold", "Split Ungu-Emas", EffectCategory.COLOR, EffectType.CHROMATIC_SPLIT_TONE, Color(0xFFA855F7), Color(0xFFFACC15), 0.50f, colorFamily = ColorFxFamily.EXPERIM),
        StudioEffect("trippy_prism", "Prisma Psikedelik", EffectCategory.COLOR, EffectType.TRIPPY_PRISM, Color(0xFFFF007F), Color(0xFF39FF88), 0.50f, colorFamily = ColorFxFamily.EXPERIM)
    )

    fun byCategory(category: EffectCategory): List<StudioEffect> =
        allEffects.filter { it.category == category }

    fun byVideoFamily(family: VideoFxFamily): List<StudioEffect> =
        if (family == VideoFxFamily.ALL) {
            allEffects.filter { it.category == EffectCategory.VIDEO }
        } else {
            allEffects.filter { it.category == EffectCategory.VIDEO && it.videoFamily == family }
        }

    fun byCameraFamily(family: CameraFxFamily): List<StudioEffect> =
        if (family == CameraFxFamily.ALL) {
            allEffects.filter { it.category == EffectCategory.CAMERA }
        } else {
            allEffects.filter { it.category == EffectCategory.CAMERA && it.cameraFamily == family }
        }

    fun byColorFamily(family: ColorFxFamily): List<StudioEffect> =
        if (family == ColorFxFamily.ALL) {
            allEffects.filter { it.category == EffectCategory.COLOR }
        } else {
            allEffects.filter { it.category == EffectCategory.COLOR && it.colorFamily == family }
        }
}
