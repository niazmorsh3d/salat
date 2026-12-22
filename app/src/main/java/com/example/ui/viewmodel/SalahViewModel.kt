package com.example.ui.viewmodel

import android.app.Application
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.domain.astronomy.HijriCalendarConverter
import com.example.domain.astronomy.PrayerTimeCalculator
import com.example.domain.astronomy.QiblaCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.CalculationMethod
import com.example.domain.model.CityLocation
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.HighLatitudeRule
import com.example.domain.model.HijriDate
import com.example.domain.model.JuristicMethod
import com.example.domain.model.PrayerType
import com.example.domain.model.PrayerTimeItem
import com.example.domain.model.QiblaInfo
import com.example.domain.model.ThemePreference
import com.example.location.LocationHelper
import com.example.notifications.AdhanAlarmScheduler
import com.example.notifications.AdhanNotificationHelper
import com.example.sensors.CompassReading
import com.example.sensors.QiblaCompassSensorManager
import com.example.ui.strings.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

data class SalahUiState(
    val settings: UserSettings = UserSettings(),
    val nowMillis: Long = System.currentTimeMillis(),
    val effectiveTimeMillis: Long = System.currentTimeMillis(),
    val todaySchedule: DailyPrayerSchedule? = null,
    val hijriDate: HijriDate = HijriDate(1, 1, 1448),
    val prayerItems: List<PrayerTimeItem> = emptyList(),
    val currentPrayer: PrayerType? = null,
    val isDuhaWindow: Boolean = false,
    val currentWaqtStartMillis: Long = 0L,
    val currentWaqtEndMillis: Long = 0L,
    val countdownMillis: Long = 0L,
    val remainingRatio: Float = 0.5f,
    val previewWaqtId: PrayerType? = null,
    val qiblaInfo: QiblaInfo = QiblaCalculator.calculate(23.8103, 90.4125),
    val compassReading: CompassReading = CompassReading(),
    val isDetectingLocation: Boolean = false,
    val statusMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class SalahViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val locationHelper = LocationHelper(application)
    private val compassSensorManager = QiblaCompassSensorManager(application)

    private val isQiblaActive = MutableStateFlow(false)
    private val isDetectingLocation = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val previewState = MutableStateFlow<Pair<PrayerType?, Long>>(null to 0L)

    private data class AstronomyCacheKey(
        val year: Int,
        val dayOfYear: Int,
        val timeZoneId: String,
        val latitude: Double,
        val longitude: Double,
        val method: CalculationMethod,
        val juristicMethod: JuristicMethod,
        val highLatitudeRule: HighLatitudeRule,
        val hijriDayOffset: Int
    )

    private data class CachedAstronomy(
        val key: AstronomyCacheKey,
        val yesterdaySchedule: DailyPrayerSchedule,
        val todaySchedule: DailyPrayerSchedule,
        val tomorrowSchedule: DailyPrayerSchedule,
        val hijriDate: HijriDate,
        val qiblaInfo: QiblaInfo
    )

    @Volatile
    private var cachedAstronomy: CachedAstronomy? = null

    private val isAppForeground = MutableStateFlow(true)
    private val initialSettings: UserSettings = prefsRepo.readInitialSettingsSync()
    private var latestSettings: UserSettings = initialSettings
    private var latestCompass: CompassReading =
        CompassReading(isSensorAvailable = compassSensorManager.hasCompassHardware())

    private val tickerFlow = isAppForeground.flatMapLatest { active ->
        if (active) {
            flow {
                var tick = 0L
                while (true) {
                    emit(System.currentTimeMillis() to tick)
                    delay(1_000L)
                    tick++
                }
            }
        } else {
            flowOf(System.currentTimeMillis() to 0L)
        }
    }

    private val compassFlow = combine(
        isQiblaActive,
        prefsRepo.settingsFlow.map { it.location.latitude to it.location.longitude }.distinctUntilChanged()
    ) { active, coords -> active to coords }
        .flatMapLatest { (active, coords) ->
            if (active) {
                compassSensorManager.observeAzimuth(coords.first, coords.second)
            } else {
                flowOf(
                    CompassReading(
                        trueNorthAzimuthDeg = 0f,
                        accuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
                        isSensorAvailable = compassSensorManager.hasCompassHardware()
                    )
                )
            }
        }

    private val _uiState = MutableStateFlow(
        buildUiState(
            settings = initialSettings,
            nowMillis = System.currentTimeMillis(),
            tickCount = 0L,
            compass = latestCompass,
            detecting = false,
            preview = null to 0L,
            status = null
        )
    )
    val uiState: StateFlow<SalahUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                prefsRepo.settingsFlow,
                tickerFlow,
                compassFlow,
                isDetectingLocation,
                previewState,
                statusMessage
            ) { arr ->
                val settings = arr[0] as UserSettings
                @Suppress("UNCHECKED_CAST")
                val tickPair = arr[1] as Pair<Long, Long>
                val compass = arr[2] as CompassReading
                val detecting = arr[3] as Boolean
                @Suppress("UNCHECKED_CAST")
                val preview = arr[4] as Pair<PrayerType?, Long>
                val status = arr[5] as String?
                latestSettings = settings
                latestCompass = compass
                buildUiState(
                    settings = settings,
                    nowMillis = tickPair.first,
                    tickCount = tickPair.second,
                    compass = compass,
                    detecting = detecting,
                    preview = preview,
                    status = status
                )
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }

        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { settings ->
                withContext(Dispatchers.IO) {
                    try {
                        AdhanAlarmScheduler.scheduleUpcoming(getApplication(), settings)
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    fun onAppForegroundChanged(foreground: Boolean) {
        isAppForeground.value = foreground
        if (foreground) {
            _uiState.value = buildUiState(
                settings = latestSettings,
                nowMillis = System.currentTimeMillis(),
                tickCount = 0L,
                compass = latestCompass,
                detecting = isDetectingLocation.value,
                preview = previewState.value,
                status = statusMessage.value
            )
        }
    }

    private fun buildUiState(
        settings: UserSettings,
        nowMillis: Long,
        tickCount: Long,
        compass: CompassReading,
        detecting: Boolean,
        preview: Pair<PrayerType?, Long>,
        status: String?
    ): SalahUiState {
        val tz = TimeZone.getTimeZone(settings.location.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val cacheKey = AstronomyCacheKey(
            year = cal.get(Calendar.YEAR),
            dayOfYear = cal.get(Calendar.DAY_OF_YEAR),
            timeZoneId = settings.location.timeZoneId,
            latitude = settings.location.latitude,
            longitude = settings.location.longitude,
            method = settings.calculationMethod,
            juristicMethod = settings.juristicMethod,
            highLatitudeRule = settings.highLatitudeRule,
            hijriDayOffset = settings.hijriDayOffset
        )

        val astro = cachedAstronomy?.takeIf { it.key == cacheKey } ?: run {
            val today = PrayerTimeCalculator.calculateForDate(
                year = cacheKey.year,
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
                latitude = settings.location.latitude,
                longitude = settings.location.longitude,
                timeZone = tz,
                method = settings.calculationMethod,
                juristicMethod = settings.juristicMethod,
                highLatitudeRule = settings.highLatitudeRule
            )

            val tomorrowCal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrow = PrayerTimeCalculator.calculateForDate(
                year = tomorrowCal.get(Calendar.YEAR),
                month = tomorrowCal.get(Calendar.MONTH) + 1,
                day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
                latitude = settings.location.latitude,
                longitude = settings.location.longitude,
                timeZone = tz,
                method = settings.calculationMethod,
                juristicMethod = settings.juristicMethod,
                highLatitudeRule = settings.highLatitudeRule
            )

            val yesterdayCal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -1)
            }
            val yesterday = PrayerTimeCalculator.calculateForDate(
                year = yesterdayCal.get(Calendar.YEAR),
                month = yesterdayCal.get(Calendar.MONTH) + 1,
                day = yesterdayCal.get(Calendar.DAY_OF_MONTH),
                latitude = settings.location.latitude,
                longitude = settings.location.longitude,
                timeZone = tz,
                method = settings.calculationMethod,
                juristicMethod = settings.juristicMethod,
                highLatitudeRule = settings.highLatitudeRule
            )

            val hijri = HijriCalendarConverter.fromTimestamp(
                timestampMillis = nowMillis,
                timeZone = tz,
                dayOffset = settings.hijriDayOffset
            )
            val qibla = QiblaCalculator.calculate(
                latitude = settings.location.latitude,
                longitude = settings.location.longitude
            )

            CachedAstronomy(
                key = cacheKey,
                yesterdaySchedule = yesterday,
                todaySchedule = today,
                tomorrowSchedule = tomorrow,
                hijriDate = hijri,
                qiblaInfo = qibla
            ).also { cachedAstronomy = it }
        }

        val yesterdaySchedule = astro.yesterdaySchedule
        val todaySchedule = astro.todaySchedule
        val tomorrowSchedule = astro.tomorrowSchedule

        // Compute effective clock (either real clock or simulated Waqt demo preview)
        val previewPrayer = preview.first
        val effectiveMillis = if (previewPrayer != null) {
            val (wStart, wEnd) = when (previewPrayer) {
                PrayerType.FAJR -> todaySchedule.fajrMillis to todaySchedule.sunriseMillis
                PrayerType.SUNRISE -> todaySchedule.sunriseMillis to (todaySchedule.sunriseMillis + 16 * 60_000L)
                PrayerType.DHUHR -> todaySchedule.dhuhrMillis to todaySchedule.asrMillis
                PrayerType.ASR -> todaySchedule.asrMillis to todaySchedule.maghribMillis
                PrayerType.MAGHRIB -> todaySchedule.maghribMillis to todaySchedule.ishaMillis
                PrayerType.ISHA -> todaySchedule.ishaMillis to tomorrowSchedule.fajrMillis
            }
            val duration = (wEnd - wStart).coerceAtLeast(60_000L)
            val previewSec = ((nowMillis / 1000L) - preview.second).coerceAtLeast(0L)
            val elapsedOffset = ((duration * 0.36).toLong() + previewSec * 1000L) % duration
            wStart + elapsedOffset
        } else {
            nowMillis
        }

        // Determine the CURRENT active Waqt and when it ENDS
        val currentPrayer: PrayerType?
        val isDuhaWindow: Boolean
        val waqtStartMillis: Long
        val waqtEndMillis: Long

        when {
            effectiveMillis < todaySchedule.fajrMillis -> {
                currentPrayer = PrayerType.ISHA
                isDuhaWindow = false
                waqtStartMillis = yesterdaySchedule.ishaMillis
                waqtEndMillis = todaySchedule.fajrMillis
            }
            effectiveMillis < todaySchedule.sunriseMillis -> {
                currentPrayer = PrayerType.FAJR
                isDuhaWindow = false
                waqtStartMillis = todaySchedule.fajrMillis
                waqtEndMillis = todaySchedule.sunriseMillis
            }
            effectiveMillis < todaySchedule.dhuhrMillis -> {
                currentPrayer = null
                isDuhaWindow = true
                waqtStartMillis = todaySchedule.sunriseMillis
                waqtEndMillis = todaySchedule.dhuhrMillis
            }
            effectiveMillis < todaySchedule.asrMillis -> {
                currentPrayer = PrayerType.DHUHR
                isDuhaWindow = false
                waqtStartMillis = todaySchedule.dhuhrMillis
                waqtEndMillis = todaySchedule.asrMillis
            }
            effectiveMillis < todaySchedule.maghribMillis -> {
                currentPrayer = PrayerType.ASR
                isDuhaWindow = false
                waqtStartMillis = todaySchedule.asrMillis
                waqtEndMillis = todaySchedule.maghribMillis
            }
            effectiveMillis < todaySchedule.ishaMillis -> {
                currentPrayer = PrayerType.MAGHRIB
                isDuhaWindow = false
                waqtStartMillis = todaySchedule.maghribMillis
                waqtEndMillis = todaySchedule.ishaMillis
            }
            else -> {
                currentPrayer = PrayerType.ISHA
                isDuhaWindow = false
                waqtStartMillis = todaySchedule.ishaMillis
                waqtEndMillis = tomorrowSchedule.fajrMillis
            }
        }

        val totalSpan = (waqtEndMillis - waqtStartMillis).coerceAtLeast(1L)
        val remainingMillis = (waqtEndMillis - effectiveMillis).coerceIn(0L, totalSpan)
        val remainingRatio = (remainingMillis.toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)

        // Build full 6-row schedule with start & end time for each Waqt
        val items = listOf(
            PrayerTimeItem(
                type = PrayerType.FAJR,
                timeMillis = todaySchedule.fajrMillis,
                endTimeMillis = todaySchedule.sunriseMillis,
                isCurrent = currentPrayer == PrayerType.FAJR,
                notificationEnabled = PrayerType.FAJR in settings.enabledNotifications
            ),
            PrayerTimeItem(
                type = PrayerType.SUNRISE,
                timeMillis = todaySchedule.sunriseMillis,
                endTimeMillis = todaySchedule.sunriseMillis + 16 * 60_000L,
                isCurrent = false,
                notificationEnabled = PrayerType.SUNRISE in settings.enabledNotifications
            ),
            PrayerTimeItem(
                type = PrayerType.DHUHR,
                timeMillis = todaySchedule.dhuhrMillis,
                endTimeMillis = todaySchedule.asrMillis,
                isCurrent = currentPrayer == PrayerType.DHUHR,
                notificationEnabled = PrayerType.DHUHR in settings.enabledNotifications
            ),
            PrayerTimeItem(
                type = PrayerType.ASR,
                timeMillis = todaySchedule.asrMillis,
                endTimeMillis = todaySchedule.maghribMillis,
                isCurrent = currentPrayer == PrayerType.ASR,
                notificationEnabled = PrayerType.ASR in settings.enabledNotifications
            ),
            PrayerTimeItem(
                type = PrayerType.MAGHRIB,
                timeMillis = todaySchedule.maghribMillis,
                endTimeMillis = todaySchedule.ishaMillis,
                isCurrent = currentPrayer == PrayerType.MAGHRIB,
                notificationEnabled = PrayerType.MAGHRIB in settings.enabledNotifications
            ),
            PrayerTimeItem(
                type = PrayerType.ISHA,
                timeMillis = todaySchedule.ishaMillis,
                endTimeMillis = tomorrowSchedule.fajrMillis,
                isCurrent = currentPrayer == PrayerType.ISHA,
                notificationEnabled = PrayerType.ISHA in settings.enabledNotifications
            )
        )

        val hijri = astro.hijriDate
        val qibla = astro.qiblaInfo

        return SalahUiState(
            settings = settings,
            nowMillis = nowMillis,
            effectiveTimeMillis = effectiveMillis,
            todaySchedule = todaySchedule,
            hijriDate = hijri,
            prayerItems = items,
            currentPrayer = currentPrayer,
            isDuhaWindow = isDuhaWindow,
            currentWaqtStartMillis = waqtStartMillis,
            currentWaqtEndMillis = waqtEndMillis,
            countdownMillis = remainingMillis,
            remainingRatio = remainingRatio,
            previewWaqtId = previewPrayer,
            qiblaInfo = qibla,
            compassReading = compass,
            isDetectingLocation = detecting,
            statusMessage = status
        )
    }

    fun selectPreviewWaqt(prayer: PrayerType?) {
        if (prayer == PrayerType.SUNRISE) return
        previewState.value = prayer to (System.currentTimeMillis() / 1000L)
    }

    fun setQiblaScreenActive(active: Boolean) {
        isQiblaActive.value = active
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            prefsRepo.updateLocation(city)
        }
    }

    fun detectGpsLocation() {
        viewModelScope.launch {
            isDetectingLocation.value = true
            val result = locationHelper.detectCurrentLocation()
            isDetectingLocation.value = false
            result.onSuccess { detected ->
                prefsRepo.updateLocation(detected)
                val lang = uiState.value.settings.language
                statusMessage.value = AppStrings.gpsUpdatedStatus(
                    cityName = AppStrings.cityName(detected, lang),
                    lang = lang
                )
            }.onFailure {
                val lang = uiState.value.settings.language
                statusMessage.value = AppStrings.gpsUnavailableStatus(lang)
            }
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun updateCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { prefsRepo.updateCalculationMethod(method) }
    }

    fun updateJuristicMethod(method: JuristicMethod) {
        viewModelScope.launch { prefsRepo.updateJuristicMethod(method) }
    }

    fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        viewModelScope.launch { prefsRepo.updateHighLatitudeRule(rule) }
    }

    fun updateHijriOffset(offset: Int) {
        viewModelScope.launch { prefsRepo.updateHijriOffset(offset) }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.updateLanguage(language) }
    }

    fun updateTheme(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.updateTheme(theme) }
    }

    fun updateAdhanSound(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.updateAdhanSound(enabled) }
    }

    fun updateReminderMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepo.updateReminderMinutes(minutes) }
    }

    fun togglePrayerNotification(prayer: PrayerType, enabled: Boolean) {
        viewModelScope.launch { prefsRepo.togglePrayerNotification(prayer, enabled) }
    }

    fun sendTestAdhanNotification() {
        val current = uiState.value
        val lang = current.settings.language
        val city = AppStrings.cityName(current.settings.location, lang)
        val prayerToNotify = current.currentPrayer ?: PrayerType.FAJR
        AdhanNotificationHelper.showAdhanNotification(
            context = getApplication(),
            prayer = prayerToNotify,
            cityName = city,
            language = lang,
            playSound = current.settings.adhanSoundEnabled,
            isReminder = false
        )
    }

}
