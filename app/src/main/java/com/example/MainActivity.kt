package com.example

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.database.ContentObserver
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.ui.components.pureMonochromeColorFilter
import com.example.ui.MainViewModel
import com.example.ui.OnboardingStatus
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.CreateOrEditPlaylistDialog
import com.example.ui.components.DockNavItem
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.OfflineModeTogglePill
import com.example.ui.components.PickSongsForPlaylistDialog
import com.example.ui.components.PixelBottomDock
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.PixelVolumeSideBar
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.performPixelTickHaptic
import com.example.ui.components.pixelAtmosphericBackground
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.PlaylistDetailRoute
import com.example.ui.navigation.PlaylistsRoute
import com.example.ui.navigation.SettingsDetailRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.SettingsSection
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PixelBeatTheme
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.isThemeDark
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var volumeEventTrigger by mutableIntStateOf(0)
    private var lastHardwareVolume by mutableIntStateOf(-1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val state by mainViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = isThemeDark(state.themeMode)

            LaunchedEffect(darkTheme) {
                val style = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            PixelBeatTheme(
                darkTheme = darkTheme,
                pureDark = state.themeMode == AppThemeMode.PURE_DARK,
                customBlackArgb = state.customBlackArgb,
                customWhiteArgb = state.customWhiteArgb
            ) {
                PixelBeatRootApp(
                    viewModel = mainViewModel,
                    isDarkTheme = darkTheme,
                    hardwareVolumeTrigger = volumeEventTrigger
                )
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audioManager != null) {
            when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0)
                    volumeEventTrigger++
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0)
                    volumeEventTrigger++
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_MUTE -> {
                    val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                    val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                    if (current > 0) {
                        lastHardwareVolume = current
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
                    } else {
                        val restore = if (lastHardwareVolume > 0) lastHardwareVolume else (max / 2).coerceAtLeast(1)
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, restore, 0)
                    }
                    volumeEventTrigger++
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}

private data class TopNavItem(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: PixelIconType,
    val unselectedIcon: PixelIconType,
    val tag: String
)

private class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}

private fun rememberLocalizedConfiguration(baseContext: Context, language: AppLanguage): Configuration {
    val locale = Locale.forLanguageTag(language.code)
    return Configuration(baseContext.resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
}

private fun routeOrder(destination: NavDestination?): Int = when {
    destination?.hasRoute<HomeRoute>() == true -> 0
    destination?.hasRoute<LibraryRoute>() == true -> 1
    destination?.hasRoute<PlaylistsRoute>() == true -> 2
    destination?.hasRoute<PlaylistDetailRoute>() == true -> 3
    destination?.hasRoute<SettingsRoute>() == true -> 4
    destination?.hasRoute<SettingsDetailRoute>() == true -> 5
    else -> 0
}

@Composable
fun PixelBeatRootApp(
    viewModel: MainViewModel = viewModel(),
    isDarkTheme: Boolean = false,
    hardwareVolumeTrigger: Int = 0
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = PixelTheme.colors
    val baseContext = LocalContext.current
    val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
    val onBackPressedDispatcherOwner = LocalOnBackPressedDispatcherOwner.current

    val localizedConfig = remember(baseContext, state.language) {
        rememberLocalizedConfiguration(baseContext, state.language)
    }
    val localizedContext = remember(baseContext, localizedConfig) {
        val configContext = baseContext.createConfigurationContext(localizedConfig)
        LocalizedContextWrapper(baseContext, configContext.resources)
    }
    val layoutDir = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val providedValues = remember(
        localizedContext,
        localizedConfig,
        layoutDir,
        state.blurTapEffect,
        activityResultRegistryOwner,
        onBackPressedDispatcherOwner
    ) {
        buildList {
            add(LocalContext provides localizedContext)
            add(LocalConfiguration provides localizedConfig)
            add(LocalLayoutDirection provides layoutDir)
            add(LocalBlurTapEffect provides state.blurTapEffect)
            if (activityResultRegistryOwner != null) {
                add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
            }
            if (onBackPressedDispatcherOwner != null) {
                add(LocalOnBackPressedDispatcherOwner provides onBackPressedDispatcherOwner)
            }
        }.toTypedArray()
    }

    CompositionLocalProvider(*providedValues) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val snackbarHostState = remember { SnackbarHostState() }

        var isFullPlayerOpen by rememberSaveable { mutableStateOf(false) }
        var showCreatePlaylistDialog by remember { mutableStateOf(false) }
        var editingPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
        var pendingInitialTrackForNewPlaylist by remember { mutableStateOf<String?>(null) }
        var trackToAddToPlaylist by remember { mutableStateOf<TrackEntity?>(null) }
        var pickingSongsForPlaylistId by remember { mutableStateOf<Long?>(null) }

        val audioManager = remember(baseContext) {
            baseContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }
        val maxVolume = remember(audioManager) {
            audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        }
        var currentVolume by remember {
            mutableIntStateOf(audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8)
        }
        var lastNonZeroVolume by remember {
            mutableIntStateOf(currentVolume.takeIf { it > 0 } ?: (maxVolume / 2).coerceAtLeast(1))
        }
        var volumeOverlayVisible by remember { mutableStateOf(false) }
        var volumeInteractionTick by remember { mutableIntStateOf(0) }

        fun syncAndShowVolume(showOverlay: Boolean) {
            val vol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: currentVolume
            currentVolume = vol
            if (vol > 0) lastNonZeroVolume = vol
            if (showOverlay) {
                volumeOverlayVisible = true
                volumeInteractionTick++
            }
        }

        fun applyVolumeLevel(newVolume: Int) {
            val clamped = newVolume.coerceIn(0, maxVolume)
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
            currentVolume = clamped
            if (clamped > 0) lastNonZeroVolume = clamped
            volumeOverlayVisible = true
            volumeInteractionTick++
        }

        LaunchedEffect(hardwareVolumeTrigger) {
            if (hardwareVolumeTrigger > 0) {
                syncAndShowVolume(showOverlay = true)
            }
        }

        DisposableEffect(baseContext, audioManager) {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    val latest = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: return
                    if (latest != currentVolume) {
                        currentVolume = latest
                        if (latest > 0) lastNonZeroVolume = latest
                        volumeOverlayVisible = true
                        volumeInteractionTick++
                    }
                }
            }
            baseContext.contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                observer
            )
            onDispose {
                baseContext.contentResolver.unregisterContentObserver(observer)
            }
        }

        val audioPermission = remember {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        }
        var hasAudioPermission by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(
                    baseContext,
                    audioPermission
                ) == PackageManager.PERMISSION_GRANTED
            )
        }
        var requestedAudioOnLaunch by rememberSaveable { mutableStateOf(false) }

        val audioPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasAudioPermission = granted
            if (granted) {
                viewModel.scanDeviceAudioLibrary(silent = false)
            }
        }

        LaunchedEffect(state.onboardingStatus) {
            if (state.onboardingStatus != OnboardingStatus.COMPLETED) return@LaunchedEffect
            val granted = ContextCompat.checkSelfPermission(
                baseContext,
                audioPermission
            ) == PackageManager.PERMISSION_GRANTED
            hasAudioPermission = granted
            if (granted) {
                viewModel.scanDeviceAudioLibrary(silent = true)
            } else if (!requestedAudioOnLaunch) {
                requestedAudioOnLaunch = true
                audioPermissionLauncher.launch(audioPermission)
            }
        }

        val audioPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importAudioUris(uris)
            }
        }

        val folderPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocumentTree()
        ) { treeUri ->
            if (treeUri != null) {
                viewModel.linkWatchedFolder(treeUri)
            }
        }

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            val granted = ContextCompat.checkSelfPermission(
                baseContext,
                audioPermission
            ) == PackageManager.PERMISSION_GRANTED
            if (granted && !hasAudioPermission) {
                hasAudioPermission = true
                viewModel.scanDeviceAudioLibrary(silent = true)
            } else {
                hasAudioPermission = granted
            }
            viewModel.syncWatchedFolders(silent = true)
            syncAndShowVolume(showOverlay = false)
        }

        val currentContext by rememberUpdatedState(LocalContext.current)
        LaunchedEffect(Unit) {
            viewModel.events.collect { event ->
                val message = when {
                    event.formatInt != null -> currentContext.getString(event.resId, event.formatInt)
                    event.formatArg != null -> currentContext.getString(event.resId, event.formatArg)
                    else -> currentContext.getString(event.resId)
                }
                snackbarHostState.showSnackbar(message)
            }
        }

        val topNavItems = remember {
            listOf(
                TopNavItem(HomeRoute, R.string.nav_home, PixelIconType.HOME, PixelIconType.HOME_OUTLINE, "nav_home"),
                TopNavItem(LibraryRoute, R.string.nav_library, PixelIconType.LIBRARY, PixelIconType.LIBRARY_OUTLINE, "nav_library"),
                TopNavItem(PlaylistsRoute, R.string.nav_playlists, PixelIconType.PLAYLISTS, PixelIconType.PLAYLISTS_OUTLINE, "nav_playlists"),
                TopNavItem(SettingsRoute, R.string.nav_settings, PixelIconType.SETTINGS, PixelIconType.SETTINGS_OUTLINE, "nav_settings")
            )
        }

        fun navigateTop(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        AnimatedContent(
            targetState = state.onboardingStatus,
            transitionSpec = {
                (fadeIn(tween(340)) + scaleIn(
                    initialScale = 0.97f,
                    animationSpec = tween(340, easing = FastOutSlowInEasing)
                )).togetherWith(
                    fadeOut(tween(240)) + scaleOut(
                        targetScale = 1.02f,
                        animationSpec = tween(240)
                    )
                )
            },
            label = "root_onboarding_gate"
        ) { onboardingStatus ->
            when (onboardingStatus) {
                OnboardingStatus.LOADING -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pixelAtmosphericBackground()
                    )
                }
                OnboardingStatus.REQUIRED -> {
                    OnboardingScreen(
                        selectedLanguage = state.language,
                        selectedThemeMode = state.themeMode,
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onSelectThemeMode = { viewModel.setThemeMode(it) },
                        onComplete = { viewModel.completeOnboarding() }
                    )
                }
                OnboardingStatus.COMPLETED -> {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pixelAtmosphericBackground()
        ) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = colors.creamSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(width = 2.dp, color = colors.border)
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        topNavItems.forEach { item ->
                            val selected = when (item.route) {
                                is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                is LibraryRoute -> currentDestination?.hasRoute<LibraryRoute>() == true
                                is PlaylistsRoute -> currentDestination?.hasRoute<PlaylistsRoute>() == true ||
                                    currentDestination?.hasRoute<PlaylistDetailRoute>() == true
                                is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true ||
                                    currentDestination?.hasRoute<SettingsDetailRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    val railTint = when {
                                        colors.isPureDark && selected -> colors.onAccent
                                        colors.isPureDark -> colors.ink
                                        selected && colors.isDark -> colors.cyan
                                        selected -> colors.ink
                                        else -> colors.mutedText
                                    }
                                    PixelIcon(
                                        type = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                        tint = railTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = when {
                                        colors.isPureDark -> colors.onAccent
                                        colors.isDark -> colors.cyan
                                        else -> colors.ink
                                    },
                                    selectedTextColor = colors.ink,
                                    indicatorColor = colors.cyanLight,
                                    unselectedIconColor = colors.mutedText,
                                    unselectedTextColor = colors.mutedText
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        PixelTopHeader(
                            offlineModeOnly = state.offlineModeOnly,
                            isDarkTheme = isDarkTheme,
                            hasActiveTrack = state.currentTrack != null,
                            isPlaying = state.playback.isPlaying,
                            onToggleTheme = { viewModel.toggleQuickDarkMode(isDarkTheme) },
                            onToggleOfflineMode = { viewModel.toggleOfflineMode() }
                        )
                    },
                    bottomBar = {
                        if (useNavigationRail) {
                            state.currentTrack?.let { activeTrack ->
                                MiniPlayerBar(
                                    track = activeTrack,
                                    playback = state.playback,
                                    onExpand = { isFullPlayerOpen = true },
                                    onTogglePlayPause = { viewModel.togglePlayPause() },
                                    onSkipNext = { viewModel.skipNext() },
                                    onSkipPrevious = { viewModel.skipPrevious() },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                )
                            }
                        } else {
                            val dockItems = topNavItems.map { item ->
                                val selected = when (item.route) {
                                    is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                    is LibraryRoute -> currentDestination?.hasRoute<LibraryRoute>() == true
                                    is PlaylistsRoute -> currentDestination?.hasRoute<PlaylistsRoute>() == true ||
                                        currentDestination?.hasRoute<PlaylistDetailRoute>() == true
                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true ||
                                        currentDestination?.hasRoute<SettingsDetailRoute>() == true
                                    else -> false
                                }
                                DockNavItem(
                                    id = item.tag,
                                    label = stringResource(item.labelRes),
                                    selected = selected,
                                    selectedIcon = item.selectedIcon,
                                    unselectedIcon = item.unselectedIcon,
                                    testTag = item.tag,
                                    onClick = { navigateTop(item.route) }
                                )
                            }
                            PixelBottomDock(
                                navItems = dockItems,
                                currentTrack = state.currentTrack,
                                playback = state.playback,
                                onExpandPlayer = { isFullPlayerOpen = true },
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onSkipNext = { viewModel.skipNext() },
                                onSkipPrevious = { viewModel.skipPrevious() }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val dirFactor = if (layoutDir == LayoutDirection.Rtl) -1 else 1
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            enterTransition = {
                                val fromIdx = routeOrder(initialState.destination)
                                val toIdx = routeOrder(targetState.destination)
                                val forward = toIdx >= fromIdx
                                val sign = if (forward) dirFactor else -dirFactor
                                slideInHorizontally(
                                    animationSpec = tween(250, easing = FastOutSlowInEasing),
                                    initialOffsetX = { (it * 0.22f * sign).toInt() }
                                ) + fadeIn(tween(220)) + scaleIn(
                                    initialScale = 0.97f,
                                    animationSpec = tween(250, easing = FastOutSlowInEasing)
                                )
                            },
                            exitTransition = {
                                val fromIdx = routeOrder(initialState.destination)
                                val toIdx = routeOrder(targetState.destination)
                                val forward = toIdx >= fromIdx
                                val sign = if (forward) -dirFactor else dirFactor
                                slideOutHorizontally(
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    targetOffsetX = { (it * 0.16f * sign).toInt() }
                                ) + fadeOut(tween(180)) + scaleOut(
                                    targetScale = 0.98f,
                                    animationSpec = tween(220)
                                )
                            },
                            popEnterTransition = {
                                val sign = -dirFactor
                                slideInHorizontally(
                                    animationSpec = tween(250, easing = FastOutSlowInEasing),
                                    initialOffsetX = { (it * 0.22f * sign).toInt() }
                                ) + fadeIn(tween(220))
                            },
                            popExitTransition = {
                                val sign = dirFactor
                                slideOutHorizontally(
                                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                                    targetOffsetX = { (it * 0.22f * sign).toInt() }
                                ) + fadeOut(tween(180))
                            },
                            modifier = Modifier
                                .widthIn(max = 900.dp)
                                .fillMaxSize()
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    state = state,
                                    onPlayTrack = { track, list ->
                                        viewModel.playTrackFromList(track, list)
                                    },
                                    onPlayAll = {
                                        state.visibleTracks.firstOrNull()?.let { first ->
                                            viewModel.playTrackFromList(first, state.visibleTracks)
                                        }
                                    },
                                    onShufflePlay = {
                                        viewModel.playAllShuffled()
                                    },
                                    onTogglePlayPause = {
                                        viewModel.togglePlayPause()
                                    },
                                    onImportAudio = {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    },
                                    onOpenPlaylist = { playlistId ->
                                        navController.navigate(PlaylistDetailRoute(playlistId))
                                    },
                                    onOpenLibraryFilter = { filter ->
                                        viewModel.updateLibraryFilter(filter)
                                        navigateTop(LibraryRoute)
                                    },
                                    onOpenPlaylistsTab = {
                                        navigateTop(PlaylistsRoute)
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    onToggleOffline = { viewModel.toggleTrackOffline(it) },
                                    onAddToPlaylist = { trackToAddToPlaylist = it }
                                )
                            }

                            composable<LibraryRoute> {
                                LibraryScreen(
                                    state = state,
                                    onSearchChange = { viewModel.updateSearchQuery(it) },
                                    onFilterChange = { viewModel.updateLibraryFilter(it) },
                                    onImportAudio = {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    },
                                    onLinkFolder = {
                                        folderPickerLauncher.launch(null)
                                    },
                                    onSyncFoldersNow = {
                                        viewModel.syncWatchedFolders(silent = false)
                                    },
                                    onPlayTrack = { track, list ->
                                        viewModel.playTrackFromList(track, list)
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    onToggleOffline = { viewModel.toggleTrackOffline(it) },
                                    onAddToPlaylist = { trackToAddToPlaylist = it },
                                    onDeleteTrack = { viewModel.deleteImportedTrack(it.id) }
                                )
                            }

                            composable<PlaylistsRoute> {
                                PlaylistsScreen(
                                    state = state,
                                    onCreatePlaylistClick = {
                                        pendingInitialTrackForNewPlaylist = null
                                        showCreatePlaylistDialog = true
                                    },
                                    onOpenPlaylist = { playlistId ->
                                        navController.navigate(PlaylistDetailRoute(playlistId))
                                    },
                                    onPlayPlaylist = { playlist ->
                                        viewModel.playPlaylist(playlist, shuffle = false)
                                    }
                                )
                            }

                            composable<PlaylistDetailRoute> { entry ->
                                val route = entry.toRoute<PlaylistDetailRoute>()
                                val selectedPlaylist = state.playlists.firstOrNull {
                                    it.playlist.id == route.playlistId
                                }
                                PlaylistDetailScreen(
                                    playlistWithTracks = selectedPlaylist,
                                    currentTrackId = state.currentTrack?.id,
                                    isPlaying = state.playback.isPlaying,
                                    offlineModeOnly = state.offlineModeOnly,
                                    onBack = { navController.popBackStack() },
                                    onEditPlaylist = {
                                        editingPlaylist = selectedPlaylist?.playlist
                                    },
                                    onDeletePlaylist = {
                                        viewModel.deletePlaylist(route.playlistId)
                                        navController.popBackStack()
                                    },
                                    onPlayAll = { shuffle ->
                                        selectedPlaylist?.let { viewModel.playPlaylist(it, shuffle) }
                                    },
                                    onAddSongsClick = {
                                        pickingSongsForPlaylistId = route.playlistId
                                    },
                                    onSavePlaylistOffline = {
                                        viewModel.savePlaylistOffline(route.playlistId)
                                    },
                                    onPlayTrack = { track, list ->
                                        viewModel.playTrackFromList(track, list)
                                    },
                                    onMoveTrack = { fromIdx, toIdx ->
                                        viewModel.moveTrackInPlaylist(route.playlistId, fromIdx, toIdx)
                                    },
                                    onRemoveTrack = { trackId ->
                                        viewModel.removeTrackFromPlaylist(route.playlistId, trackId)
                                    }
                                )
                            }

                            composable<SettingsRoute> {
                                SettingsScreen(
                                    state = state,
                                    hasAudioPermission = hasAudioPermission,
                                    onOpenSection = { section ->
                                        navController.navigate(SettingsDetailRoute(section.name))
                                    }
                                )
                            }

                            composable<SettingsDetailRoute> { entry ->
                                val route = entry.toRoute<SettingsDetailRoute>()
                                SettingsDetailScreen(
                                    section = SettingsSection.fromKey(route.sectionKey),
                                    state = state,
                                    hasAudioPermission = hasAudioPermission,
                                    onBack = { navController.popBackStack() },
                                    onRequestAudioPermission = {
                                        audioPermissionLauncher.launch(audioPermission)
                                    },
                                    onScanDeviceAudio = {
                                        viewModel.scanDeviceAudioLibrary(silent = false)
                                    },
                                    onSelectThemeMode = { viewModel.setThemeMode(it) },
                                    onSetCustomBlackArgb = { viewModel.setCustomBlackArgb(it) },
                                    onSetCustomWhiteArgb = { viewModel.setCustomWhiteArgb(it) },
                                    onResetCustomColors = { viewModel.resetCustomBlackAndWhite() },
                                    onSelectLanguage = { viewModel.setLanguage(it) },
                                    onToggleOfflineMode = { viewModel.toggleOfflineMode() },
                                    onToggleAutoSaveOffline = { viewModel.setAutoSaveOffline(it) },
                                    onToggleAutoSyncFolders = { viewModel.setAutoSyncFolders(it) },
                                    onToggleBlurTapEffect = { viewModel.setBlurTapEffect(it) },
                                    onLinkFolder = { folderPickerLauncher.launch(null) },
                                    onSyncFoldersNow = { viewModel.syncWatchedFolders(silent = false) },
                                    onRemoveFolder = { viewModel.removeWatchedFolder(it) },
                                    onClearOfflineCache = { viewModel.clearOfflineCache() }
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isFullPlayerOpen && state.currentTrack != null,
                enter = slideInVertically(
                    animationSpec = androidx.compose.animation.core.spring(
                        dampingRatio = 0.84f,
                        stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                    ),
                    initialOffsetY = { it }
                ) + fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.96f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    targetOffsetY = { it }
                ) + fadeOut(tween(180))
            ) {
                state.currentTrack?.let { activeTrack ->
                    FullPlayerScreen(
                        track = activeTrack,
                        queueTracks = state.queueTracks,
                        playback = state.playback,
                        audioFx = state.audioFx,
                        onClose = { isFullPlayerOpen = false },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onSkipNext = { viewModel.skipNext() },
                        onSkipPrevious = { viewModel.skipPrevious() },
                        onSeekTo = { viewModel.seekTo(it) },
                        onSeekByDelta = { viewModel.seekByDelta(it) },
                        onToggleShuffle = { viewModel.toggleShuffle() },
                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                        onToggleFavorite = { viewModel.toggleFavorite(activeTrack.id) },
                        onToggleOffline = { viewModel.toggleTrackOffline(activeTrack) },
                        onStartSleepTimer = { viewModel.startSleepTimer(it) },
                        onCancelSleepTimer = { viewModel.cancelSleepTimer() },
                        onPlayQueueItem = { viewModel.playQueueItem(it) },
                        onToggleFxEnabled = { viewModel.setAudioFxEnabled(it) },
                        onSelectPreset = { viewModel.selectAudioPreset(it) },
                        onUpdateBand = { idx, level -> viewModel.updateAudioBand(idx, level) },
                        onUpdateBassBoost = { viewModel.updateBassBoost(it) },
                        onSetSpeedAndPitch = { spd, ptch -> viewModel.setPlaybackSpeedAndPitch(spd, ptch) },
                        onResetFx = { viewModel.resetAudioFx() }
                    )
                }
            }

            PixelVolumeSideBar(
                visible = volumeOverlayVisible,
                currentVolume = currentVolume,
                maxVolume = maxVolume,
                interactionKey = volumeInteractionTick,
                onSetVolume = { applyVolumeLevel(it) },
                onStepUp = { applyVolumeLevel(currentVolume + 1) },
                onStepDown = { applyVolumeLevel(currentVolume - 1) },
                onToggleMute = {
                    if (currentVolume > 0) {
                        applyVolumeLevel(0)
                    } else {
                        applyVolumeLevel(lastNonZeroVolume)
                    }
                },
                onDismiss = { volumeOverlayVisible = false }
            )
        }
                }
            }
        }

        if (showCreatePlaylistDialog || editingPlaylist != null) {
            CreateOrEditPlaylistDialog(
                existing = editingPlaylist,
                onDismiss = {
                    showCreatePlaylistDialog = false
                    editingPlaylist = null
                    pendingInitialTrackForNewPlaylist = null
                },
                onConfirm = { name, desc, iconIdx, colorIdx ->
                    val existing = editingPlaylist
                    if (existing != null) {
                        viewModel.updatePlaylist(
                            existing.copy(
                                name = name,
                                description = desc,
                                pixelIconIndex = iconIdx,
                                colorIndex = colorIdx
                            )
                        )
                    } else {
                        viewModel.createPlaylist(
                            name = name,
                            description = desc,
                            iconIndex = iconIdx,
                            colorIndex = colorIdx,
                            initialTrackId = pendingInitialTrackForNewPlaylist
                        )
                    }
                    showCreatePlaylistDialog = false
                    editingPlaylist = null
                    pendingInitialTrackForNewPlaylist = null
                }
            )
        }

        trackToAddToPlaylist?.let { targetTrack ->
            AddToPlaylistDialog(
                track = targetTrack,
                playlists = state.playlists,
                onDismiss = { trackToAddToPlaylist = null },
                onSelectPlaylist = { playlist ->
                    viewModel.addTrackToPlaylist(playlist, targetTrack.id)
                    trackToAddToPlaylist = null
                },
                onCreateNewWithTrack = {
                    pendingInitialTrackForNewPlaylist = targetTrack.id
                    trackToAddToPlaylist = null
                    showCreatePlaylistDialog = true
                }
            )
        }

        pickingSongsForPlaylistId?.let { targetPlaylistId ->
            val targetPlaylist = state.playlists.firstOrNull { it.playlist.id == targetPlaylistId }
            if (targetPlaylist != null) {
                PickSongsForPlaylistDialog(
                    allTracks = state.allTracks,
                    existingTrackIds = targetPlaylist.tracks.map { it.id }.toSet(),
                    onDismiss = { pickingSongsForPlaylistId = null },
                    onToggleTrackInPlaylist = { track, currentlyIn ->
                        if (currentlyIn) {
                            viewModel.removeTrackFromPlaylist(targetPlaylistId, track.id)
                        } else {
                            viewModel.addTrackToPlaylist(targetPlaylist, track.id)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PixelTopHeader(
    offlineModeOnly: Boolean,
    isDarkTheme: Boolean,
    hasActiveTrack: Boolean,
    isPlaying: Boolean,
    onToggleTheme: () -> Unit,
    onToggleOfflineMode: () -> Unit
) {
    val colors = PixelTheme.colors
    val headerShape = RoundedCornerShape(16.dp)
    val shadowOffset = 3.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = if (colors.isPureDark) {
                        listOf(colors.skyBg, colors.skyBg, Color.Transparent)
                    } else {
                        listOf(
                            colors.skyBgGlow,
                            colors.skyBg.copy(alpha = 0.9f),
                            Color.Transparent
                        )
                    }
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .clip(headerShape)
                    .background(colors.shadow)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(headerShape)
                    .background(colors.creamSurface)
                    .border(2.dp, colors.border, headerShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pixelbeat_fg_1796560329093),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.8.dp, colors.border, RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                    AnimatedVisibility(visible = hasActiveTrack) {
                        PixelEqualizerBars(
                            isPlaying = isPlaying,
                            barCount = 4,
                            useLiveAudio = true,
                            modifier = Modifier
                                .width(20.dp)
                                .height(16.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val view = androidx.compose.ui.platform.LocalView.current
                    val themeRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.88f)
                    val toggleBg = when {
                        colors.isPureDark -> colors.ink
                        isDarkTheme -> colors.cyanLight
                        else -> colors.folderSurface
                    }
                    val toggleIconTint = when {
                        colors.isPureDark -> colors.onAccent
                        isDarkTheme -> colors.yellow
                        else -> colors.ink
                    }
                    val blurTap = LocalBlurTapEffect.current
                    Box(
                        modifier = Modifier
                            .testTag("quick_theme_toggle")
                            .pixelTapGlow(themeRecoil.pressDepth, blurTap, cornerRadius = 12.dp)
                            .graphicsLayer {
                                scaleX = themeRecoil.scale
                                scaleY = themeRecoil.scale
                            }
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(toggleBg)
                            .border(
                                width = 1.8.dp,
                                color = if (isDarkTheme && !colors.isPureDark) colors.cyan else colors.border,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(
                                interactionSource = themeRecoil.interactionSource,
                                indication = ripple(),
                                onClick = {
                                    view.performPixelTickHaptic()
                                    onToggleTheme()
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = isDarkTheme,
                            transitionSpec = {
                                (scaleIn(animationSpec = tween(170), initialScale = 0.65f) + fadeIn(tween(150)))
                                    .togetherWith(scaleOut(animationSpec = tween(110), targetScale = 0.65f) + fadeOut(tween(100)))
                            },
                            label = "header_theme_icon"
                        ) { dark ->
                            PixelIcon(
                                type = if (dark) PixelIconType.SUN else PixelIconType.MOON,
                                contentDescription = stringResource(R.string.cd_toggle_theme),
                                tint = toggleIconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    OfflineModeTogglePill(
                        offlineModeOnly = offlineModeOnly,
                        onToggle = onToggleOfflineMode
                    )
                }
            }
        }
    }
}
