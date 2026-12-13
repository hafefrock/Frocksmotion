package com.example.studio

import androidx.compose.ui.graphics.Color

enum class AnimEffect {
    NONE,
    FADE_SMOOTH,
    POP_ELASTIC,
    SLAM_RECOIL,
    BOUNCE_FLOOR,
    SLIDE_LEFT,
    SLIDE_RIGHT,
    SLIDE_UP,
    SLIDE_DOWN,
    SLIDE_DIAGONAL,
    SLINGSHOT,
    BRAKE_SKEW,
    WHEEL_ROLL,
    PARACHUTE,
    ROCKET_UP,
    ZOOM_IN,
    ZOOM_OUT,
    HEARTBEAT,
    JELLY_SQUASH,
    RUBBER_BAND,
    HINGE_LEFT,
    HINGE_RIGHT,
    HINGE_TOP,
    UNFOLD_BOTTOM_3D,
    UNFOLD_TOP_3D,
    COIN_FLIP_Y,
    SOMERSAULT_X,
    PERSPECTIVE_TILT_3D,
    SPIRAL_VORTEX,
    ORBIT_CIRCLE,
    FIGURE_EIGHT,
    ZIGZAG_PATH,
    SWING_PENDULUM,
    FLOAT_LEVITATE,
    // Per-character choreographed animations
    CHAR_WAVE,
    CHAR_DROP,
    CHAR_RISE,
    CHAR_ODD_EVEN,
    CHAR_SPIN,
    CHAR_FLIP,
    CHAR_POP_STAGGER,
    CHAR_SCATTER,
    CHAR_ACCORDION,
    CHAR_SWING,
    CHAR_COLOR_SWEEP,
    TYPEWRITER_FWD,
    TYPEWRITER_REV,
    TYPEWRITER_RANDOM,
    // Mask, Wipe & Scanline animations
    CURTAIN_CENTER,
    CURTAIN_VERTICAL,
    WIPE_LEFT,
    WIPE_RIGHT,
    WIPE_DOWN,
    IRIS_CIRCLE,
    SPLIT_LOCK,
    LASER_SCAN,
    CRT_TV,
    // Multi-layer Glitch, Neon, Decode & Shape Draw animations
    RGB_SPLIT,
    CYBER_GLITCH,
    DECODE_SCRAMBLE,
    NEON_FLICKER,
    ECHO_TRAIL,
    SEISMIC_QUAKE,
    UNDERLINE_DRAW,
    FRAME_DRAW
}

data class StudioTextAnimation(
    val id: String,
    val displayName: String,
    val effect: AnimEffect,
    val accentStart: Color,
    val accentEnd: Color,
    val restingPoseProgress: Float = 0.42f
)

object StudioAnimationCatalog {

    private val palettes = listOf(
        Color(0xFF00E5FF) to Color(0xFF6C5CE7),
        Color(0xFFFF3D6B) to Color(0xFFFF9F1C),
        Color(0xFF00E676) to Color(0xFF00B0FF),
        Color(0xFFFFD600) to Color(0xFFFF5252),
        Color(0xFF8C9EFF) to Color(0xFF00E5FF),
        Color(0xFFFF80AB) to Color(0xFF7C4DFF),
        Color(0xFFFFD180) to Color(0xFFFF4081),
        Color(0xFF18FFFF) to Color(0xFF536DFE)
    )

    private fun entry(
        id: String,
        name: String,
        effect: AnimEffect,
        idx: Int,
        pose: Float = 0.35f
    ): StudioTextAnimation {
        val pair = palettes[idx % palettes.size]
        return StudioTextAnimation(
            id = id,
            displayName = name,
            effect = effect,
            accentStart = pair.first,
            accentEnd = pair.second,
            restingPoseProgress = pose
        )
    }

    val NONE = StudioTextAnimation(
        id = "none",
        displayName = "Tanpa",
        effect = AnimEffect.NONE,
        accentStart = Color(0xFF4F5670),
        accentEnd = Color(0xFF2B3045),
        restingPoseProgress = 1f
    )

    val allAnimations: List<StudioTextAnimation> = listOf(
        NONE,
        // Per-character choreographed (each letter moves independently!)
        entry("char_wave", "Gelombang", AnimEffect.CHAR_WAVE, 0, pose = 0.30f),
        entry("char_drop", "Huruf Jatuh", AnimEffect.CHAR_DROP, 1, pose = 0.45f),
        entry("char_rise", "Huruf Naik", AnimEffect.CHAR_RISE, 2, pose = 0.45f),
        entry("char_odd_even", "Seling Silang", AnimEffect.CHAR_ODD_EVEN, 3, pose = 0.32f),
        entry("char_spin", "Huruf Putar", AnimEffect.CHAR_SPIN, 4, pose = 0.36f),
        entry("char_flip", "Huruf Flip", AnimEffect.CHAR_FLIP, 5, pose = 0.38f),
        entry("char_pop", "Pop Huruf", AnimEffect.CHAR_POP_STAGGER, 6, pose = 0.48f),
        entry("char_scatter", "Pecah Huruf", AnimEffect.CHAR_SCATTER, 7, pose = 0.25f),
        entry("char_accordion", "Akordion", AnimEffect.CHAR_ACCORDION, 0, pose = 0.28f),
        entry("char_swing", "Ayun Huruf", AnimEffect.CHAR_SWING, 1, pose = 0.25f),
        entry("char_sweep", "Kilau Warna", AnimEffect.CHAR_COLOR_SWEEP, 2, pose = 0.45f),
        entry("type_fwd", "Mesin Ketik", AnimEffect.TYPEWRITER_FWD, 3, pose = 0.55f),
        entry("type_rev", "Ketik Mundur", AnimEffect.TYPEWRITER_REV, 4, pose = 0.55f),
        entry("type_rand", "Ketik Acak", AnimEffect.TYPEWRITER_RANDOM, 5, pose = 0.50f),
        // Glitch, RGB, Decode & Drawn FX
        entry("rgb_split", "RGB Split", AnimEffect.RGB_SPLIT, 6, pose = 0.24f),
        entry("cyber_glitch", "Cyber Glitch", AnimEffect.CYBER_GLITCH, 7, pose = 0.28f),
        entry("decode", "Decode Acak", AnimEffect.DECODE_SCRAMBLE, 0, pose = 0.40f),
        entry("neon_flicker", "Neon Kedip", AnimEffect.NEON_FLICKER, 1, pose = 0.65f),
        entry("echo_trail", "Bayangan", AnimEffect.ECHO_TRAIL, 2, pose = 0.30f),
        entry("quake", "Gempa", AnimEffect.SEISMIC_QUAKE, 3, pose = 0.32f),
        entry("underline_draw", "Garis Bawah", AnimEffect.UNDERLINE_DRAW, 4, pose = 0.55f),
        entry("frame_draw", "Bingkai", AnimEffect.FRAME_DRAW, 5, pose = 0.55f),
        // Mask, Wipe, Curtain & Scanline
        entry("curtain_center", "Tirai Tengah", AnimEffect.CURTAIN_CENTER, 6, pose = 0.42f),
        entry("curtain_vert", "Tirai Buka", AnimEffect.CURTAIN_VERTICAL, 7, pose = 0.42f),
        entry("wipe_left", "Sapu Kiri", AnimEffect.WIPE_LEFT, 0, pose = 0.45f),
        entry("wipe_right", "Sapu Kanan", AnimEffect.WIPE_RIGHT, 1, pose = 0.45f),
        entry("wipe_down", "Sapu Turun", AnimEffect.WIPE_DOWN, 2, pose = 0.45f),
        entry("iris_circle", "Iris Bulat", AnimEffect.IRIS_CIRCLE, 3, pose = 0.45f),
        entry("split_lock", "Belah Kunci", AnimEffect.SPLIT_LOCK, 4, pose = 0.26f),
        entry("laser_scan", "Laser Scan", AnimEffect.LASER_SCAN, 5, pose = 0.45f),
        entry("crt_tv", "TV Mati", AnimEffect.CRT_TV, 6, pose = 0.30f),
        // Hinge & 3D Perspective
        entry("hinge_left", "Engsel Kiri", AnimEffect.HINGE_LEFT, 7, pose = 0.28f),
        entry("hinge_right", "Engsel Kanan", AnimEffect.HINGE_RIGHT, 0, pose = 0.28f),
        entry("hinge_top", "Gantung Atas", AnimEffect.HINGE_TOP, 1, pose = 0.28f),
        entry("unfold_bottom", "Lipat Bawah", AnimEffect.UNFOLD_BOTTOM_3D, 2, pose = 0.30f),
        entry("unfold_top", "Lipat Atas", AnimEffect.UNFOLD_TOP_3D, 3, pose = 0.30f),
        entry("coin_flip", "Flip Koin", AnimEffect.COIN_FLIP_Y, 4, pose = 0.24f),
        entry("somersault", "Salto 3D", AnimEffect.SOMERSAULT_X, 5, pose = 0.24f),
        entry("tilt_3d", "Miring 3D", AnimEffect.PERSPECTIVE_TILT_3D, 6, pose = 0.28f),
        // Dynamic Paths & Physics
        entry("slingshot", "Katapel", AnimEffect.SLINGSHOT, 7, pose = 0.22f),
        entry("slam_recoil", "Stempel", AnimEffect.SLAM_RECOIL, 0, pose = 0.26f),
        entry("brake_skew", "Rem Cepat", AnimEffect.BRAKE_SKEW, 1, pose = 0.28f),
        entry("wheel_roll", "Guling Roda", AnimEffect.WHEEL_ROLL, 2, pose = 0.26f),
        entry("parachute", "Parasut", AnimEffect.PARACHUTE, 3, pose = 0.28f),
        entry("rocket_up", "Roket", AnimEffect.ROCKET_UP, 4, pose = 0.35f),
        entry("vortex", "Spiral Vortex", AnimEffect.SPIRAL_VORTEX, 5, pose = 0.25f),
        entry("orbit", "Orbit", AnimEffect.ORBIT_CIRCLE, 6, pose = 0.22f),
        entry("figure_8", "Angka 8", AnimEffect.FIGURE_EIGHT, 7, pose = 0.22f),
        entry("zigzag", "Zigzag", AnimEffect.ZIGZAG_PATH, 0, pose = 0.28f),
        // Core Clean Motions
        entry("fade_smooth", "Fade Halus", AnimEffect.FADE_SMOOTH, 1, pose = 0.45f),
        entry("pop_elastic", "Pop Elastis", AnimEffect.POP_ELASTIC, 2, pose = 0.36f),
        entry("bounce_floor", "Bounce", AnimEffect.BOUNCE_FLOOR, 3, pose = 0.28f),
        entry("slide_left", "Slide Kiri", AnimEffect.SLIDE_LEFT, 4, pose = 0.26f),
        entry("slide_right", "Slide Kanan", AnimEffect.SLIDE_RIGHT, 5, pose = 0.26f),
        entry("slide_up", "Slide Naik", AnimEffect.SLIDE_UP, 6, pose = 0.26f),
        entry("slide_down", "Slide Turun", AnimEffect.SLIDE_DOWN, 7, pose = 0.26f),
        entry("slide_diag", "Diagonal", AnimEffect.SLIDE_DIAGONAL, 0, pose = 0.26f),
        entry("zoom_in", "Zoom In", AnimEffect.ZOOM_IN, 1, pose = 0.34f),
        entry("zoom_out", "Zoom Out", AnimEffect.ZOOM_OUT, 2, pose = 0.30f),
        entry("heartbeat", "Detak", AnimEffect.HEARTBEAT, 3, pose = 0.20f),
        entry("jelly", "Jeli", AnimEffect.JELLY_SQUASH, 4, pose = 0.22f),
        entry("rubber", "Karet Tarik", AnimEffect.RUBBER_BAND, 5, pose = 0.24f),
        entry("swing", "Ayun", AnimEffect.SWING_PENDULUM, 6, pose = 0.20f),
        entry("float", "Melayang", AnimEffect.FLOAT_LEVITATE, 7, pose = 0.25f)
    )

    val defaultAnimation: StudioTextAnimation = NONE
}
