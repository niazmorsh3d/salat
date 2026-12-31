package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.domain.astronomy.PresetCities
import com.example.domain.model.AppLanguage
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
import com.example.domain.model.JuristicMethod
import com.example.domain.model.ThemePreference
import com.example.ui.strings.AppStrings
import com.example.ui.viewmodel.AppUpdateUiState
import com.example.ui.viewmodel.SalahUiState
import com.example.ui.viewmodel.UpdateStatus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: SalahUiState,
    updateState: AppUpdateUiState,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onDetectGps: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onSelectJuristicMethod: (JuristicMethod) -> Unit,
    onUpdateHijriOffset: (Int) -> Unit,
    onToggleAdhanSound: (Boolean) -> Unit,
    onTogglePrayerNotification: (com.example.domain.model.PrayerType, Boolean) -> Unit,
    onSelectReminderMinutes: (Int) -> Unit,
    onTestAdhanNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val lang = settings.language
    var showLicenseDialog by remember { mutableStateOf(false) }

    val cityName = AppStrings.cityName(settings.location, lang)
    val countryName = AppStrings.countryName(settings.location, lang)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "language_and_theme") {
                SettingsCard(title = AppStrings.languageTitle(lang)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppLanguage.entries.forEach { option ->
                            FilterChip(
                                selected = settings.language == option,
                                onClick = { onSelectLanguage(option) },
                                label = { Text(option.nativeLabel) },
                                modifier = Modifier.testTag("lang_${option.code}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = AppStrings.appearanceTitle(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = settings.themePreference == pref,
                                onClick = { onSelectTheme(pref) },
                                label = { Text(AppStrings.themeLabel(pref, lang)) },
                                modifier = Modifier.testTag("theme_${pref.id}")
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = AppStrings.keepScreenOnTitle(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = AppStrings.keepScreenOnDesc(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.keepScreenOn,
                            onCheckedChange = onToggleKeepScreenOn,
                            modifier = Modifier.testTag("keep_screen_on_switch")
                        )
                    }
                }
            }

            item(key = "location_card") {
                SettingsCard(title = AppStrings.locationSectionTitle(lang)) {
                    Text(
                        text = if (countryName.isNotEmpty()) "$cityName, $countryName" else cityName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${String.format("%.4f", settings.location.latitude)}°, " +
                            "${String.format("%.4f", settings.location.longitude)}° • ${settings.location.timeZoneId}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDetectGps,
                            enabled = !state.isDetectingLocation,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_gps_button")
                        ) {
                            if (state.isDetectingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gps_fixed),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.detectGpsLabel(lang), maxLines = 1)
                        }

                        Button(
                            onClick = onOpenCityPicker,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_city_button")
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_location_on),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.chooseCityLabel(lang), maxLines = 1)
                        }
                    }
                }
            }

            item(key = "notifications_card") {
                SettingsCard(title = AppStrings.notificationsSectionTitle(lang)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.adhanSoundTitle(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = AppStrings.adhanSoundDesc(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.adhanSoundEnabled,
                            onCheckedChange = onToggleAdhanSound,
                            modifier = Modifier.testTag("adhan_sound_switch")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = AppStrings.reminderOffsetTitle(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0, 5, 10, 15).forEach { minutes ->
                            FilterChip(
                                selected = settings.reminderMinutesBefore == minutes,
                                onClick = { onSelectReminderMinutes(minutes) },
                                label = { Text(AppStrings.reminderOptionLabel(minutes, lang)) },
                                modifier = Modifier.testTag("reminder_chip_$minutes")
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = AppStrings.adhanPrayersTitle(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            com.example.domain.model.PrayerType.FAJR,
                            com.example.domain.model.PrayerType.DHUHR,
                            com.example.domain.model.PrayerType.ASR,
                            com.example.domain.model.PrayerType.MAGHRIB,
                            com.example.domain.model.PrayerType.ISHA
                        ).forEach { prayer ->
                            val enabled = prayer in settings.enabledNotifications
                            FilterChip(
                                selected = enabled,
                                onClick = { onTogglePrayerNotification(prayer, !enabled) },
                                label = { Text(AppStrings.prayerShortName(prayer, lang)) },
                                modifier = Modifier.testTag("settings_notif_${prayer.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onTestAdhanNotification,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("test_adhan_button")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_notifications_active),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(AppStrings.testAdhanButton(lang))
                    }
                }
            }

            item(key = "calculation_card") {
                SettingsCard(title = AppStrings.calculationSectionTitle(lang)) {
                    CalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCalculationMethod(method) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.calculationMethod == method,
                                onClick = { onSelectCalculationMethod(method) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.methodLabel(method, lang),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        JuristicMethod.entries.forEach { jm ->
                            FilterChip(
                                selected = settings.juristicMethod == jm,
                                onClick = { onSelectJuristicMethod(jm) },
                                label = { Text(AppStrings.juristicLabel(jm, lang)) },
                                modifier = Modifier.testTag("juristic_${jm.id}")
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.hijriAdjustmentTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateHijriOffset(settings.hijriDayOffset - 1) },
                                enabled = settings.hijriDayOffset > -2
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_remove),
                                    contentDescription = "Decrease Hijri offset"
                                )
                            }
                            Text(
                                text = AppStrings.toLocalizedDigits(
                                    if (settings.hijriDayOffset > 0) "+${settings.hijriDayOffset}" else "${settings.hijriDayOffset}",
                                    lang
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { onUpdateHijriOffset(settings.hijriDayOffset + 1) },
                                enabled = settings.hijriDayOffset < 2
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_add),
                                    contentDescription = "Increase Hijri offset"
                                )
                            }
                        }
                    }
                }
            }

            item(key = "about_card") {
                SettingsCard(title = AppStrings.aboutSectionTitle(lang)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLicenseDialog = true }
                            .testTag("open_source_license_card"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "صُنِعَ فِي سَبِيلِ اللَّهِ",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppStrings.aboutTagline(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = AppStrings.aboutDescription(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Salat • ${AppStrings.appVersionLabel(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, lang)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.testTag("app_version_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))

                    val updateStatusText = when (val st = updateState.status) {
                        UpdateStatus.Idle -> null
                        UpdateStatus.Checking -> AppStrings.checkingForUpdates(lang)
                        UpdateStatus.UpToDate -> AppStrings.upToDateStatus(lang)
                        is UpdateStatus.Available -> AppStrings.updateAvailableStatus(st.version, lang)
                        UpdateStatus.NoRelease -> AppStrings.noReleaseYetStatus(lang)
                        UpdateStatus.Offline -> AppStrings.updateOfflineStatus(lang)
                        UpdateStatus.Error -> AppStrings.updateErrorStatus(lang)
                    }
                    val updateStatusColor = when (updateState.status) {
                        is UpdateStatus.Available -> MaterialTheme.colorScheme.primary
                        UpdateStatus.Offline, UpdateStatus.Error -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    if (updateStatusText != null) {
                        Text(
                            text = updateStatusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = updateStatusColor,
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .testTag("update_status_text")
                        )
                    }

                    val isChecking = updateState.status == UpdateStatus.Checking
                    val hasUpdate = updateState.status is UpdateStatus.Available &&
                        updateState.availableRelease != null

                    if (hasUpdate) {
                        Button(
                            onClick = onOpenUpdateDialog,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("check_update_button")
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_system_update),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(AppStrings.updateNowButton(lang))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onCheckForUpdates,
                            enabled = !isChecking,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("check_update_button")
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_system_update),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isChecking) {
                                    AppStrings.checkingForUpdates(lang)
                                } else {
                                    AppStrings.checkForUpdatesLabel(lang)
                                }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            title = { Text(AppStrings.openSourceTitle(lang)) },
            text = {
                Text(
                    text = "صُنِعَ فِي سَبِيلِ اللَّهِ\n${AppStrings.aboutTagline(lang)}\n\n" +
                        "${AppStrings.aboutDescription(lang)}\n\n" +
                        AppStrings.appVersionLabel(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, lang),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenseDialog = false }) {
                    Text(AppStrings.closeLabel(lang))
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    lang: AppLanguage,
    currentCity: CityLocation,
    isDetectingGps: Boolean,
    onDetectGps: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredCities = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            PresetCities.all
        } else {
            PresetCities.all.filter {
                it.nameEn.lowercase().contains(q) ||
                    it.nameBn.contains(q) ||
                    it.countryEn.lowercase().contains(q) ||
                    it.countryBn.contains(q)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = AppStrings.chooseCityLabel(lang),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedButton(
                onClick = {
                    onDetectGps()
                    onDismiss()
                },
                enabled = !isDetectingGps,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("sheet_gps_button")
            ) {
                Icon(painter = painterResource(id = R.drawable.ic_gps_fixed), contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.detectGpsLabel(lang))
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(AppStrings.searchCityHint(lang)) },
                leadingIcon = { Icon(painter = painterResource(id = R.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = filteredCities,
                    key = { "${it.nameEn}_${it.latitude}" }
                ) { city ->
                    val isSelected = city.nameEn == currentCity.nameEn &&
                        city.countryEn == currentCity.countryEn
                    val label = "${AppStrings.cityName(city, lang)}, ${AppStrings.countryName(city, lang)}"

                    Card(
                        onClick = {
                            onSelectCity(city)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${String.format("%.1f", city.latitude)}°, ${String.format("%.1f", city.longitude)}°",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
