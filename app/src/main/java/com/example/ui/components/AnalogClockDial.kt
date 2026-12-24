package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.DialStyle
import com.example.model.HandAngles
import com.example.model.MovementType
import com.example.ui.theme.IvoryDialPalette
import com.example.ui.theme.LumeBackground
import com.example.ui.theme.LumeCyan
import com.example.ui.theme.MarineNavyDialPalette
import com.example.ui.theme.ObsidianDialPalette
import com.example.ui.theme.RailwayDialPalette
import com.example.ui.theme.WatchDialPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ROMAN_NUMERALS = listOf(
    "XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"
)

fun dialPaletteFor(style: DialStyle): WatchDialPalette = when (style) {
    DialStyle.OBSIDIAN -> ObsidianDialPalette
    DialStyle.IVORY -> IvoryDialPalette
    DialStyle.RAILWAY -> RailwayDialPalette
    DialStyle.MARINE_NAVY -> MarineNavyDialPalette
}

@Composable
fun AnalogClockDial(
    angles: HandAngles,
    dialStyle: DialStyle,
    movementType: MovementType,
    lumeEnabled: Boolean,
    showDateWindow: Boolean,
    onDialTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val palette = dialPaletteFor(dialStyle)
    val lumeAmount by animateFloatAsState(
        targetValue = if (lumeEnabled) 1f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "lume_transition",
    )

    val brandTitle = stringResource(R.string.clock_brand_title)
    val movementSub = stringResource(movementType.dialSubRes)
    val dialDesc = stringResource(R.string.clock_dial_content_desc)

    val serifTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.cormorant_garamond) ?: Typeface.SERIF
    }
    val sansTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.space_grotesk) ?: Typeface.SANS_SERIF
    }
    val monoTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
    }

    val interactionSource = remember { MutableInteractionSource() }
    val useLollipop = palette.useLollipopSecond || movementType == MovementType.SWISS_RAILWAY

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .fillMaxSize()
            .testTag("analog_clock_dial")
            .semantics { contentDescription = dialDesc }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onDialTap,
            ),
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.minDimension * 0.485f
        val bezelThickness = outerRadius * 0.082f
        val dialRadius = outerRadius - bezelThickness

        // 1. Ambient case drop shadow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.58f * (1f - lumeAmount * 0.5f)),
                    Color.Black.copy(alpha = 0.22f * (1f - lumeAmount * 0.5f)),
                    Color.Transparent,
                ),
                center = center + Offset(0f, outerRadius * 0.075f),
                radius = outerRadius * 1.12f,
            ),
            radius = outerRadius * 1.12f,
            center = center + Offset(0f, outerRadius * 0.075f),
        )

        // 2. Outer metallic bezel & chamfered rehaut
        val bezelTop = lerp(palette.outerBezelTop, Color(0xFF13181C), lumeAmount * 0.85f)
        val bezelBottom = lerp(palette.outerBezelBottom, Color(0xFF07090B), lumeAmount * 0.85f)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(bezelTop, lerp(bezelTop, bezelBottom, 0.45f), bezelBottom, bezelTop.copy(alpha = 0.9f)),
                start = center - Offset(outerRadius, outerRadius),
                end = center + Offset(outerRadius, outerRadius),
            ),
            radius = outerRadius,
            center = center,
        )

        // Fine outer edge highlight
        drawCircle(
            color = Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.35f).copy(
                alpha = (if (palette.isDark) 0.16f else 0.35f) * (1f - lumeAmount * 0.8f),
            ),
            radius = outerRadius - 1.5f,
            center = center,
            style = Stroke(width = 1.6f),
        )

        // Inner chamfer shadow between bezel and crystal
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.18f * (1f - lumeAmount)),
                ),
                start = center - Offset(dialRadius, dialRadius),
                end = center + Offset(dialRadius, dialRadius),
            ),
            radius = dialRadius + bezelThickness * 0.22f,
            center = center,
            style = Stroke(width = bezelThickness * 0.32f),
        )

        // 3. Dial face surface (sunburst or porcelain)
        val dialCenterColor = lerp(palette.dialCenter, LumeBackground, lumeAmount * 0.94f)
        val dialEdgeColor = lerp(palette.dialEdge, Color.Black, lumeAmount * 0.96f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(dialCenterColor, dialEdgeColor),
                center = center - Offset(dialRadius * 0.15f, dialRadius * 0.18f),
                radius = dialRadius * 1.18f,
            ),
            radius = dialRadius,
            center = center,
        )

        // Subtle metallic sunburst grain on dark dials
        if (palette.isDark && lumeAmount < 0.9f) {
            drawSunburstTexture(center, dialRadius, alpha = 0.032f * (1f - lumeAmount))
        }

        // Subtle concentric inner guilloche ring
        val innerRingColor = lerp(palette.innerBezelRing, LumeCyan.copy(alpha = 0.22f), lumeAmount)
        drawCircle(
            color = innerRingColor.copy(alpha = if (palette.useRailwayBatons) 0.0f else 0.38f),
            radius = dialRadius * 0.945f,
            center = center,
            style = Stroke(width = dialRadius * 0.008f),
        )

        // Recessed inner ring border for Ivory enamel dial (Chemin de fer)
        if (palette.useRomanNumerals) {
            val railOuter = dialRadius * 0.895f
            val railInner = dialRadius * 0.835f
            val railColor = lerp(palette.minorTick, LumeCyan.copy(alpha = 0.3f), lumeAmount)
            drawCircle(color = railColor.copy(alpha = 0.55f), radius = railOuter, center = center, style = Stroke(width = dialRadius * 0.006f))
            drawCircle(color = railColor.copy(alpha = 0.55f), radius = railInner, center = center, style = Stroke(width = dialRadius * 0.006f))
        }

        // 4. Hour & Minute ticks / numerals
        drawDialIndices(
            center = center,
            dialRadius = dialRadius,
            palette = palette,
            lumeAmount = lumeAmount,
            serifTypeface = serifTypeface,
            sansTypeface = sansTypeface,
            isPausedAtTwelve = angles.isPausedAtTwelve,
        )

        // 5. Dial signatures
        drawDialText(
            center = center,
            dialRadius = dialRadius,
            palette = palette,
            lumeAmount = lumeAmount,
            brandTitle = brandTitle,
            movementSub = movementSub,
            vphLabel = movementType.vphLabel,
            sansTypeface = sansTypeface,
            monoTypeface = monoTypeface,
        )

        // 6. Optional Date Aperture at 3 o'clock
        if (showDateWindow) {
            drawDateWindow(
                center = center,
                dialRadius = dialRadius,
                dayOfMonth = angles.dayOfMonth,
                palette = palette,
                lumeAmount = lumeAmount,
                monoTypeface = monoTypeface,
            )
        }

        // 7. Hands stack (Hour -> Minute -> Second) with realistic height-scaled drop shadows
        drawHourHand(
            center = center,
            dialRadius = dialRadius,
            degrees = angles.hourDegrees,
            palette = palette,
            lumeAmount = lumeAmount,
        )

        drawMinuteHand(
            center = center,
            dialRadius = dialRadius,
            degrees = angles.minuteDegrees,
            palette = palette,
            lumeAmount = lumeAmount,
        )

        drawSecondHand(
            center = center,
            dialRadius = dialRadius,
            degrees = angles.secondDegrees,
            palette = palette,
            lumeAmount = lumeAmount,
            useLollipop = useLollipop,
        )

        // 8. Center Pinion Stack
        drawCenterPinion(
            center = center,
            dialRadius = dialRadius,
            palette = palette,
            lumeAmount = lumeAmount,
            useLollipop = useLollipop,
        )

        // 9. Restrained domed sapphire crystal sheen
        if (lumeAmount < 0.85f) {
            drawSapphireReflection(center, dialRadius, alpha = (1f - lumeAmount) * 0.085f)
        }
    }
}

private fun DrawScope.drawSunburstTexture(center: Offset, radius: Float, alpha: Float) {
    val rays = 72
    for (i in 0 until rays) {
        val angleRad = (i * (360.0 / rays)) * PI / 180.0
        val wave = (cos(angleRad * 2.0 - 0.8) + 1.0) * 0.5
        val lineAlpha = (alpha * (0.25 + wave * 0.9)).toFloat()
        val end = Offset(
            center.x + (cos(angleRad) * radius * 0.99).toFloat(),
            center.y + (sin(angleRad) * radius * 0.99).toFloat(),
        )
        drawLine(
            color = Color.White.copy(alpha = lineAlpha),
            start = center,
            end = end,
            strokeWidth = radius * 0.015f,
        )
    }
}

private fun DrawScope.drawDialIndices(
    center: Offset,
    dialRadius: Float,
    palette: WatchDialPalette,
    lumeAmount: Float,
    serifTypeface: Typeface,
    sansTypeface: Typeface,
    isPausedAtTwelve: Boolean,
) {
    val majorColor = lerp(palette.majorTick, LumeCyan, lumeAmount * 0.92f)
    val minorColor = lerp(palette.minorTick, LumeCyan.copy(alpha = 0.35f), lumeAmount)

    for (i in 0 until 60) {
        val angleDeg = i * 6f
        val isHour = i % 5 == 0
        rotate(degrees = angleDeg, pivot = center) {
            if (palette.useRailwayBatons) {
                if (isHour) {
                    val w = dialRadius * 0.068f
                    val h = dialRadius * 0.215f
                    val top = center.y - dialRadius * 0.905f
                    if (lumeAmount > 0.05f) {
                        drawRoundRect(
                            color = LumeCyan.copy(alpha = 0.28f * lumeAmount),
                            topLeft = Offset(center.x - w * 0.8f, top - h * 0.08f),
                            size = Size(w * 1.6f, h * 1.16f),
                            cornerRadius = CornerRadius(w * 0.4f, w * 0.4f),
                        )
                    }
                    drawRect(
                        color = majorColor,
                        topLeft = Offset(center.x - w / 2f, top),
                        size = Size(w, h),
                    )
                } else {
                    val w = dialRadius * 0.022f
                    val h = dialRadius * 0.072f
                    val top = center.y - dialRadius * 0.905f
                    drawRect(
                        color = minorColor,
                        topLeft = Offset(center.x - w / 2f, top),
                        size = Size(w, h),
                    )
                }
            } else if (palette.useRomanNumerals) {
                val top = center.y - dialRadius * 0.892f
                val bottom = center.y - dialRadius * 0.838f
                drawLine(
                    color = if (isHour) majorColor else minorColor.copy(alpha = 0.8f),
                    start = Offset(center.x, top),
                    end = Offset(center.x, bottom),
                    strokeWidth = if (isHour) dialRadius * 0.017f else dialRadius * 0.009f,
                    cap = StrokeCap.Butt,
                )
            } else {
                // Applied luxury baton indices with luminous center stripe
                if (isHour) {
                    val isTwelve = i == 0
                    val h = dialRadius * (if (isTwelve) 0.165f else 0.145f)
                    val top = center.y - dialRadius * 0.885f
                    if (isTwelve) {
                        // Iconic double baton at 12
                        val singleW = dialRadius * 0.026f
                        val gap = dialRadius * 0.020f
                        for (side in listOf(-1f, 1f)) {
                            val left = center.x + side * (gap / 2f + singleW / 2f) - singleW / 2f
                            if (lumeAmount > 0.05f) {
                                drawRoundRect(
                                    color = LumeCyan.copy(alpha = 0.35f * lumeAmount),
                                    topLeft = Offset(left - singleW * 0.4f, top - singleW * 0.4f),
                                    size = Size(singleW * 1.8f, h + singleW * 0.8f),
                                    cornerRadius = CornerRadius(singleW, singleW),
                                )
                            }
                            drawRoundRect(
                                color = lerp(palette.majorTick, Color(0xFF283136), lumeAmount * 0.7f),
                                topLeft = Offset(left, top),
                                size = Size(singleW, h),
                                cornerRadius = CornerRadius(singleW * 0.35f, singleW * 0.35f),
                            )
                            drawRoundRect(
                                color = lerp(palette.lumeFill, LumeCyan, lumeAmount),
                                topLeft = Offset(left + singleW * 0.24f, top + h * 0.10f),
                                size = Size(singleW * 0.52f, h * 0.80f),
                                cornerRadius = CornerRadius(singleW * 0.2f, singleW * 0.2f),
                            )
                        }
                    } else {
                        val w = dialRadius * 0.036f
                        if (lumeAmount > 0.05f) {
                            drawRoundRect(
                                color = LumeCyan.copy(alpha = 0.30f * lumeAmount),
                                topLeft = Offset(center.x - w * 0.85f, top - w * 0.3f),
                                size = Size(w * 1.7f, h + w * 0.6f),
                                cornerRadius = CornerRadius(w * 0.5f, w * 0.5f),
                            )
                        }
                        // Metallic bezel frame
                        drawRoundRect(
                            color = lerp(palette.majorTick, Color(0xFF263034), lumeAmount * 0.68f),
                            topLeft = Offset(center.x - w / 2f, top),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(w * 0.25f, w * 0.25f),
                        )
                        // Luminous infill
                        drawRoundRect(
                            color = lerp(palette.lumeFill, LumeCyan, lumeAmount),
                            topLeft = Offset(center.x - w * 0.24f, top + h * 0.12f),
                            size = Size(w * 0.48f, h * 0.76f),
                            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f),
                        )
                    }
                } else {
                    val tickH = dialRadius * 0.044f
                    val top = center.y - dialRadius * 0.885f
                    drawLine(
                        color = minorColor.copy(alpha = 0.75f),
                        start = Offset(center.x, top),
                        end = Offset(center.x, top + tickH),
                        strokeWidth = dialRadius * 0.0085f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }

    // Subtle pulsing confirmation dot at 12 o'clock during Swiss Railway 1.5s hold
    if (isPausedAtTwelve) {
        val dotY = center.y - dialRadius * 0.942f
        drawCircle(
            color = lerp(palette.secondHand, LumeCyan, lumeAmount).copy(alpha = 0.38f),
            radius = dialRadius * 0.036f,
            center = Offset(center.x, dotY),
        )
        drawCircle(
            color = lerp(palette.secondHand, LumeCyan, lumeAmount),
            radius = dialRadius * 0.017f,
            center = Offset(center.x, dotY),
        )
    }

    // Draw classic numerals on Ivory dial (Roman)
    if (palette.useRomanNumerals) {
        val numeralRadius = dialRadius * 0.70f
        val textColor = lerp(palette.numeral, LumeCyan, lumeAmount * 0.9f)
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor.toArgb()
                textAlign = Paint.Align.CENTER
                textSize = dialRadius * 0.138f
                typeface = Typeface.create(serifTypeface, Typeface.BOLD)
            }
            val fm = paint.fontMetrics
            val baselineOffset = -(fm.ascent + fm.descent) / 2f
            for (h in 0 until 12) {
                val rad = (h * 30.0 - 90.0) * PI / 180.0
                val x = center.x + (cos(rad) * numeralRadius).toFloat()
                val y = center.y + (sin(rad) * numeralRadius).toFloat() + baselineOffset
                canvas.nativeCanvas.drawText(ROMAN_NUMERALS[h], x, y, paint)
            }
        }
    } else if (!palette.useRailwayBatons) {
        // Subtle 12, 6, 9 micro-accent numerals or pure applied baton look (keep 3 open for date)
        val accentRadius = dialRadius * 0.64f
        val numeralColor = lerp(palette.subText, LumeCyan.copy(alpha = 0.75f), lumeAmount)
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = numeralColor.copy(alpha = 0.78f).toArgb()
                textAlign = Paint.Align.CENTER
                textSize = dialRadius * 0.048f
                typeface = Typeface.create(sansTypeface, Typeface.NORMAL)
                letterSpacing = 0.06f
            }
            val fm = paint.fontMetrics
            val baselineOffset = -(fm.ascent + fm.descent) / 2f
            // Crisp minute track numerals 60 / 15 / 30 / 45 outside the baton ring
            listOf(0 to "60", 15 to "15", 30 to "30", 45 to "45").forEach { (m, label) ->
                if (m == 15) return@forEach // Keep 3 o'clock clean near date window
                val rad = (m * 6.0 - 90.0) * PI / 180.0
                val x = center.x + (cos(rad) * (dialRadius * 0.935f)).toFloat()
                val y = center.y + (sin(rad) * (dialRadius * 0.935f)).toFloat() + baselineOffset
                canvas.nativeCanvas.drawText(label, x, y, paint)
            }
            // Subtle accent dot marker under 12 for unmistakable orientation in lume mode
            if (lumeAmount > 0.1f) {
                drawCircle(
                    color = LumeCyan.copy(alpha = 0.25f * lumeAmount),
                    radius = dialRadius * 0.03f,
                    center = Offset(center.x, center.y - accentRadius * 1.12f),
                )
            }
        }
    }
}

private fun DrawScope.drawDialText(
    center: Offset,
    dialRadius: Float,
    palette: WatchDialPalette,
    lumeAmount: Float,
    brandTitle: String,
    movementSub: String,
    vphLabel: String,
    sansTypeface: Typeface,
    monoTypeface: Typeface,
) {
    val textAlpha = 1f - lumeAmount * 0.65f
    val brandColor = lerp(palette.brandText, LumeCyan, lumeAmount * 0.4f).copy(alpha = textAlpha)
    val subColor = lerp(palette.subText, LumeCyan, lumeAmount * 0.35f).copy(alpha = textAlpha * 0.9f)

    // Delicate applied diamond emblem above brand wordmark
    if (!palette.useRailwayBatons) {
        val diamondY = center.y - dialRadius * 0.44f
        val dSize = dialRadius * 0.025f
        val path = Path().apply {
            moveTo(center.x, diamondY - dSize)
            lineTo(center.x + dSize * 0.72f, diamondY)
            lineTo(center.x, diamondY + dSize)
            lineTo(center.x - dSize * 0.72f, diamondY)
            close()
        }
        drawPath(path, color = brandColor.copy(alpha = brandColor.alpha * 0.9f))
    }

    drawIntoCanvas { canvas ->
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brandColor.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = dialRadius * if (palette.useRailwayBatons) 0.068f else 0.062f
            typeface = Typeface.create(sansTypeface, Typeface.BOLD)
            letterSpacing = if (palette.useRailwayBatons) 0.16f else 0.22f
        }
        canvas.nativeCanvas.drawText(
            brandTitle,
            center.x,
            center.y - dialRadius * if (palette.useRailwayBatons) 0.33f else 0.32f,
            brandPaint,
        )

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subColor.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = dialRadius * 0.046f
            typeface = Typeface.create(monoTypeface, Typeface.NORMAL)
            letterSpacing = 0.14f
        }
        canvas.nativeCanvas.drawText(
            movementSub,
            center.x,
            center.y + dialRadius * 0.34f,
            subPaint,
        )

        val vphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subColor.copy(alpha = subColor.alpha * 0.75f).toArgb()
            textAlign = Paint.Align.CENTER
            textSize = dialRadius * 0.038f
            typeface = Typeface.create(monoTypeface, Typeface.NORMAL)
            letterSpacing = 0.12f
        }
        canvas.nativeCanvas.drawText(
            vphLabel,
            center.x,
            center.y + dialRadius * 0.42f,
            vphPaint,
        )
    }
}

private fun DrawScope.drawDateWindow(
    center: Offset,
    dialRadius: Float,
    dayOfMonth: Int,
    palette: WatchDialPalette,
    lumeAmount: Float,
    monoTypeface: Typeface,
) {
    val winW = dialRadius * 0.17f
    val winH = dialRadius * 0.135f
    val winCenterX = center.x + dialRadius * 0.50f
    val topLeft = Offset(winCenterX - winW / 2f, center.y - winH / 2f)

    // Beveled metallic aperture border
    val borderColor = lerp(palette.dateWindowBorder, LumeCyan.copy(alpha = 0.35f), lumeAmount)
    val bgColor = lerp(palette.dateWindowBg, Color(0xFF06090B), lumeAmount)
    val txtColor = lerp(palette.dateWindowText, LumeCyan, lumeAmount * 0.85f)

    drawRoundRect(
        color = borderColor,
        topLeft = topLeft - Offset(dialRadius * 0.012f, dialRadius * 0.012f),
        size = Size(winW + dialRadius * 0.024f, winH + dialRadius * 0.024f),
        cornerRadius = CornerRadius(dialRadius * 0.022f, dialRadius * 0.022f),
    )
    drawRoundRect(
        color = bgColor,
        topLeft = topLeft,
        size = Size(winW, winH),
        cornerRadius = CornerRadius(dialRadius * 0.014f, dialRadius * 0.014f),
    )

    drawIntoCanvas { canvas ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = txtColor.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = winH * 0.66f
            typeface = Typeface.create(monoTypeface, Typeface.BOLD)
        }
        val fm = paint.fontMetrics
        val baselineOffset = -(fm.ascent + fm.descent) / 2f
        canvas.nativeCanvas.drawText(
            dayOfMonth.toString(),
            winCenterX,
            center.y + baselineOffset,
            paint,
        )
    }
}

private fun DrawScope.drawHourHand(
    center: Offset,
    dialRadius: Float,
    degrees: Float,
    palette: WatchDialPalette,
    lumeAmount: Float,
) {
    val length = dialRadius * 0.52f
    val tail = dialRadius * 0.12f
    val halfW = dialRadius * if (palette.useRailwayBatons) 0.041f else 0.036f
    val shadowOff = Offset(dialRadius * 0.014f, dialRadius * 0.020f)
    val handColor = lerp(palette.hourHand, Color(0xFF1F272B), lumeAmount * 0.72f)
    val lumeStripColor = lerp(palette.lumeFill, LumeCyan, lumeAmount)

    val path = buildHandPath(center, length, tail, halfW, palette)

    // Shadow layer (slightly offset in screen space)
    if (lumeAmount < 0.8f) {
        rotate(degrees = degrees, pivot = center + shadowOff) {
            val sPath = buildHandPath(center + shadowOff, length, tail, halfW, palette)
            drawPath(sPath, color = palette.handShadow.copy(alpha = palette.handShadow.alpha * (1f - lumeAmount)))
        }
    }

    rotate(degrees = degrees, pivot = center) {
        if (lumeAmount > 0.05f && !palette.useRomanNumerals) {
            drawLine(
                color = LumeCyan.copy(alpha = 0.34f * lumeAmount),
                start = Offset(center.x, center.y - dialRadius * 0.08f),
                end = Offset(center.x, center.y - length * 0.88f),
                strokeWidth = halfW * 2.2f,
                cap = StrokeCap.Round,
            )
        }
        drawPath(path, color = handColor)
        if (!palette.useRailwayBatons && !palette.useRomanNumerals) {
            // Faceted bevel highlight
            drawLine(
                color = Color.White.copy(alpha = 0.25f * (1f - lumeAmount)),
                start = Offset(center.x - halfW * 0.35f, center.y - dialRadius * 0.06f),
                end = Offset(center.x - halfW * 0.08f, center.y - length * 0.90f),
                strokeWidth = halfW * 0.22f,
            )
            // Luminous center strip
            drawLine(
                color = lumeStripColor,
                start = Offset(center.x, center.y - dialRadius * 0.14f),
                end = Offset(center.x, center.y - length * 0.78f),
                strokeWidth = halfW * 0.56f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawMinuteHand(
    center: Offset,
    dialRadius: Float,
    degrees: Float,
    palette: WatchDialPalette,
    lumeAmount: Float,
) {
    val length = dialRadius * 0.76f
    val tail = dialRadius * 0.14f
    val halfW = dialRadius * if (palette.useRailwayBatons) 0.032f else 0.028f
    val shadowOff = Offset(dialRadius * 0.020f, dialRadius * 0.030f)
    val handColor = lerp(palette.minuteHand, Color(0xFF1F272B), lumeAmount * 0.72f)
    val lumeStripColor = lerp(palette.lumeFill, LumeCyan, lumeAmount)

    val path = buildHandPath(center, length, tail, halfW, palette)

    if (lumeAmount < 0.8f) {
        rotate(degrees = degrees, pivot = center + shadowOff) {
            val sPath = buildHandPath(center + shadowOff, length, tail, halfW, palette)
            drawPath(sPath, color = palette.handShadow.copy(alpha = palette.handShadow.alpha * (1f - lumeAmount)))
        }
    }

    rotate(degrees = degrees, pivot = center) {
        if (lumeAmount > 0.05f && !palette.useRomanNumerals) {
            drawLine(
                color = LumeCyan.copy(alpha = 0.34f * lumeAmount),
                start = Offset(center.x, center.y - dialRadius * 0.10f),
                end = Offset(center.x, center.y - length * 0.90f),
                strokeWidth = halfW * 2.4f,
                cap = StrokeCap.Round,
            )
        }
        drawPath(path, color = handColor)
        if (!palette.useRailwayBatons && !palette.useRomanNumerals) {
            drawLine(
                color = Color.White.copy(alpha = 0.28f * (1f - lumeAmount)),
                start = Offset(center.x - halfW * 0.35f, center.y - dialRadius * 0.06f),
                end = Offset(center.x - halfW * 0.08f, center.y - length * 0.92f),
                strokeWidth = halfW * 0.22f,
            )
            drawLine(
                color = lumeStripColor,
                start = Offset(center.x, center.y - dialRadius * 0.15f),
                end = Offset(center.x, center.y - length * 0.82f),
                strokeWidth = halfW * 0.56f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun buildHandPath(
    center: Offset,
    length: Float,
    tail: Float,
    halfW: Float,
    palette: WatchDialPalette,
): Path = Path().apply {
    if (palette.useRailwayBatons) {
        // Bold squared iconic Swiss railway baton hands
        moveTo(center.x - halfW * 1.15f, center.y + tail)
        lineTo(center.x - halfW * 0.88f, center.y - length)
        lineTo(center.x + halfW * 0.88f, center.y - length)
        lineTo(center.x + halfW * 1.15f, center.y + tail)
        close()
    } else if (palette.useRomanNumerals) {
        // Classic Breguet/Lancet tapered blued steel hands
        moveTo(center.x, center.y + tail)
        lineTo(center.x - halfW * 0.95f, center.y)
        cubicTo(
            center.x - halfW * 0.85f, center.y - length * 0.42f,
            center.x - halfW * 0.28f, center.y - length * 0.82f,
            center.x, center.y - length,
        )
        cubicTo(
            center.x + halfW * 0.28f, center.y - length * 0.82f,
            center.x + halfW * 0.85f, center.y - length * 0.42f,
            center.x + halfW * 0.95f, center.y,
        )
        close()
    } else {
        // Refined beveled Dauphine / baton luxury hand
        moveTo(center.x - halfW * 0.72f, center.y + tail)
        lineTo(center.x - halfW * 1.05f, center.y - dialRadiusSafe(length) * 0.06f)
        lineTo(center.x - halfW * 0.34f, center.y - length * 0.91f)
        lineTo(center.x, center.y - length)
        lineTo(center.x + halfW * 0.34f, center.y - length * 0.91f)
        lineTo(center.x + halfW * 1.05f, center.y - dialRadiusSafe(length) * 0.06f)
        lineTo(center.x + halfW * 0.72f, center.y + tail)
        close()
    }
}

private fun dialRadiusSafe(length: Float): Float = length

private fun DrawScope.drawSecondHand(
    center: Offset,
    dialRadius: Float,
    degrees: Float,
    palette: WatchDialPalette,
    lumeAmount: Float,
    useLollipop: Boolean,
) {
    val length = dialRadius * if (useLollipop) 0.68f else 0.86f
    val tail = dialRadius * 0.23f
    val strokeW = dialRadius * if (useLollipop) 0.022f else 0.011f
    val lollipopR = dialRadius * 0.072f
    val shadowOff = Offset(dialRadius * 0.028f, dialRadius * 0.042f)
    val secColor = lerp(palette.secondHand, LumeCyan, lumeAmount * 0.78f)

    if (lumeAmount < 0.8f) {
        val sc = center + shadowOff
        rotate(degrees = degrees, pivot = sc) {
            drawLine(
                color = palette.handShadow.copy(alpha = palette.handShadow.alpha * 0.85f * (1f - lumeAmount)),
                start = Offset(sc.x, sc.y + tail),
                end = Offset(sc.x, sc.y - length),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
            if (useLollipop) {
                drawCircle(
                    color = palette.handShadow.copy(alpha = palette.handShadow.alpha * 0.85f * (1f - lumeAmount)),
                    radius = lollipopR,
                    center = Offset(sc.x, sc.y - length),
                )
            }
        }
    }

    rotate(degrees = degrees, pivot = center) {
        if (lumeAmount > 0.05f) {
            if (useLollipop) {
                drawCircle(
                    color = LumeCyan.copy(alpha = 0.36f * lumeAmount),
                    radius = lollipopR * 1.48f,
                    center = Offset(center.x, center.y - length),
                )
            } else {
                drawCircle(
                    color = LumeCyan.copy(alpha = 0.35f * lumeAmount),
                    radius = dialRadius * 0.048f,
                    center = Offset(center.x, center.y - length * 0.76f),
                )
            }
        }

        drawLine(
            color = secColor,
            start = Offset(center.x, center.y + tail),
            end = Offset(center.x, center.y - length),
            strokeWidth = strokeW,
            cap = StrokeCap.Round,
        )

        if (useLollipop) {
            drawCircle(
                color = secColor,
                radius = lollipopR,
                center = Offset(center.x, center.y - length),
            )
        } else {
            // Balanced tear-drop counterweight and subtle luminous pip
            drawCircle(
                color = secColor,
                radius = dialRadius * 0.028f,
                center = Offset(center.x, center.y + tail * 0.62f),
            )
            drawCircle(
                color = lerp(palette.lumeFill, LumeCyan, lumeAmount),
                radius = dialRadius * 0.022f,
                center = Offset(center.x, center.y - length * 0.76f),
            )
            drawCircle(
                color = secColor,
                radius = dialRadius * 0.026f,
                center = Offset(center.x, center.y - length * 0.76f),
                style = Stroke(width = dialRadius * 0.009f),
            )
        }
    }
}

private fun DrawScope.drawCenterPinion(
    center: Offset,
    dialRadius: Float,
    palette: WatchDialPalette,
    lumeAmount: Float,
    useLollipop: Boolean,
) {
    val outer = lerp(
        if (useLollipop) palette.secondHand else palette.centerCapOuter,
        Color(0xFF283238),
        lumeAmount * 0.6f,
    )
    val inner = lerp(palette.centerCapInner, Color(0xFF0A0E10), lumeAmount * 0.7f)
    drawCircle(
        color = outer,
        radius = dialRadius * 0.044f,
        center = center,
    )
    drawCircle(
        color = inner,
        radius = dialRadius * 0.020f,
        center = center,
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.45f * (1f - lumeAmount)),
        radius = dialRadius * 0.008f,
        center = center - Offset(dialRadius * 0.006f, dialRadius * 0.006f),
    )
}

private fun DrawScope.drawSapphireReflection(center: Offset, dialRadius: Float, alpha: Float) {
    val ovalRect = Rect(
        left = center.x - dialRadius * 0.92f,
        top = center.y - dialRadius * 0.94f,
        right = center.x + dialRadius * 0.92f,
        bottom = center.y + dialRadius * 0.08f,
    )
    val clipPath = Path().apply {
        addOval(ovalRect)
    }
    drawPath(
        path = clipPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha),
                Color.Transparent,
            ),
            startY = center.y - dialRadius * 0.94f,
            endY = center.y + dialRadius * 0.08f,
        ),
    )
}
