package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerType
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AwqatColors
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LocalAwqatColors
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.SalahUiState
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PrayerTimesScreen(
    state: SalahUiState,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onSelectPreviewWaqt: (PrayerType?) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.settings.language
    val tzId = state.settings.location.timeZoneId
    val tz = remember(tzId) { TimeZone.getTimeZone(tzId) }
    val cityName = AppStrings.cityName(state.settings.location, lang)
    val palette = LocalAwqatColors.current

    val minuteBucket = state.nowMillis / 60_000L
    val dateText = remember(minuteBucket, lang, tzId) {
        AppStrings.formatGregorianDate(state.nowMillis, tz, lang)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SalatHeaderBar(
                dateText = dateText,
                cityName = cityName,
                lang = lang,
                palette = palette,
                onOpenCityPicker = onOpenCityPicker
            )

            if (!hasNotificationPermission) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.cardBg),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_notifications),
                                contentDescription = null,
                                tint = palette.accent
                            )
                            Text(
                                text = AppStrings.notificationPermissionPrompt(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onRequestNotificationPermission,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier.testTag("grant_notification_button")
                        ) {
                            Text(AppStrings.allowButton(lang), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            HeroWaqtSplitDashboardCard(
                state = state,
                tz = tz,
                lang = lang,
                palette = palette,
                onSelectPreviewWaqt = onSelectPreviewWaqt
            )

            WaqtPreviewDemoCard(
                selectedPreview = state.previewWaqtId,
                lang = lang,
                palette = palette,
                onSelectPreview = onSelectPreviewWaqt
            )

            state.todaySchedule?.let { schedule ->
                SunTimesCard(
                    sunriseMillis = schedule.sunriseMillis,
                    sunsetMillis = schedule.sunsetMillis,
                    tz = tz,
                    lang = lang,
                    palette = palette
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SalatHeaderBar(
    dateText: String,
    cityName: String,
    lang: AppLanguage,
    palette: AwqatColors,
    onOpenCityPicker: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gps_pulse")
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "gps_halo_scale"
    )
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "gps_halo_alpha"
    )
    val dotScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gps_dot_scale"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.42f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    palette.elevatedBg,
                                    palette.cardDeepBg
                                )
                            )
                        )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_crescent_moon),
                        contentDescription = "Salat",
                        tint = palette.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "صلاة",
                    fontSize = 18.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                Text(
                    text = AppStrings.appTitle(lang),
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 21.sp,
                    color = palette.textPrimary
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 11.5.sp,
                    color = palette.textSecondary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            onClick = onOpenCityPicker,
            shape = RoundedCornerShape(50),
            color = palette.cardBg.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("location_selector_chip")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier.size(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer {
                                scaleX = haloScale
                                scaleY = haloScale
                                alpha = haloAlpha
                            }
                            .background(palette.accent, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer {
                                scaleX = dotScale
                                scaleY = dotScale
                            }
                            .background(palette.accent, CircleShape)
                    )
                }
                Text(
                    text = AppStrings.offlineGpsBadge(cityName, lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp,
                    color = palette.accentSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HeroWaqtSplitDashboardCard(
    state: SalahUiState,
    tz: TimeZone,
    lang: AppLanguage,
    palette: AwqatColors,
    onSelectPreviewWaqt: (PrayerType?) -> Unit
) {
    val currentWaqtName = when {
        state.currentPrayer != null -> AppStrings.prayerShortName(state.currentPrayer, lang)
        state.isDuhaWindow -> AppStrings.duhaWindowName(lang)
        else -> AppStrings.prayerShortName(PrayerType.ISHA, lang)
    }
    val currentWaqtArabic = when {
        state.currentPrayer != null -> AppStrings.prayerArabicLabel(state.currentPrayer)
        state.isDuhaWindow -> AppStrings.duhaWindowArabic()
        else -> AppStrings.prayerArabicLabel(PrayerType.ISHA)
    }

    val liveClockText = AppStrings.formatTimeWithPeriod(state.effectiveTimeMillis, tz, lang)
    val startText = AppStrings.formatCompactTime(state.currentWaqtStartMillis, tz, lang)
    val endText = AppStrings.formatCompactTime(state.currentWaqtEndMillis, tz, lang)
    val countdownText = AppStrings.formatCountdown(state.countdownMillis, lang)
    val remainingPct = (state.remainingRatio * 100f).roundToInt().coerceIn(1, 100)

    val cardGradient = remember(palette.cardBg, palette.cardDeepBg) {
        Brush.verticalGradient(colors = listOf(palette.cardBg, palette.cardDeepBg))
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_countdown_card")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            val isCompact = maxWidth < 350.dp
            val rightColWidth = (maxWidth * 0.43f).coerceIn(132.dp, 178.dp)
            val dividerGap = 11.dp
            val ringSize = (maxWidth - rightColWidth - dividerGap - 4.dp).coerceIn(166.dp, 224.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT SIDE: Large Circular Countdown Ring & Status
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.shellBg.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = liveClockText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 10.5.sp,
                            color = palette.textSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(ringSize)
                            .testTag("glow_cyan_progress_ring")
                    ) {
                        GlowAccentHeroRing(
                            remainingRatio = state.remainingRatio,
                            palette = palette,
                            modifier = Modifier.fillMaxSize()
                        )

                        val ringWaqtTitle = if (state.isDuhaWindow) {
                            AppStrings.duhaWindowRingName(lang)
                        } else {
                            currentWaqtName
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = if (state.isDuhaWindow) 22.dp else 16.dp)
                        ) {
                            Text(
                                text = ringWaqtTitle,
                                style = TextStyle(
                                    fontFamily = when (lang) {
                                        AppLanguage.BENGALI -> HindSiliguriFontFamily
                                        AppLanguage.ARABIC, AppLanguage.URDU -> FontFamily.Default
                                        else -> OutfitFontFamily
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = when {
                                        state.isDuhaWindow && isCompact -> 13.5.sp
                                        state.isDuhaWindow -> 15.sp
                                        isCompact -> 19.sp
                                        else -> 21.sp
                                    },
                                    lineHeight = when {
                                        state.isDuhaWindow && isCompact -> 15.5.sp
                                        state.isDuhaWindow -> 17.5.sp
                                        isCompact -> 22.sp
                                        else -> 24.sp
                                    },
                                    color = palette.accent,
                                    shadow = if (palette.isDark) {
                                        Shadow(
                                            color = palette.accent.copy(alpha = 0.35f),
                                            offset = Offset.Zero,
                                            blurRadius = 12f
                                        )
                                    } else {
                                        null
                                    }
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = if (state.isDuhaWindow) 2 else 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("ring_waqt_name_text")
                            )
                            Text(
                                text = AppStrings.waqtEndsInLabel(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = if (state.isDuhaWindow && isCompact) 9.5.sp else 10.sp,
                                color = palette.accentSoft.copy(alpha = 0.92f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(if (state.isDuhaWindow) 1.dp else 2.dp))
                            Text(
                                text = "\u2066$countdownText\u2069",
                                style = TextStyle(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = when {
                                        state.isDuhaWindow && isCompact -> 21.sp
                                        state.isDuhaWindow -> 23.sp
                                        isCompact -> 24.sp
                                        else -> 27.sp
                                    },
                                    color = palette.textPrimary,
                                    letterSpacing = 0.5.sp,
                                    shadow = if (palette.isDark) {
                                        Shadow(
                                            color = palette.accent.copy(alpha = 0.40f),
                                            offset = Offset.Zero,
                                            blurRadius = 16f
                                        )
                                    } else {
                                        null
                                    }
                                ),
                                maxLines = 1,
                                modifier = Modifier.testTag("countdown_timer_text")
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.shellBg.copy(alpha = 0.82f),
                                border = BorderStroke(0.75.dp, palette.border)
                            ) {
                                Text(
                                    text = "\u2066$startText-$endText\u2069",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 10.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "$currentWaqtArabic • \u2066${AppStrings.toLocalizedDigits(remainingPct.toString(), lang)}%\u2069",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accentSoft.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(5.dp))

                // Vertical Separator
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(ringSize + 18.dp)
                        .background(palette.border.copy(alpha = 0.55f))
                )

                Spacer(modifier = Modifier.width(5.dp))

                // RIGHT SIDE: Ultra-compact Prayer Times ("নামাজের ওয়াক্ত সমূহ")
                Column(
                    modifier = Modifier.width(rightColWidth),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(bottom = 1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(11.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.accent)
                        )
                        Text(
                            text = AppStrings.todaysWaqtsHeader(lang),
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = if (isCompact) 11.5.sp else 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    state.prayerItems
                        .filter { it.type != PrayerType.SUNRISE }
                        .forEach { item ->
                            val isActive = item.isCurrent
                            val shortName = AppStrings.prayerShortName(item.type, lang)
                            val sTime = AppStrings.formatCompactTime(item.timeMillis, tz, lang)
                            val eTime = AppStrings.formatCompactTime(item.endTimeMillis, tz, lang)

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isActive) {
                                    palette.accent.copy(alpha = 0.16f)
                                } else {
                                    palette.shellBg.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    width = if (isActive) 1.dp else 0.5.dp,
                                    color = if (isActive) {
                                        palette.accent.copy(alpha = 0.65f)
                                    } else {
                                        palette.border.copy(alpha = 0.45f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectPreviewWaqt(item.type) }
                                    .testTag("prayer_row_${item.type.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = shortName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = if (isCompact) 11.5.sp else 12.5.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) palette.accent else palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "\u2066$sTime-$eTime\u2069",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = when (lang) {
                                            AppLanguage.BENGALI -> HindSiliguriFontFamily
                                            AppLanguage.ARABIC, AppLanguage.URDU -> FontFamily.Default
                                            else -> OutfitFontFamily
                                        },
                                        fontSize = if (isCompact) 11.sp else 12.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isActive) palette.accent else palette.textPrimary.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                }
            }
        }
    }
}

@Composable
private fun GlowAccentHeroRing(
    remainingRatio: Float,
    palette: AwqatColors,
    modifier: Modifier = Modifier
) {
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(4f, 10f), 0f) }
    val ringColors = remember(palette.accentSoft, palette.accent, palette.accentDeep) {
        listOf(palette.accentSoft, palette.accent, palette.accentDeep, palette.accentSoft)
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerTickRadius = size.minDimension / 2f - 3.dp.toPx()
        val ringRadius = size.minDimension / 2f - 12.dp.toPx()
        val ringTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
        val ringSize = Size(ringRadius * 2f, ringRadius * 2f)
        val strokeWidth = (size.minDimension * 0.056f).coerceIn(7.dp.toPx(), 11.dp.toPx())

        drawCircle(
            color = palette.accentSoft.copy(alpha = 0.14f),
            radius = outerTickRadius,
            center = center,
            style = Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = dashEffect
            )
        )

        drawCircle(
            color = palette.trackBg,
            radius = ringRadius,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        val sweep = 360f * remainingRatio.coerceIn(0f, 1f)
        if (sweep > 0f) {
            if (palette.isDark) {
                drawArc(
                    color = palette.accent.copy(alpha = 0.18f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = ringTopLeft,
                    size = ringSize,
                    style = Stroke(width = strokeWidth * 2.2f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = palette.accent.copy(alpha = 0.36f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = ringTopLeft,
                    size = ringSize,
                    style = Stroke(width = strokeWidth * 1.5f, cap = StrokeCap.Round)
                )
            }

            drawArc(
                brush = Brush.sweepGradient(
                    colors = ringColors,
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            val tipRad = Math.toRadians((-90.0 + sweep))
            val tipCenter = Offset(
                center.x + (ringRadius * cos(tipRad)).toFloat(),
                center.y + (ringRadius * sin(tipRad)).toFloat()
            )
            drawCircle(
                color = palette.accent.copy(alpha = 0.6f),
                radius = 5.5.dp.toPx(),
                center = tipCenter
            )
            drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = tipCenter
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WaqtPreviewDemoCard(
    selectedPreview: PrayerType?,
    lang: AppLanguage,
    palette: AwqatColors,
    onSelectPreview: (PrayerType?) -> Unit
) {
    val options: List<Pair<PrayerType?, String>> = remember(lang) {
        listOf(
            null to AppStrings.liveChipLabel(lang),
            PrayerType.FAJR to AppStrings.prayerShortName(PrayerType.FAJR, lang),
            PrayerType.DHUHR to AppStrings.prayerShortName(PrayerType.DHUHR, lang),
            PrayerType.ASR to AppStrings.prayerShortName(PrayerType.ASR, lang),
            PrayerType.MAGHRIB to AppStrings.prayerShortName(PrayerType.MAGHRIB, lang),
            PrayerType.ISHA to AppStrings.prayerShortName(PrayerType.ISHA, lang)
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardBg.copy(alpha = 0.85f)),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.previewModeTitle(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = AppStrings.previewLiveStatus(selectedPreview != null, lang),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (prayer, label) ->
                    val selected = selectedPreview == prayer
                    Surface(
                        onClick = { onSelectPreview(prayer) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.accent else palette.shellBg.copy(alpha = 0.82f),
                        border = if (selected) null else BorderStroke(1.dp, palette.border),
                        modifier = Modifier.testTag("preview_chip_${prayer?.id ?: "live"}")
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.onAccent else palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SunTimesCard(
    sunriseMillis: Long,
    sunsetMillis: Long,
    tz: TimeZone,
    lang: AppLanguage,
    palette: AwqatColors
) {
    val sunriseText = remember(sunriseMillis, lang, tz.id) {
        AppStrings.formatTimeWithPeriod(sunriseMillis, tz, lang)
    }
    val sunsetText = remember(sunsetMillis, lang, tz.id) {
        AppStrings.formatTimeWithPeriod(sunsetMillis, tz, lang)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardBg.copy(alpha = 0.85f)),
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunrise_sunset_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.elevatedBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_brightness_5),
                        contentDescription = AppStrings.sunriseLabel(lang),
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = AppStrings.sunriseLabel(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 11.5.sp,
                        color = palette.textMuted,
                        maxLines = 1
                    )
                    Text(
                        text = sunriseText,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(34.dp)
                    .background(palette.border.copy(alpha = 0.6f))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.elevatedBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_wb_twilight),
                        contentDescription = AppStrings.sunsetLabel(lang),
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = AppStrings.sunsetLabel(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 11.5.sp,
                        color = palette.textMuted,
                        maxLines = 1
                    )
                    Text(
                        text = sunsetText,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
