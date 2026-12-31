package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.UserPreferencesRepository
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.screens.CityPickerSheet
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AwqatTheme
import com.example.ui.theme.resolveAwqatThemeColors
import com.example.ui.viewmodel.SalahViewModel

enum class AppTab(
    @param:DrawableRes val selectedIconRes: Int,
    @param:DrawableRes val unselectedIconRes: Int,
    val testTag: String
) {
    PRAYER_TIMES(R.drawable.ic_access_time_filled, R.drawable.ic_access_time_outlined, "nav_prayers"),
    QIBLA(R.drawable.ic_explore_filled, R.drawable.ic_explore_outlined, "nav_qibla"),
    SETTINGS(R.drawable.ic_settings_filled, R.drawable.ic_settings_outlined, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefsRepo = UserPreferencesRepository(applicationContext)
        val initialTheme = prefsRepo.readCachedThemeSync()
        if (prefsRepo.readCachedKeepScreenOnSync()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val (_, initialPalette) = resolveAwqatThemeColors(initialTheme, systemDark)
        window.setBackgroundDrawable(ColorDrawable(initialPalette.outerBg.toArgb()))
        enableEdgeToEdge(
            statusBarStyle = if (initialPalette.isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            },
            navigationBarStyle = if (initialPalette.isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            }
        )
        setContent {
            AwqatApp()
        }
    }
}

@Composable
fun AwqatApp(
    viewModel: SalahViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lang = state.settings.language

    var currentTab by rememberSaveable { mutableStateOf(AppTab.PRAYER_TIMES) }
    var showCityPicker by rememberSaveable { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.detectGpsLocation()
        }
    }

    val requestGpsDetect = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.detectGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(currentTab) {
        viewModel.setQiblaScreenActive(currentTab == AppTab.QIBLA)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_RESUME -> viewModel.onReturnedFromInstallPermission()
                Lifecycle.Event.ON_STOP -> viewModel.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(enabled = currentTab != AppTab.PRAYER_TIMES) {
        currentTab = AppTab.PRAYER_TIMES
    }

    AwqatTheme(themePreference = state.settings.themePreference) {
        val palette = com.example.ui.theme.LocalAwqatColors.current
        val view = LocalView.current
        if (!view.isInEditMode) {
            SideEffect {
                val window = (view.context as? ComponentActivity)?.window
                if (window != null) {
                    window.setBackgroundDrawable(ColorDrawable(palette.outerBg.toArgb()))
                    if (state.settings.keepScreenOn) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !palette.isDark
                    insetsController.isAppearanceLightNavigationBars = !palette.isDark
                }
            }
        }
        CompositionLocalProvider(
            LocalLayoutDirection provides if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.outerBg)
                .then(
                    if (palette.isDark) {
                        Modifier.drawWithCache {
                            val topLeftCenter = androidx.compose.ui.geometry.Offset(size.width * 0.20f, size.height * 0.15f)
                            val topLeftRadius = (size.maxDimension * 0.42f).coerceAtLeast(1f)
                            val topLeftBrush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    palette.radialAccent1.copy(alpha = 0.08f),
                                    androidx.compose.ui.graphics.Color.Transparent
                                ),
                                center = topLeftCenter,
                                radius = topLeftRadius
                            )

                            val bottomRightCenter = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.85f)
                            val bottomRightRadius = (size.maxDimension * 0.48f).coerceAtLeast(1f)
                            val bottomRightBrush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    palette.radialAccent2.copy(alpha = 0.25f),
                                    androidx.compose.ui.graphics.Color.Transparent
                                ),
                                center = bottomRightCenter,
                                radius = bottomRightRadius
                            )

                            val topCenter = androidx.compose.ui.geometry.Offset(size.width * 0.50f, 0f)
                            val topRadius = (size.width * 0.70f).coerceAtLeast(1f)
                            val topBrush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    palette.radialTopGlow.copy(alpha = 0.16f),
                                    androidx.compose.ui.graphics.Color.Transparent
                                ),
                                center = topCenter,
                                radius = topRadius
                            )
                            val shellTint = palette.shellBg.copy(alpha = 0.55f)

                            onDrawBehind {
                                drawRect(color = palette.outerBg)
                                drawCircle(brush = topLeftBrush, radius = topLeftRadius, center = topLeftCenter)
                                drawCircle(brush = bottomRightBrush, radius = bottomRightRadius, center = bottomRightCenter)
                                drawRect(color = shellTint)
                                drawCircle(brush = topBrush, radius = topRadius, center = topCenter)
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = palette.cardDeepBg
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val title = when (tab) {
                                    AppTab.PRAYER_TIMES -> AppStrings.navPrayerTimes(lang)
                                    AppTab.QIBLA -> AppStrings.navQibla(lang)
                                    AppTab.SETTINGS -> AppStrings.navSettings(lang)
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            painter = painterResource(
                                                id = if (selected) tab.selectedIconRes else tab.unselectedIconRes
                                            ),
                                            contentDescription = title
                                        )
                                    },
                                    label = { Text(title, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = palette.cardDeepBg
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val title = when (tab) {
                                    AppTab.PRAYER_TIMES -> AppStrings.navPrayerTimes(lang)
                                    AppTab.QIBLA -> AppStrings.navQibla(lang)
                                    AppTab.SETTINGS -> AppStrings.navSettings(lang)
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            painter = painterResource(
                                                id = if (selected) tab.selectedIconRes else tab.unselectedIconRes
                                            ),
                                            contentDescription = title
                                        )
                                    },
                                    label = { Text(title) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.PRAYER_TIMES -> PrayerTimesScreen(
                                    state = state,
                                    hasNotificationPermission = hasNotificationPermission,
                                    onRequestNotificationPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermissionLauncher.launch(
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        }
                                    },
                                    onOpenCityPicker = { showCityPicker = true },
                                    onSelectPreviewWaqt = viewModel::selectPreviewWaqt
                                )

                                AppTab.QIBLA -> QiblaCompassScreen(
                                    state = state,
                                    onOpenCityPicker = { showCityPicker = true }
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    updateState = updateState,
                                    onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
                                    onOpenUpdateDialog = viewModel::openUpdateDialog,
                                    onOpenCityPicker = { showCityPicker = true },
                                    onDetectGps = requestGpsDetect,
                                    onSelectLanguage = viewModel::updateLanguage,
                                    onSelectTheme = viewModel::updateTheme,
                                    onToggleKeepScreenOn = viewModel::updateKeepScreenOn,
                                    onSelectCalculationMethod = viewModel::updateCalculationMethod,
                                    onSelectJuristicMethod = viewModel::updateJuristicMethod,
                                    onUpdateHijriOffset = viewModel::updateHijriOffset,
                                    onToggleAdhanSound = viewModel::updateAdhanSound,
                                    onTogglePrayerNotification = viewModel::togglePrayerNotification,
                                    onSelectReminderMinutes = viewModel::updateReminderMinutes,
                                    onTestAdhanNotification = {
                                        if (!hasNotificationPermission &&
                                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                        ) {
                                            notificationPermissionLauncher.launch(
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        } else {
                                            viewModel.sendTestAdhanNotification()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

            if (showCityPicker) {
                CityPickerSheet(
                    lang = lang,
                    currentCity = state.settings.location,
                    isDetectingGps = state.isDetectingLocation,
                    onDetectGps = requestGpsDetect,
                    onSelectCity = viewModel::selectCity,
                    onDismiss = { showCityPicker = false }
                )
            }

            if (updateState.showDialog && updateState.availableRelease != null) {
                UpdateAvailableDialog(
                    updateState = updateState,
                    lang = lang,
                    onStartDownloadOrInstall = viewModel::startUpdateDownload,
                    onOpenSettingsForPermission = viewModel::openUnknownSourcesSettings,
                    onOpenInBrowser = viewModel::openReleaseInBrowser,
                    onDismiss = viewModel::dismissUpdateDialog
                )
            }
        }
    }
}
