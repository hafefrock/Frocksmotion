package com.example.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private fun easeOutCubic(t: Float): Float {
    val inv = 1f - t.coerceIn(0f, 1f)
    return 1f - inv * inv * inv
}

private fun easeInCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * x
}

private fun easeOutBack(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (x - 1f).pow(3) + c1 * (x - 1f).pow(2)
}

private fun easeOutBounce(t: Float): Float {
    var x = t.coerceIn(0f, 1f)
    val n1 = 7.5625f
    val d1 = 2.75f
    return when {
        x < 1f / d1 -> n1 * x * x
        x < 2f / d1 -> {
            x -= 1.5f / d1
            n1 * x * x + 0.75f
        }
        x < 2.5f / d1 -> {
            x -= 2.25f / d1
            n1 * x * x + 0.9375f
        }
        else -> {
            x -= 2.625f / d1
            n1 * x * x + 0.984375f
        }
    }
}

private fun isPerCharacterEffect(effect: AnimEffect): Boolean = when (effect) {
    AnimEffect.CHAR_WAVE,
    AnimEffect.CHAR_DROP,
    AnimEffect.CHAR_RISE,
    AnimEffect.CHAR_ODD_EVEN,
    AnimEffect.CHAR_SPIN,
    AnimEffect.CHAR_FLIP,
    AnimEffect.CHAR_POP_STAGGER,
    AnimEffect.CHAR_SCATTER,
    AnimEffect.CHAR_ACCORDION,
    AnimEffect.CHAR_SWING,
    AnimEffect.CHAR_COLOR_SWEEP,
    AnimEffect.TYPEWRITER_FWD,
    AnimEffect.TYPEWRITER_REV,
    AnimEffect.TYPEWRITER_RANDOM,
    AnimEffect.DECODE_SCRAMBLE -> true
    else -> false
}

private fun applyTextCase(raw: String, caseOption: TextCaseOption): String = when (caseOption) {
    TextCaseOption.NORMAL -> raw
    TextCaseOption.UPPERCASE -> raw.uppercase(Locale.getDefault())
    TextCaseOption.LOWERCASE -> raw.lowercase(Locale.getDefault())
    TextCaseOption.TITLE -> raw.lowercase(Locale.getDefault()).split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
        }
    }
}

private fun TextAlignOption.toComposeAlign(): TextAlign = when (this) {
    TextAlignOption.LEFT -> TextAlign.Start
    TextAlignOption.CENTER -> TextAlign.Center
    TextAlignOption.RIGHT -> TextAlign.End
}

@Composable
private fun StyledOrCurvedText(
    text: String,
    baseStyle: TextStyle,
    styleConfig: TextStyleConfig,
    overrideColor: Color? = null,
    maxLines: Int = 2,
    modifier: Modifier = Modifier
) {
    if (abs(styleConfig.curveDegrees) < 2f || text.length <= 1) {
        StyledTextAtom(
            text = text,
            baseStyle = baseStyle,
            styleConfig = styleConfig,
            overrideColor = overrideColor,
            maxLines = maxLines,
            textAlign = styleConfig.textAlign.toComposeAlign(),
            modifier = modifier
        )
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val singleLine = text.replace("\n", " ")
    val charWidths = remember(singleLine, baseStyle) {
        singleLine.map { ch ->
            textMeasurer.measure(ch.toString(), style = baseStyle).size
        }
    }
    val charGapPx = with(density) { (styleConfig.extraLetterSpacingSp * 0.5f).dp.toPx() }.coerceAtLeast(0f)
    val maxCharH = (charWidths.maxOfOrNull { it.height } ?: 24).toFloat().coerceAtLeast(16f)
    val totalArcLen = charWidths.sumOf { it.width }.toFloat() + charGapPx * (singleLine.length - 1).coerceAtLeast(0)
    val sweepRad = Math.toRadians(abs(styleConfig.curveDegrees).toDouble()).toFloat().coerceAtLeast(0.05f)
    val radius = (totalArcLen / sweepRad).coerceAtLeast(maxCharH * 1.45f)
    val sign = if (styleConfig.curveDegrees >= 0f) 1f else -1f
    val maxSag = radius * (1f - cos(min(sweepRad * 0.5f, PI.toFloat() * 0.95f)))
    val centerShiftY = -sign * maxSag * 0.5f

    val halfHorizontal = radius * sin(min(sweepRad * 0.5f, PI.toFloat() * 0.49f))
    val boxWidthPx = (halfHorizontal * 2f + maxCharH * 1.25f).coerceAtLeast(totalArcLen * 0.55f)
    val boxHeightPx = (maxSag + maxCharH * 1.5f).coerceAtLeast(maxCharH * 1.4f)

    val boxWidthDp = with(density) { boxWidthPx.toDp() }
    val boxHeightDp = with(density) { boxHeightPx.toDp() }

    Box(
        modifier = modifier.size(width = boxWidthDp, height = boxHeightDp),
        contentAlignment = Alignment.Center
    ) {
        var cursor = -totalArcLen * 0.5f
        singleLine.forEachIndexed { idx, ch ->
            val cw = charWidths[idx].width.toFloat()
            val arcCenter = cursor + cw * 0.5f
            cursor += cw + charGapPx
            val theta = arcCenter / radius
            val tx = radius * sin(theta)
            val ty = sign * radius * (1f - cos(theta)) + centerShiftY
            val rotDeg = sign * Math.toDegrees(theta.toDouble()).toFloat()

            StyledTextAtom(
                text = ch.toString(),
                baseStyle = baseStyle,
                styleConfig = styleConfig,
                overrideColor = overrideColor,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    translationX = tx
                    translationY = ty
                    rotationZ = rotDeg
                }
            )
        }
    }
}

@Composable
private fun StyledTextAtom(
    text: String,
    baseStyle: TextStyle,
    styleConfig: TextStyleConfig,
    overrideColor: Color? = null,
    maxLines: Int = 2,
    textAlign: TextAlign = TextAlign.Center,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    modifier: Modifier = Modifier
) {
    val shadow = if (styleConfig.glowRadiusDp > 0.4f) {
        Shadow(
            color = Color(styleConfig.glowColorArgb).copy(alpha = 0.85f),
            offset = Offset.Zero,
            blurRadius = styleConfig.glowRadiusDp * 2.4f
        )
    } else null

    val brush = if (overrideColor == null) TextStylePalette.brushFor(styleConfig.fillBrushId) else null
    val fillStyle = if (brush != null) {
        baseStyle.copy(brush = brush, shadow = shadow)
    } else {
        baseStyle.copy(shadow = shadow)
    }
    val resolvedFillColor = when {
        brush != null -> Color.Unspecified
        overrideColor != null -> overrideColor
        else -> Color(styleConfig.fillColorArgb)
    }

    if (styleConfig.strokeWidthDp > 0.2f) {
        val strokePx = with(LocalDensity.current) { (styleConfig.strokeWidthDp * 2f).dp.toPx() }
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = baseStyle.copy(
                    drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round),
                    shadow = shadow
                ),
                color = Color(styleConfig.strokeColorArgb),
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = overflow
            )
            Text(
                text = text,
                style = fillStyle,
                color = resolvedFillColor,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = overflow
            )
        }
    } else {
        Text(
            text = text,
            style = fillStyle,
            color = resolvedFillColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    }
}

@Composable
fun AnimatedPreviewText(
    text: String,
    animation: StudioTextAnimation,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    styleConfig: TextStyleConfig = TextStyleConfig(),
    useExplicitColor: Boolean = false,
    fontWeight: FontWeight = FontWeight.Bold,
    maxLines: Int = 2,
    travelPx: Float = 48f
) {
    val effectiveStyle = if (useExplicitColor) {
        styleConfig.copy(fillBrushId = "solid")
    } else {
        styleConfig
    }
    val explicitOverride = if (useExplicitColor) color else null
    val formattedText = applyTextCase(text, effectiveStyle.textCase)
    val effectiveLetterSpacing = (letterSpacing.value + effectiveStyle.extraLetterSpacingSp).sp

    val containerModifier = modifier
        .graphicsLayer { alpha = effectiveStyle.opacity.coerceIn(0.05f, 1f) }
        .then(
            if (effectiveStyle.bgAlpha > 0.02f) {
                Modifier
                    .background(
                        color = Color(effectiveStyle.bgColorArgb).copy(alpha = effectiveStyle.bgAlpha),
                        shape = RoundedCornerShape(effectiveStyle.bgCornerDp.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            } else {
                Modifier
            }
        )

    Box(modifier = containerModifier, contentAlignment = Alignment.Center) {
        if (isPerCharacterEffect(animation.effect)) {
            PerCharacterAnimatedText(
                text = formattedText,
                effect = animation.effect,
                progressProvider = progressProvider,
                fontFamily = fontFamily,
                fontSize = fontSize,
                letterSpacing = effectiveLetterSpacing,
                styleConfig = effectiveStyle,
                overrideColor = explicitOverride,
                fontWeight = fontWeight,
                travelPx = travelPx
            )
            return@Box
        }

        when (animation.effect) {
            AnimEffect.RGB_SPLIT,
            AnimEffect.CYBER_GLITCH -> {
                RgbGlitchAnimatedText(
                    text = formattedText,
                    isCyber = animation.effect == AnimEffect.CYBER_GLITCH,
                    progressProvider = progressProvider,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    letterSpacing = effectiveLetterSpacing,
                    styleConfig = effectiveStyle,
                    overrideColor = explicitOverride,
                    fontWeight = fontWeight,
                    maxLines = maxLines,
                    travelPx = travelPx
                )
            }

            AnimEffect.ECHO_TRAIL -> {
                EchoTrailAnimatedText(
                    text = formattedText,
                    progressProvider = progressProvider,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    letterSpacing = effectiveLetterSpacing,
                    styleConfig = effectiveStyle,
                    overrideColor = explicitOverride,
                    fontWeight = fontWeight,
                    maxLines = maxLines,
                    travelPx = travelPx
                )
            }

            AnimEffect.SPLIT_LOCK -> {
                SplitLockAnimatedText(
                    text = formattedText,
                    progressProvider = progressProvider,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    letterSpacing = effectiveLetterSpacing,
                    styleConfig = effectiveStyle,
                    overrideColor = explicitOverride,
                    fontWeight = fontWeight,
                    maxLines = maxLines,
                    travelPx = travelPx
                )
            }

            AnimEffect.CURTAIN_CENTER,
            AnimEffect.CURTAIN_VERTICAL,
            AnimEffect.WIPE_LEFT,
            AnimEffect.WIPE_RIGHT,
            AnimEffect.WIPE_DOWN,
            AnimEffect.IRIS_CIRCLE,
            AnimEffect.LASER_SCAN -> {
                MaskedWipeAnimatedText(
                    text = formattedText,
                    effect = animation.effect,
                    progressProvider = progressProvider,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    letterSpacing = effectiveLetterSpacing,
                    styleConfig = effectiveStyle,
                    overrideColor = explicitOverride,
                    fontWeight = fontWeight,
                    maxLines = maxLines
                )
            }

            else -> {
                WholeBlockAnimatedText(
                    text = formattedText,
                    effect = animation.effect,
                    progressProvider = progressProvider,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    letterSpacing = effectiveLetterSpacing,
                    styleConfig = effectiveStyle,
                    overrideColor = explicitOverride,
                    fontWeight = fontWeight,
                    maxLines = maxLines,
                    travelPx = travelPx
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PerCharacterAnimatedText(
    text: String,
    effect: AnimEffect,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    styleConfig: TextStyleConfig,
    overrideColor: Color?,
    fontWeight: FontWeight,
    travelPx: Float,
    modifier: Modifier = Modifier
) {
    val baseStyle: TextStyle = LocalTextStyle.current.copy(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing
    )
    val count = text.length.coerceAtLeast(1)
    val pSnap = progressProvider().coerceIn(0f, 1f)
    val scrambleGlyphs = "X#7@K9%M&Z4*"

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.Center
    ) {
        text.forEachIndexed { idx, ch ->
            val staggerStart = (idx.toFloat() / count) * 0.48f
            val localP = ((pSnap - staggerStart) / 0.42f).coerceIn(0f, 1f)

            val displayChar = when (effect) {
                AnimEffect.DECODE_SCRAMBLE -> {
                    if (localP >= 0.85f || ch == ' ') {
                        ch.toString()
                    } else {
                        val glyphIdx = ((pSnap * 24f).toInt() + idx * 5) % scrambleGlyphs.length
                        scrambleGlyphs[glyphIdx].toString()
                    }
                }
                else -> ch.toString()
            }

            val charOverrideColor = if (effect == AnimEffect.CHAR_COLOR_SWEEP) {
                val waveCenter = pSnap * (count + 2) - 1f
                val dist = abs(idx - waveCenter)
                when {
                    dist < 1.2f -> ElectricCyan
                    dist < 2.2f -> MotionCoral
                    else -> overrideColor
                }
            } else if (effect == AnimEffect.DECODE_SCRAMBLE && localP < 0.85f && ch != ' ') {
                ElectricCyan
            } else {
                overrideColor
            }

            StyledTextAtom(
                text = displayChar,
                baseStyle = baseStyle,
                styleConfig = styleConfig,
                overrideColor = charOverrideColor,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    val p = progressProvider().coerceIn(0f, 1f)
                    val sStart = (idx.toFloat() / count) * 0.48f
                    val cp = ((p - sStart) / 0.42f).coerceIn(0f, 1f)

                    when (effect) {
                        AnimEffect.CHAR_WAVE -> {
                            translationY = sin(p * 2f * PI.toFloat() * 2f - idx * 0.7f) * (travelPx * 0.25f)
                        }
                        AnimEffect.CHAR_DROP -> {
                            val b = easeOutBounce(cp)
                            translationY = -travelPx * 0.9f * (1f - b)
                            alpha = (cp * 3f).coerceIn(0f, 1f)
                        }
                        AnimEffect.CHAR_RISE -> {
                            val e = easeOutCubic(cp)
                            translationY = travelPx * 0.75f * (1f - e)
                            alpha = (cp * 2.5f).coerceIn(0f, 1f)
                        }
                        AnimEffect.CHAR_ODD_EVEN -> {
                            val e = easeOutBack(cp)
                            val sign = if (idx % 2 == 0) -1f else 1f
                            translationY = sign * travelPx * 0.65f * (1f - e)
                            alpha = (cp * 2.5f).coerceIn(0f, 1f)
                        }
                        AnimEffect.CHAR_SPIN -> {
                            val e = easeOutCubic(cp)
                            rotationZ = -360f * (1f - e)
                            scaleX = 0.2f + 0.8f * e
                            scaleY = scaleX
                            alpha = cp
                        }
                        AnimEffect.CHAR_FLIP -> {
                            val e = easeOutCubic(cp)
                            rotationY = 90f * (1f - e)
                            alpha = (cp * 2.5f).coerceIn(0f, 1f)
                            cameraDistance = 10f * density
                        }
                        AnimEffect.CHAR_POP_STAGGER -> {
                            val s = easeOutBack(cp).coerceAtLeast(0f)
                            scaleX = s
                            scaleY = s
                            alpha = (cp * 3f).coerceIn(0f, 1f)
                        }
                        AnimEffect.CHAR_SCATTER -> {
                            val e = easeOutCubic(cp)
                            val angle = idx * 1.9f + 0.6f
                            val dist = travelPx * 1.15f * (1f - e)
                            translationX = cos(angle) * dist
                            translationY = sin(angle) * dist
                            rotationZ = (idx % 2 * 2 - 1) * 140f * (1f - e)
                            alpha = (cp * 2.5f).coerceIn(0f, 1f)
                        }
                        AnimEffect.CHAR_ACCORDION -> {
                            val e = easeOutBack(cp)
                            val mid = (count - 1) / 2f
                            translationX = (mid - idx) * 12f * (1f - e)
                            scaleX = 0.35f + 0.65f * e
                            alpha = (cp * 2.5f).coerceIn(0f, 1f)
                        }
                        AnimEffect.CHAR_SWING -> {
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            val decay = 1f - p * 0.4f
                            rotationZ = sin(p * 2f * PI.toFloat() * 2f - idx * 0.5f) * 22f * decay
                        }
                        AnimEffect.CHAR_COLOR_SWEEP -> {
                            val waveCenter = p * (count + 2) - 1f
                            val boost = (1f - (abs(idx - waveCenter) / 2f).coerceIn(0f, 1f)) * 0.25f
                            scaleX = 1f + boost
                            scaleY = 1f + boost
                            translationY = -boost * travelPx * 0.5f
                        }
                        AnimEffect.TYPEWRITER_FWD -> {
                            val threshold = (idx + 0.5f) / count * 0.72f
                            alpha = if (p >= threshold) 1f else 0f
                        }
                        AnimEffect.TYPEWRITER_REV -> {
                            val revIdx = count - 1 - idx
                            val threshold = (revIdx + 0.5f) / count * 0.72f
                            alpha = if (p >= threshold) 1f else 0f
                        }
                        AnimEffect.TYPEWRITER_RANDOM -> {
                            val pseudoHash = ((idx * 37 + 13) % count).toFloat() / count
                            val threshold = pseudoHash * 0.70f + 0.05f
                            val visible = p >= threshold
                            alpha = if (visible) 1f else 0f
                            scaleX = if (visible) 1f else 0.5f
                            scaleY = scaleX
                        }
                        AnimEffect.DECODE_SCRAMBLE -> {
                            alpha = if (p > 0.02f) 1f else 0.2f
                        }
                        else -> Unit
                    }
                }
            )
        }
    }
}

@Composable
private fun RgbGlitchAnimatedText(
    text: String,
    isCyber: Boolean,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    styleConfig: TextStyleConfig,
    overrideColor: Color?,
    fontWeight: FontWeight,
    maxLines: Int,
    travelPx: Float,
    modifier: Modifier = Modifier
) {
    val baseStyle = LocalTextStyle.current.copy(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = baseStyle,
            color = ElectricCyan.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer {
                val p = progressProvider().coerceIn(0f, 1f)
                val jitter = if (isCyber) sin(p * 48f) * cos(p * 19f) else sin(p * 22f)
                val burst = if (p < 0.75f || abs(jitter) > 0.45f) 1f else 0.15f
                translationX = -(travelPx * 0.22f) * abs(jitter) * burst
                translationY = if (isCyber) cos(p * 37f) * 3f else 0f
                alpha = if (burst > 0.2f) 0.85f else 0f
            }
        )
        Text(
            text = text,
            style = baseStyle,
            color = MotionCoral.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer {
                val p = progressProvider().coerceIn(0f, 1f)
                val jitter = if (isCyber) cos(p * 44f) * sin(p * 23f) else sin(p * 22f)
                val burst = if (p < 0.75f || abs(jitter) > 0.45f) 1f else 0.15f
                translationX = (travelPx * 0.22f) * abs(jitter) * burst
                translationY = if (isCyber) sin(p * 41f) * 3f else 0f
                alpha = if (burst > 0.2f) 0.85f else 0f
            }
        )
        StyledTextAtom(
            text = text,
            baseStyle = baseStyle,
            styleConfig = styleConfig,
            overrideColor = overrideColor,
            maxLines = maxLines,
            modifier = Modifier.graphicsLayer {
                val p = progressProvider().coerceIn(0f, 1f)
                if (isCyber) {
                    val s = sin(p * 52f)
                    translationX = if (abs(s) > 0.75f) s * 6f else 0f
                    alpha = if (abs(s) > 0.92f) 0.4f else 1f
                }
            }
        )
    }
}

@Composable
private fun EchoTrailAnimatedText(
    text: String,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    styleConfig: TextStyleConfig,
    overrideColor: Color?,
    fontWeight: FontWeight,
    maxLines: Int,
    travelPx: Float,
    modifier: Modifier = Modifier
) {
    val baseStyle = LocalTextStyle.current.copy(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        listOf(0.18f to 0.28f, 0.10f to 0.50f, 0f to 1f).forEachIndexed { layer, (lag, layerAlpha) ->
            if (layer == 2) {
                StyledTextAtom(
                    text = text,
                    baseStyle = baseStyle,
                    styleConfig = styleConfig,
                    overrideColor = overrideColor,
                    maxLines = maxLines,
                    modifier = Modifier.graphicsLayer {
                        val p = (progressProvider() - lag).coerceIn(0f, 1f)
                        val e = easeOutCubic((p / 0.65f).coerceIn(0f, 1f))
                        translationX = -travelPx * 1.1f * (1f - e)
                        alpha = layerAlpha * (e * 1.4f).coerceIn(0f, 1f)
                    }
                )
            } else {
                Text(
                    text = text,
                    style = baseStyle,
                    color = ElectricCyan,
                    textAlign = TextAlign.Center,
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer {
                        val p = (progressProvider() - lag).coerceIn(0f, 1f)
                        val e = easeOutCubic((p / 0.65f).coerceIn(0f, 1f))
                        translationX = -travelPx * 1.1f * (1f - e)
                        alpha = layerAlpha * (e * 1.4f).coerceIn(0f, 1f)
                    }
                )
            }
        }
    }
}

@Composable
private fun SplitLockAnimatedText(
    text: String,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    styleConfig: TextStyleConfig,
    overrideColor: Color?,
    fontWeight: FontWeight,
    maxLines: Int,
    travelPx: Float,
    modifier: Modifier = Modifier
) {
    val baseStyle = LocalTextStyle.current.copy(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        StyledTextAtom(
            text = text,
            baseStyle = baseStyle,
            styleConfig = styleConfig,
            overrideColor = overrideColor,
            maxLines = maxLines,
            modifier = Modifier
                .drawWithContent {
                    clipRect(top = 0f, bottom = size.height * 0.5f) {
                        this@drawWithContent.drawContent()
                    }
                }
                .graphicsLayer {
                    val e = easeOutCubic((progressProvider() / 0.65f).coerceIn(0f, 1f))
                    translationX = -travelPx * 0.9f * (1f - e)
                    alpha = (e * 1.8f).coerceIn(0f, 1f)
                }
        )
        StyledTextAtom(
            text = text,
            baseStyle = baseStyle,
            styleConfig = styleConfig,
            overrideColor = overrideColor,
            maxLines = maxLines,
            modifier = Modifier
                .drawWithContent {
                    clipRect(top = size.height * 0.5f, bottom = size.height) {
                        this@drawWithContent.drawContent()
                    }
                }
                .graphicsLayer {
                    val e = easeOutCubic((progressProvider() / 0.65f).coerceIn(0f, 1f))
                    translationX = travelPx * 0.9f * (1f - e)
                    alpha = (e * 1.8f).coerceIn(0f, 1f)
                }
        )
    }
}

@Composable
private fun MaskedWipeAnimatedText(
    text: String,
    effect: AnimEffect,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    styleConfig: TextStyleConfig,
    overrideColor: Color?,
    fontWeight: FontWeight,
    maxLines: Int,
    modifier: Modifier = Modifier
) {
    val baseStyle = LocalTextStyle.current.copy(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing,
        lineHeight = fontSize * styleConfig.lineHeightMultiplier
    )
    StyledOrCurvedText(
        text = text,
        baseStyle = baseStyle,
        styleConfig = styleConfig,
        overrideColor = overrideColor,
        maxLines = maxLines,
        modifier = modifier.drawWithContent {
            val e = easeOutCubic((progressProvider() / 0.72f).coerceIn(0f, 1f))
            val w = size.width
            val h = size.height
            when (effect) {
                AnimEffect.CURTAIN_CENTER -> {
                    val half = (w * 0.5f) * e
                    clipRect(left = w * 0.5f - half, right = w * 0.5f + half) {
                        this@drawWithContent.drawContent()
                    }
                }
                AnimEffect.CURTAIN_VERTICAL -> {
                    val half = (h * 0.5f) * e
                    clipRect(top = h * 0.5f - half, bottom = h * 0.5f + half) {
                        this@drawWithContent.drawContent()
                    }
                }
                AnimEffect.WIPE_LEFT -> {
                    clipRect(left = 0f, right = w * e) {
                        this@drawWithContent.drawContent()
                    }
                }
                AnimEffect.WIPE_RIGHT -> {
                    clipRect(left = w * (1f - e), right = w) {
                        this@drawWithContent.drawContent()
                    }
                }
                AnimEffect.WIPE_DOWN -> {
                    clipRect(top = 0f, bottom = h * e) {
                        this@drawWithContent.drawContent()
                    }
                }
                AnimEffect.IRIS_CIRCLE -> {
                    val maxR = kotlin.math.hypot(w * 0.5f, h * 0.5f)
                    val path = Path().apply {
                        addOval(
                            Rect(
                                center = Offset(w * 0.5f, h * 0.5f),
                                radius = (maxR * e).coerceAtLeast(1f)
                            )
                        )
                    }
                    clipPath(path) {
                        this@drawWithContent.drawContent()
                    }
                }
                AnimEffect.LASER_SCAN -> {
                    val edge = w * e
                    clipRect(left = 0f, right = edge) {
                        this@drawWithContent.drawContent()
                    }
                    if (e in 0.02f..0.98f) {
                        drawLine(
                            color = ElectricCyan,
                            start = Offset(edge, 0f),
                            end = Offset(edge, h),
                            strokeWidth = 2.5.dp.toPx()
                        )
                    }
                }
                else -> drawContent()
            }
        }
    )
}

@Composable
private fun WholeBlockAnimatedText(
    text: String,
    effect: AnimEffect,
    progressProvider: () -> Float,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    styleConfig: TextStyleConfig,
    overrideColor: Color?,
    fontWeight: FontWeight,
    maxLines: Int,
    travelPx: Float,
    modifier: Modifier = Modifier
) {
    val baseStyle = LocalTextStyle.current.copy(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing,
        lineHeight = fontSize * styleConfig.lineHeightMultiplier
    )

    val drawModifier = when (effect) {
        AnimEffect.UNDERLINE_DRAW -> Modifier.drawBehind {
            val e = easeOutCubic((progressProvider() / 0.70f).coerceIn(0f, 1f))
            val lineW = size.width * e
            val startX = (size.width - lineW) * 0.5f
            val y = size.height + 2.dp.toPx()
            drawLine(
                brush = Brush.horizontalGradient(listOf(ElectricCyan, MotionCoral)),
                start = Offset(startX, y),
                end = Offset(startX + lineW, y),
                strokeWidth = 2.5.dp.toPx()
            )
        }
        AnimEffect.FRAME_DRAW -> Modifier.drawBehind {
            val e = easeOutCubic((progressProvider() / 0.70f).coerceIn(0f, 1f))
            val pad = 6.dp.toPx()
            val w = (size.width + pad * 2f) * e
            val h = size.height + pad * 2f
            drawRect(
                brush = Brush.linearGradient(listOf(ElectricCyan, MotionCoral)),
                topLeft = Offset((size.width - w) * 0.5f, -pad),
                size = Size(w, h),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }
        else -> Modifier
    }

    StyledOrCurvedText(
        text = text,
        baseStyle = baseStyle,
        styleConfig = styleConfig,
        overrideColor = overrideColor,
        maxLines = maxLines,
        modifier = modifier
            .then(drawModifier)
            .graphicsLayer {
                val p = progressProvider().coerceIn(0f, 1f)
                val enterP = (p / 0.65f).coerceIn(0f, 1f)
                var alphaVal = 1f
                var tx = 0f
                var ty = 0f
                var sx = 1f
                var sy = 1f
                var rotZ = 0f
                var rotX = 0f
                var rotY = 0f
                var origin = TransformOrigin.Center

                when (effect) {
                    AnimEffect.NONE -> Unit
                    AnimEffect.FADE_SMOOTH -> alphaVal = easeOutCubic(enterP)
                    AnimEffect.POP_ELASTIC -> {
                        val s = easeOutBack(enterP).coerceAtLeast(0f)
                        sx = s; sy = s
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLAM_RECOIL -> {
                        if (enterP < 0.55f) {
                            val k = easeInCubic(enterP / 0.55f)
                            val s = 2.6f - 1.6f * k
                            sx = s; sy = s
                            alphaVal = (k * 2f).coerceIn(0f, 1f)
                        } else {
                            val r = (enterP - 0.55f) / 0.45f
                            val shake = sin(r * 22f) * (1f - r) * 5f
                            tx = shake
                            ty = -abs(shake) * 0.6f
                        }
                    }
                    AnimEffect.BOUNCE_FLOOR -> {
                        ty = -travelPx * 0.9f * (1f - easeOutBounce(enterP))
                        alphaVal = (enterP * 3f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLIDE_LEFT -> {
                        val e = easeOutCubic(enterP)
                        tx = travelPx * 1.15f * (1f - e)
                        alphaVal = (enterP * 2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLIDE_RIGHT -> {
                        val e = easeOutCubic(enterP)
                        tx = -travelPx * 1.15f * (1f - e)
                        alphaVal = (enterP * 2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLIDE_UP -> {
                        val e = easeOutCubic(enterP)
                        ty = travelPx * 0.85f * (1f - e)
                        alphaVal = (enterP * 2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLIDE_DOWN -> {
                        val e = easeOutCubic(enterP)
                        ty = -travelPx * 0.85f * (1f - e)
                        alphaVal = (enterP * 2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLIDE_DIAGONAL -> {
                        val e = easeOutCubic(enterP)
                        tx = travelPx * (1f - e)
                        ty = travelPx * 0.7f * (1f - e)
                        alphaVal = (enterP * 2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SLINGSHOT -> {
                        if (enterP < 0.35f) {
                            val back = enterP / 0.35f
                            tx = -travelPx * 0.45f * back
                            sx = 1f - 0.15f * back
                        } else {
                            val shoot = easeOutBack((enterP - 0.35f) / 0.65f)
                            tx = -travelPx * 0.45f * (1f - shoot)
                            sx = 0.85f + 0.15f * shoot
                        }
                    }
                    AnimEffect.BRAKE_SKEW -> {
                        val e = easeOutCubic(enterP)
                        tx = -travelPx * 1.15f * (1f - e)
                        rotZ = if (enterP < 0.7f) -14f * (1f - enterP) else sin((enterP - 0.7f) * 20f) * 6f * (1f - enterP)
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.WHEEL_ROLL -> {
                        val e = easeOutCubic(enterP)
                        tx = -travelPx * 1.2f * (1f - e)
                        rotZ = -360f * (1f - e)
                        alphaVal = (enterP * 2.2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.PARACHUTE -> {
                        val e = easeOutCubic(enterP)
                        ty = -travelPx * 0.9f * (1f - e)
                        tx = sin(enterP * PI.toFloat() * 3f) * (travelPx * 0.28f) * (1f - e)
                        rotZ = cos(enterP * PI.toFloat() * 3f) * 14f * (1f - e)
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.ROCKET_UP -> {
                        if (p > 0.35f) {
                            val k = easeInCubic((p - 0.35f) / 0.65f)
                            ty = -travelPx * 1.6f * k
                            sy = 1f + 0.35f * k
                            alphaVal = (1f - k * 1.2f).coerceIn(0f, 1f)
                        }
                    }
                    AnimEffect.ZOOM_IN -> {
                        val e = easeOutCubic(enterP)
                        val s = 0.15f + 0.85f * e
                        sx = s; sy = s; alphaVal = e
                    }
                    AnimEffect.ZOOM_OUT -> {
                        val e = easeOutCubic(enterP)
                        val s = 2.0f - 1.0f * e
                        sx = s; sy = s; alphaVal = (enterP * 2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.HEARTBEAT -> {
                        val beat = sin(p * 2f * PI.toFloat() * 2f).coerceAtLeast(0f)
                        val s = 1f + beat * 0.24f
                        sx = s; sy = s
                    }
                    AnimEffect.JELLY_SQUASH -> {
                        val w = sin(p * PI.toFloat() * 5f) * (1f - p * 0.4f) * 0.28f
                        sx = 1f + w
                        sy = (1f - w * 0.75f).coerceAtLeast(0.55f)
                    }
                    AnimEffect.RUBBER_BAND -> {
                        val decay = 1f - enterP
                        val w = sin(enterP * PI.toFloat() * 4f) * decay * 0.38f
                        sx = (1f + w).coerceAtLeast(0.45f)
                        sy = (1f - w * 0.7f).coerceAtLeast(0.45f)
                    }
                    AnimEffect.HINGE_LEFT -> {
                        origin = TransformOrigin(0f, 0.5f)
                        rotY = 95f * (1f - easeOutBack(enterP))
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.HINGE_RIGHT -> {
                        origin = TransformOrigin(1f, 0.5f)
                        rotY = -95f * (1f - easeOutBack(enterP))
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.HINGE_TOP -> {
                        origin = TransformOrigin(0.5f, 0f)
                        rotZ = sin(p * 2f * PI.toFloat() * 2f) * 24f * (1f - p * 0.45f)
                    }
                    AnimEffect.UNFOLD_BOTTOM_3D -> {
                        origin = TransformOrigin(0.5f, 1f)
                        rotX = -90f * (1f - easeOutBack(enterP))
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.UNFOLD_TOP_3D -> {
                        origin = TransformOrigin(0.5f, 0f)
                        rotX = 90f * (1f - easeOutBack(enterP))
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    AnimEffect.COIN_FLIP_Y -> {
                        val e = easeOutCubic(enterP)
                        rotY = 540f * (1f - e)
                        alphaVal = (enterP * 2.2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.SOMERSAULT_X -> {
                        val e = easeOutCubic(enterP)
                        rotX = 540f * (1f - e)
                        alphaVal = (enterP * 2.2f).coerceIn(0f, 1f)
                    }
                    AnimEffect.PERSPECTIVE_TILT_3D -> {
                        val e = easeOutCubic(enterP)
                        rotX = 48f * (1f - e)
                        rotY = -36f * (1f - e)
                        val s = 0.7f + 0.3f * e
                        sx = s; sy = s
                        alphaVal = e
                    }
                    AnimEffect.SPIRAL_VORTEX -> {
                        val e = easeOutCubic(enterP)
                        val r = travelPx * 0.9f * (1f - e)
                        val angle = (1f - e) * 4f * PI.toFloat()
                        tx = cos(angle) * r
                        ty = sin(angle) * r * 0.65f
                        rotZ = 720f * (1f - e)
                        val s = 0.2f + 0.8f * e
                        sx = s; sy = s; alphaVal = e
                    }
                    AnimEffect.ORBIT_CIRCLE -> {
                        val angle = p * 2f * PI.toFloat()
                        tx = cos(angle) * (travelPx * 0.42f)
                        ty = sin(angle) * (travelPx * 0.24f)
                    }
                    AnimEffect.FIGURE_EIGHT -> {
                        val angle = p * 2f * PI.toFloat()
                        tx = sin(angle) * (travelPx * 0.48f)
                        ty = sin(angle * 2f) * (travelPx * 0.22f)
                    }
                    AnimEffect.ZIGZAG_PATH -> {
                        val seg = (enterP * 3f)
                        when {
                            seg < 1f -> {
                                tx = -travelPx * 0.7f * (1f - seg)
                                ty = -travelPx * 0.4f * (1f - seg)
                            }
                            seg < 2f -> {
                                val k = seg - 1f
                                tx = travelPx * 0.55f * (1f - abs(k * 2f - 1f))
                                ty = travelPx * 0.35f * (1f - k)
                            }
                            else -> {
                                val k = seg - 2f
                                tx = -travelPx * 0.2f * (1f - k)
                            }
                        }
                    }
                    AnimEffect.SWING_PENDULUM -> {
                        rotZ = sin(p * 2f * PI.toFloat() * 2f) * 18f * (1f - p * 0.35f)
                    }
                    AnimEffect.FLOAT_LEVITATE -> {
                        ty = sin(p * 2f * PI.toFloat()) * (travelPx * 0.22f)
                        rotZ = cos(p * 2f * PI.toFloat()) * 4f
                    }
                    AnimEffect.CRT_TV -> {
                        if (enterP < 0.4f) {
                            val k = enterP / 0.4f
                            sx = k
                            sy = 0.08f
                        } else {
                            val k = easeOutCubic((enterP - 0.4f) / 0.6f)
                            sx = 1f
                            sy = 0.08f + 0.92f * k
                        }
                    }
                    AnimEffect.NEON_FLICKER -> {
                        alphaVal = when {
                            p < 0.10f -> 0.1f
                            p < 0.18f -> 1f
                            p < 0.26f -> 0.15f
                            p < 0.34f -> 0.95f
                            p < 0.42f -> 0.25f
                            else -> 1f
                        }
                    }
                    AnimEffect.SEISMIC_QUAKE -> {
                        val decay = 1f - p * 0.3f
                        tx = sin(p * 65f) * (travelPx * 0.18f) * decay
                        ty = cos(p * 53f) * (travelPx * 0.14f) * decay
                        rotZ = sin(p * 47f) * 5f * decay
                    }
                    AnimEffect.UNDERLINE_DRAW, AnimEffect.FRAME_DRAW -> {
                        alphaVal = (enterP * 2.5f).coerceIn(0f, 1f)
                    }
                    else -> Unit
                }

                alpha = alphaVal
                translationX = tx
                translationY = ty
                scaleX = sx
                scaleY = sy
                rotationZ = rotZ
                rotationX = rotX
                rotationY = rotY
                transformOrigin = origin
                cameraDistance = 12f * density
            }
    )
}
