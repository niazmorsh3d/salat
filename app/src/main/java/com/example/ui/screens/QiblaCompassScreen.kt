package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.astronomy.QiblaCalculator
import com.example.domain.model.AppLanguage
import com.example.ui.strings.AppStrings
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.SalahUiState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassScreen(
    state: SalahUiState,
    onOpenCityPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.settings.language
    val qiblaBearing = state.qiblaInfo.bearingDegrees.toFloat()
    val rawHeading = state.compassReading.trueNorthAzimuthDeg
    val isSensorAvailable = state.compassReading.isSensorAvailable

    // Unwrap heading continuously so crossing 0/360 doesn't spin backwards
    var continuousHeading by remember { mutableFloatStateOf(rawHeading) }
    LaunchedEffect(rawHeading) {
        val prevMod = ((continuousHeading % 360f) + 360f) % 360f
        var diff = rawHeading - prevMod
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        continuousHeading += diff
    }

    val animatedHeading by animateFloatAsState(
        targetValue = continuousHeading,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "compass_heading"
    )

    val deltaToQibla = QiblaCalculator.shortestAngleDelta(
        currentHeadingDeg = rawHeading.toDouble(),
        targetBearingDeg = qiblaBearing.toDouble()
    )
    val isAligned = isSensorAvailable && abs(deltaToQibla) <= 3.0

    val haptic = LocalHapticFeedback.current
    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val dialGlowColor by animateColorAsState(
        targetValue = if (isAligned) com.example.ui.theme.LocalAwqatColors.current.accent else MaterialTheme.colorScheme.secondary,
        label = "qibla_glow"
    )

    val cityName = if (lang == AppLanguage.BENGALI) state.settings.location.nameBn else state.settings.location.nameEn

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "qibla_header") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = AppStrings.qiblaTitle(lang),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = AppStrings.qiblaSubtitle(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        onClick = onOpenCityPicker,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_location_on),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cityName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (!isSensorAvailable) {
                item(key = "no_sensor_notice") {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sensors_off),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = AppStrings.noMagnetometerNotice(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            } else if (isAligned) {
                item(key = "aligned_badge") {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("qibla_aligned_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = AppStrings.qiblaAlignedBanner(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item(key = "compass_dial") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .widthIn(max = 340.dp)
                        .aspectRatio(1f)
                        .testTag("qibla_compass_canvas"),
                    contentAlignment = Alignment.Center
                ) {
                    QiblaCompassCanvas(
                        headingDeg = if (isSensorAvailable) animatedHeading else 0f,
                        qiblaBearingDeg = qiblaBearing,
                        isAligned = isAligned,
                        accentColor = dialGlowColor,
                        lang = lang
                    )

                    // Center readout hub
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        border = BorderStroke(2.dp, dialGlowColor),
                        modifier = Modifier.size(92.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = AppStrings.toLocalizedDigits(
                                    "${qiblaBearing.roundToInt()}°",
                                    lang
                                ),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = dialGlowColor
                            )
                            Text(
                                text = AppStrings.navQibla(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "telemetry_cards") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompassStatCard(
                        label = AppStrings.qiblaAngleLabel(lang),
                        value = AppStrings.toLocalizedDigits(
                            "${qiblaBearing.roundToInt()}°",
                            lang
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    CompassStatCard(
                        label = AppStrings.deviceHeadingLabel(lang),
                        value = if (isSensorAvailable) {
                            AppStrings.toLocalizedDigits("${rawHeading.roundToInt()}°", lang)
                        } else {
                            "—"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    CompassStatCard(
                        label = AppStrings.distanceToMakkahLabel(lang),
                        value = AppStrings.toLocalizedDigits(
                            "${state.qiblaInfo.distanceKm.roundToInt()} ${AppStrings.kmUnit(lang)}",
                            lang
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (isSensorAvailable) {
                item(key = "accuracy_chip") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_explore_filled),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = AppStrings.sensorAccuracyLabel(state.compassReading.accuracy, lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QiblaCompassCanvas(
    headingDeg: Float,
    qiblaBearingDeg: Float,
    isAligned: Boolean,
    accentColor: Color,
    lang: AppLanguage
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val textMeasurer = rememberTextMeasurer()

    val cardinals = listOf(
        0f to AppStrings.cardinalN(lang),
        90f to AppStrings.cardinalE(lang),
        180f to AppStrings.cardinalS(lang),
        270f to AppStrings.cardinalW(lang)
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer subtle glow ring when aligned
        if (isAligned) {
            drawCircle(
                color = primaryColor.copy(alpha = 0.14f),
                radius = radius,
                center = center
            )
        }

        // Fixed phone-top lubber mark
        drawLine(
            color = accentColor,
            start = Offset(center.x, center.y - radius + 2.dp.toPx()),
            end = Offset(center.x, center.y - radius + 16.dp.toPx()),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Compass disc
        val discRadius = radius - 14.dp.toPx()
        drawCircle(
            color = surfaceColor,
            radius = discRadius,
            center = center
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.55f),
            radius = discRadius,
            center = center,
            style = Stroke(width = 2.5.dp.toPx())
        )
        drawCircle(
            color = surfaceVariant.copy(alpha = 0.5f),
            radius = discRadius * 0.78f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Rotating rose (-headingDeg)
        rotate(degrees = -headingDeg, pivot = center) {
            // Degree tick marks every 5 degrees
            for (deg in 0 until 360 step 5) {
                val angleRad = Math.toRadians((deg - 90).toDouble())
                val isMajor = deg % 30 == 0
                val isCardinal = deg % 90 == 0
                val tickLen = when {
                    isCardinal -> 14.dp.toPx()
                    isMajor -> 10.dp.toPx()
                    else -> 5.dp.toPx()
                }
                val outerR = discRadius - 4.dp.toPx()
                val innerR = outerR - tickLen
                val start = Offset(
                    center.x + (innerR * cos(angleRad)).toFloat(),
                    center.y + (innerR * sin(angleRad)).toFloat()
                )
                val end = Offset(
                    center.x + (outerR * cos(angleRad)).toFloat(),
                    center.y + (outerR * sin(angleRad)).toFloat()
                )
                drawLine(
                    color = when {
                        deg == 0 -> Color(0xFFD9383A)
                        isMajor -> onSurface.copy(alpha = 0.75f)
                        else -> mutedColor.copy(alpha = 0.4f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = if (isCardinal) 2.5.dp.toPx() else if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Cardinal letters
            drawCardinals(
                textMeasurer = textMeasurer,
                cardinals = cardinals,
                center = center,
                labelRadius = discRadius - 29.dp.toPx(),
                northColor = Color(0xFFD9383A),
                defaultColor = onSurface
            )

            // Qibla Pointer Needle pointing toward qiblaBearingDeg
            rotate(degrees = qiblaBearingDeg, pivot = center) {
                val needlePath = Path().apply {
                    moveTo(center.x, center.y - discRadius + 18.dp.toPx())
                    lineTo(center.x + 11.dp.toPx(), center.y - 18.dp.toPx())
                    lineTo(center.x - 11.dp.toPx(), center.y - 18.dp.toPx())
                    close()
                }
                drawPath(
                    path = needlePath,
                    color = if (isAligned) primaryColor else GoldHighlight
                )

                // Tail counterbalance
                drawLine(
                    color = mutedColor.copy(alpha = 0.45f),
                    start = Offset(center.x, center.y + 38.dp.toPx()),
                    end = Offset(center.x, center.y + discRadius * 0.65f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Kaaba icon cube near tip
                val kaabaSize = 18.dp.toPx()
                val kaabaTopLeft = Offset(
                    center.x - kaabaSize / 2f,
                    center.y - discRadius + 38.dp.toPx()
                )
                drawRect(
                    color = Color(0xFF1A1A1A),
                    topLeft = kaabaTopLeft,
                    size = Size(kaabaSize, kaabaSize)
                )
                drawLine(
                    color = GoldHighlight,
                    start = Offset(kaabaTopLeft.x, kaabaTopLeft.y + kaabaSize * 0.28f),
                    end = Offset(kaabaTopLeft.x + kaabaSize, kaabaTopLeft.y + kaabaSize * 0.28f),
                    strokeWidth = 2.5.dp.toPx()
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCardinals(
    textMeasurer: TextMeasurer,
    cardinals: List<Pair<Float, String>>,
    center: Offset,
    labelRadius: Float,
    northColor: Color,
    defaultColor: Color
) {
    cardinals.forEach { (deg, label) ->
        val rad = Math.toRadians((deg - 90).toDouble())
        val pos = Offset(
            center.x + (labelRadius * cos(rad)).toFloat(),
            center.y + (labelRadius * sin(rad)).toFloat()
        )
        val measured = textMeasurer.measure(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (deg == 0f) northColor else defaultColor
            )
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(
                pos.x - measured.size.width / 2f,
                pos.y - measured.size.height / 2f
            )
        )
    }
}
