package com.example.studio

import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R

data class StudioFontStyle(
    val id: String,
    val displayName: String,
    val fontFamily: FontFamily,
    val accentStart: Color,
    val accentEnd: Color,
    val letterSpacingSp: Float = 0.6f,
    val sizeScale: Float = 1f,
    @FontRes val fontResId: Int = R.font.syne
) {
    val sampleGlyph: String get() = "Text"
}

object StudioFontCatalog {

    private val accentPairs = listOf(
        Color(0xFF00E5FF) to Color(0xFF6C5CE7),
        Color(0xFFFF3D6B) to Color(0xFFFF9F1C),
        Color(0xFFFFD600) to Color(0xFFFF5252),
        Color(0xFF00E676) to Color(0xFF00B0FF),
        Color(0xFF8C9EFF) to Color(0xFF00E5FF),
        Color(0xFFFF80AB) to Color(0xFF7C4DFF),
        Color(0xFFFFD180) to Color(0xFFFF4081),
        Color(0xFF18FFFF) to Color(0xFF536DFE)
    )

    private fun entry(
        id: String,
        name: String,
        @FontRes resId: Int,
        index: Int,
        letterSpacing: Float = 0.6f,
        scale: Float = 1f
    ): StudioFontStyle {
        val pair = accentPairs[index % accentPairs.size]
        return StudioFontStyle(
            id = id,
            displayName = name,
            fontFamily = FontFamily(Font(resId, FontWeight.Normal)),
            accentStart = pair.first,
            accentEnd = pair.second,
            letterSpacingSp = letterSpacing,
            sizeScale = scale,
            fontResId = resId
        )
    }

    val allFonts: List<StudioFontStyle> = listOf(
        entry("syne", "Syne", R.font.syne, 0, letterSpacing = 1.4f),
        entry("bebas_neue", "Bebas Neue", R.font.bebas_neue, 1, letterSpacing = 1.8f, scale = 1.25f),
        entry("anton", "Anton", R.font.anton, 2, letterSpacing = 1.0f, scale = 1.15f),
        entry("orbitron", "Orbitron", R.font.orbitron, 3, letterSpacing = 1.5f, scale = 0.90f),
        entry("bungee", "Bungee", R.font.bungee, 4, letterSpacing = 1.0f, scale = 0.88f),
        entry("black_ops_one", "Black Ops One", R.font.black_ops_one, 5, letterSpacing = 1.0f),
        entry("oswald", "Oswald", R.font.oswald, 6, letterSpacing = 1.1f, scale = 1.12f),
        entry("montserrat", "Montserrat", R.font.montserrat, 7, letterSpacing = 0.7f),
        entry("cinzel", "Cinzel", R.font.cinzel, 0, letterSpacing = 1.8f),
        entry("abril_fatface", "Abril Fatface", R.font.abril_fatface, 1, letterSpacing = 0.5f),
        entry("playfair_display", "Playfair Display", R.font.playfair_display, 2, letterSpacing = 0.5f),
        entry("pacifico", "Pacifico", R.font.pacifico, 3, letterSpacing = 0.2f),
        entry("lobster", "Lobster", R.font.lobster, 4, letterSpacing = 0.3f),
        entry("permanent_marker", "Permanent Marker", R.font.permanent_marker, 5, letterSpacing = 0.5f),
        entry("bangers", "Bangers", R.font.bangers, 6, letterSpacing = 1.2f, scale = 1.15f),
        entry("caveat", "Caveat", R.font.caveat, 7, letterSpacing = 0.3f, scale = 1.2f),
        entry("press_start_2p", "Press Start 2P", R.font.press_start_2p, 0, letterSpacing = 0.5f, scale = 0.62f),
        entry("silkscreen", "Silkscreen", R.font.silkscreen, 1, letterSpacing = 0.5f, scale = 0.82f),
        entry("jetbrains_mono", "JetBrains Mono", R.font.jetbrains_mono, 2, letterSpacing = 0.8f, scale = 0.88f),
        entry("space_grotesk", "Space Grotesk", R.font.space_grotesk, 3, letterSpacing = 0.9f),
        entry("righteous", "Righteous", R.font.righteous, 4, letterSpacing = 0.8f),
        entry("satisfy", "Satisfy", R.font.satisfy, 5, letterSpacing = 0.2f),
        entry("dancing_script", "Dancing Script", R.font.dancing_script, 6, letterSpacing = 0.2f, scale = 1.1f),
        entry("kanit", "Kanit", R.font.kanit, 7, letterSpacing = 0.7f),
        entry("plus_jakarta_sans", "Plus Jakarta Sans", R.font.plus_jakarta_sans, 0, letterSpacing = 0.6f),
        entry("poppins", "Poppins", R.font.poppins, 1),
        entry("roboto", "Roboto", R.font.roboto, 2),
        entry("raleway", "Raleway", R.font.raleway, 3, letterSpacing = 1.0f),
        entry("lato", "Lato", R.font.lato, 4),
        entry("nunito", "Nunito", R.font.nunito, 5),
        entry("quicksand", "Quicksand", R.font.quicksand, 6, letterSpacing = 0.8f),
        entry("rubik", "Rubik", R.font.rubik, 7),
        entry("work_sans", "Work Sans", R.font.work_sans, 0),
        entry("dm_sans", "DM Sans", R.font.dm_sans, 1),
        entry("manrope", "Manrope", R.font.manrope, 2),
        entry("inter", "Inter", R.font.inter, 3),
        entry("outfit", "Outfit", R.font.outfit, 4, letterSpacing = 0.8f),
        entry("sora", "Sora", R.font.sora, 5, letterSpacing = 0.8f),
        entry("lexend", "Lexend", R.font.lexend, 6),
        entry("barlow_condensed", "Barlow Condensed", R.font.barlow_condensed, 7, letterSpacing = 1.0f, scale = 1.15f),
        entry("fjalla_one", "Fjalla One", R.font.fjalla_one, 0, letterSpacing = 1.0f, scale = 1.1f),
        entry("teko", "Teko", R.font.teko, 1, letterSpacing = 1.2f, scale = 1.25f),
        entry("russo_one", "Russo One", R.font.russo_one, 2, letterSpacing = 0.9f),
        entry("chakra_petch", "Chakra Petch", R.font.chakra_petch, 3, letterSpacing = 1.1f),
        entry("audiowide", "Audiowide", R.font.audiowide, 4, letterSpacing = 1.1f, scale = 0.92f),
        entry("exo_2", "Exo 2", R.font.exo_2, 5, letterSpacing = 0.9f),
        entry("rajdhani", "Rajdhani", R.font.rajdhani, 6, letterSpacing = 1.1f, scale = 1.1f),
        entry("michroma", "Michroma", R.font.michroma, 7, letterSpacing = 1.2f, scale = 0.78f),
        entry("syncopate", "Syncopate", R.font.syncopate, 0, letterSpacing = 1.4f, scale = 0.78f),
        entry("bruno_ace", "Bruno Ace", R.font.bruno_ace, 1, letterSpacing = 1.0f, scale = 0.88f),
        entry("goldman", "Goldman", R.font.goldman, 2, letterSpacing = 0.9f, scale = 0.95f),
        entry("quantico", "Quantico", R.font.quantico, 3, letterSpacing = 1.0f, scale = 0.95f),
        entry("aldrich", "Aldrich", R.font.aldrich, 4, letterSpacing = 1.0f, scale = 0.95f),
        entry("iceland", "Iceland", R.font.iceland, 5, letterSpacing = 1.2f, scale = 1.2f),
        entry("electrolize", "Electrolize", R.font.electrolize, 6, letterSpacing = 1.0f),
        entry("merriweather", "Merriweather", R.font.merriweather, 7, scale = 0.92f),
        entry("lora", "Lora", R.font.lora, 0),
        entry("cormorant_garamond", "Cormorant", R.font.cormorant_garamond, 1, scale = 1.15f),
        entry("libre_baskerville", "Baskerville", R.font.libre_baskerville, 2, scale = 0.92f),
        entry("crimson_pro", "Crimson Pro", R.font.crimson_pro, 3, scale = 1.08f),
        entry("bodoni_moda", "Bodoni Moda", R.font.bodoni_moda, 4),
        entry("dm_serif_display", "DM Serif", R.font.dm_serif_display, 5),
        entry("yeseva_one", "Yeseva One", R.font.yeseva_one, 6),
        entry("rozha_one", "Rozha One", R.font.rozha_one, 7, scale = 1.12f),
        entry("poiret_one", "Poiret One", R.font.poiret_one, 0, letterSpacing = 1.4f, scale = 1.08f),
        entry("great_vibes", "Great Vibes", R.font.great_vibes, 1, letterSpacing = 0.2f, scale = 1.18f),
        entry("sacramento", "Sacramento", R.font.sacramento, 2, letterSpacing = 0.2f, scale = 1.2f),
        entry("allura", "Allura", R.font.allura, 3, letterSpacing = 0.2f, scale = 1.18f),
        entry("alex_brush", "Alex Brush", R.font.alex_brush, 4, letterSpacing = 0.2f, scale = 1.18f),
        entry("cookie", "Cookie", R.font.cookie, 5, letterSpacing = 0.2f, scale = 1.22f),
        entry("courgette", "Courgette", R.font.courgette, 6, letterSpacing = 0.3f),
        entry("kaushan_script", "Kaushan Script", R.font.kaushan_script, 7, letterSpacing = 0.3f),
        entry("yellowtail", "Yellowtail", R.font.yellowtail, 0, letterSpacing = 0.2f, scale = 1.12f),
        entry("marck_script", "Marck Script", R.font.marck_script, 1, letterSpacing = 0.2f, scale = 1.12f),
        entry("mr_dafoe", "Mr Dafoe", R.font.mr_dafoe, 2, letterSpacing = 0.2f, scale = 1.18f),
        entry("indie_flower", "Indie Flower", R.font.indie_flower, 3, letterSpacing = 0.4f, scale = 1.08f),
        entry("shadows_into_light", "Shadows Light", R.font.shadows_into_light, 4, letterSpacing = 0.6f, scale = 1.08f),
        entry("amatic_sc", "Amatic SC", R.font.amatic_sc, 5, letterSpacing = 1.4f, scale = 1.3f),
        entry("patrick_hand", "Patrick Hand", R.font.patrick_hand, 6, letterSpacing = 0.5f, scale = 1.1f),
        entry("architects_daughter", "Architects", R.font.architects_daughter, 7, letterSpacing = 0.5f),
        entry("gloria_hallelujah", "Gloria", R.font.gloria_hallelujah, 0, letterSpacing = 0.4f, scale = 0.95f),
        entry("kalam", "Kalam", R.font.kalam, 1, letterSpacing = 0.4f),
        entry("handlee", "Handlee", R.font.handlee, 2, letterSpacing = 0.4f, scale = 1.08f),
        entry("rock_salt", "Rock Salt", R.font.rock_salt, 3, letterSpacing = 0.4f, scale = 0.80f),
        entry("creepster", "Creepster", R.font.creepster, 4, letterSpacing = 1.0f, scale = 1.12f),
        entry("nosifer", "Nosifer", R.font.nosifer, 5, letterSpacing = 0.8f, scale = 0.80f),
        entry("metal_mania", "Metal Mania", R.font.metal_mania, 6, letterSpacing = 1.0f, scale = 1.08f),
        entry("unifrakturmaguntia", "Unifraktur", R.font.unifrakturmaguntia, 7, letterSpacing = 0.4f, scale = 1.05f),
        entry("medievalsharp", "MedievalSharp", R.font.medievalsharp, 0, letterSpacing = 0.6f),
        entry("pirata_one", "Pirata One", R.font.pirata_one, 1, letterSpacing = 0.8f, scale = 1.15f),
        entry("cinzel_decorative", "Cinzel Deco", R.font.cinzel_decorative, 2, letterSpacing = 1.5f),
        entry("monoton", "Monoton", R.font.monoton, 3, letterSpacing = 1.2f, scale = 0.90f),
        entry("bungee_shade", "Bungee Shade", R.font.bungee_shade, 4, letterSpacing = 1.0f, scale = 0.86f),
        entry("rubik_mono_one", "Rubik Mono", R.font.rubik_mono_one, 5, letterSpacing = 0.6f, scale = 0.72f),
        entry("titan_one", "Titan One", R.font.titan_one, 6, letterSpacing = 0.6f, scale = 1.05f),
        entry("fredoka", "Fredoka", R.font.fredoka, 7, letterSpacing = 0.6f, scale = 1.05f),
        entry("baloo_2", "Baloo 2", R.font.baloo_2, 0, letterSpacing = 0.5f, scale = 1.08f),
        entry("luckiest_guy", "Luckiest Guy", R.font.luckiest_guy, 1, letterSpacing = 0.8f, scale = 1.05f),
        entry("carter_one", "Carter One", R.font.carter_one, 2, letterSpacing = 0.6f),
        entry("shrikhand", "Shrikhand", R.font.shrikhand, 3, letterSpacing = 0.5f),
        entry("ultra", "Ultra", R.font.ultra, 4, letterSpacing = 0.4f, scale = 0.92f),
        entry("alfa_slab_one", "Alfa Slab One", R.font.alfa_slab_one, 5, letterSpacing = 0.5f, scale = 0.95f),
        entry("archivo_black", "Archivo Black", R.font.archivo_black, 6, letterSpacing = 0.5f, scale = 0.95f),
        entry("staatliches", "Staatliches", R.font.staatliches, 7, letterSpacing = 1.4f, scale = 1.18f),
        entry("passion_one", "Passion One", R.font.passion_one, 0, letterSpacing = 0.8f, scale = 1.18f)
    )

    val defaultFont: StudioFontStyle = allFonts.first()
}
