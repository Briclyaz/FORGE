package com.example.forge

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.model.WeightUnit
import com.example.forge.service.RestTimerState
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.UpdateUiState
import com.example.forge.ui.components.MotionSpecs
import com.example.forge.ui.components.RestTimerFloatingPanel
import com.example.forge.ui.components.SplashOverlay
import com.example.forge.ui.components.UpdateDialog
import com.example.forge.ui.components.pressBounce
import com.example.forge.ui.screens.ProgramsAndCatalogScreen
import com.example.forge.ui.screens.ProgressScreen
import com.example.forge.ui.screens.SettingsScreen
import com.example.forge.ui.screens.ToolsScreen
import com.example.forge.ui.screens.WorkoutScreen
import com.example.forge.ui.theme.ForgeTheme
import kotlinx.coroutines.flow.StateFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableHighRefreshRate()
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            ForgeRoot(vm)
        }
    }

    /**
     * Requests the highest available display refresh rate (90 / 120 / 144 Hz+)
     * at the current physical resolution for ultra-fluid Compose animations.
     */
    private fun enableHighRefreshRate() {
        runCatching {
            val activeDisplay = display ?: return
            val currentMode = activeDisplay.mode
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
            if (bestMode != null) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = bestMode.modeId
                    preferredRefreshRate = bestMode.refreshRate
                }
            }
        }
    }
}

private data class NavTabItem(val label: String, val icon: ImageVector, val headerTitle: String)

@Composable
private fun ForgeRoot(vm: AppViewModel) {
    val prefs by vm.preferences.collectAsState()
    val gymProfiles by vm.gymProfiles.collectAsState()
    val activeGymProfile by vm.activeGymProfile.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val programs by vm.programs.collectAsState()
    val activeProgram by vm.activeProgram.collectAsState()
    val activeSession by vm.activeSession.collectAsState()
    val completedSessions by vm.completedSessions.collectAsState()
    val trackerDays by vm.trackerDays.collectAsState()
    val bodyMeasurements by vm.bodyMeasurements.collectAsState()
    val progressPhotos by vm.progressPhotos.collectAsState()
    val mealPresets by vm.mealPresets.collectAsState()
    val previousSetsCache by vm.previousSetsCache.collectAsState()
    val finishSummary by vm.finishSummary.collectAsState()
    val showPlanWizard by vm.showPlanWizard.collectAsState()
    val updateState by vm.updateState.collectAsState()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val keepAwake = prefs.keepScreenOnDuringWorkout && activeSession != null
    DisposableEffect(context, keepAwake) {
        val window = (context as? Activity)?.window
        if (keepAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(Unit) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    ForgeTheme(
        themeMode = prefs.themeMode,
        accentOption = prefs.accentOption,
        language = prefs.language
    ) {
        val p = ForgeTheme.palette
        val s = ForgeTheme.strings
        var showSplash by rememberSaveable { mutableStateOf(true) }

        Box(modifier = Modifier.fillMaxSize()) {
            var currentTab by rememberSaveable { mutableIntStateOf(0) }
            val navItems = remember(s) {
                listOf(
                    NavTabItem(s.nav.tabWorkout, Icons.Rounded.FitnessCenter, s.nav.titleWorkout),
                    NavTabItem(s.nav.tabBase, Icons.AutoMirrored.Rounded.ListAlt, s.nav.titleBase),
                    NavTabItem(s.nav.tabProgress, Icons.Rounded.Analytics, s.nav.titleProgress),
                    NavTabItem(s.nav.tabTools, Icons.Rounded.Calculate, s.nav.titleTools),
                    NavTabItem(s.nav.tabSettings, Icons.Rounded.Settings, s.nav.titleSettings)
                )
            }

            Scaffold(
                    containerColor = p.bg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = 86.dp)
                        )
                    },
                    topBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(p.bg)
                                .statusBarsPadding()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = navItems[currentTab].headerTitle,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.4).sp,
                                        color = p.ink
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(p.accentSoft)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = prefs.intensityMetric.name,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.accent
                                        )
                                    }
                                }
                                Text(
                                    text = activeGymProfile?.let {
                                        val barStr = BarbellPlateSolver.formatWeightShort(
                                            WeightUnitConverter.displayBarbell(it.barbellWeightKg, prefs.weightUnit)
                                        )
                                        val barShort = s.nav.barWeightShort(barStr).let { raw ->
                                            if (prefs.weightUnit == WeightUnit.LB) raw.replace(s.common.kg, s.weightUnitShort(prefs.weightUnit)) else raw
                                        }
                                        "${s.gymProfileName(it)} · $barShort"
                                    } ?: s.nav.noGymSelected,
                                    fontSize = 12.sp,
                                    color = p.ink2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            TopTimerTriggerPill(
                                timerFlow = vm.restTimer,
                                onClick = { vm.toggleTimerPanel() }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(MotionSpecs.fluidTween(200)) + scaleIn(
                                    initialScale = 0.985f,
                                    animationSpec = MotionSpecs.fluidTween(200)
                                )) togetherWith fadeOut(MotionSpecs.fluidTween(150))
                            },
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                                0 -> WorkoutScreen(
                                    vm = vm,
                                    activeSession = activeSession,
                                    activeProgram = activeProgram,
                                    completedSessions = completedSessions,
                                    allExercises = exercises,
                                    previousSetsCache = previousSetsCache,
                                    prefs = prefs,
                                    finishSummary = finishSummary,
                                    showWizard = !prefs.onboardingCompleted || showPlanWizard,
                                    onOpenProgramsTab = { currentTab = 1 }
                                )
                                1 -> ProgramsAndCatalogScreen(
                                    vm = vm,
                                    programs = programs,
                                    exercises = exercises,
                                    completedSessions = completedSessions
                                )
                                2 -> ProgressScreen(
                                    vm = vm,
                                    activeProgram = activeProgram,
                                    completedSessions = completedSessions,
                                    exercises = exercises,
                                    trackerDays = trackerDays,
                                    measurements = bodyMeasurements,
                                    progressPhotos = progressPhotos,
                                    mealPresets = mealPresets,
                                    prefs = prefs,
                                    onOpenWorkoutTab = { currentTab = 0 }
                                )
                                3 -> ToolsScreen(
                                    vm = vm,
                                    gymProfiles = gymProfiles,
                                    activeGymProfile = activeGymProfile,
                                    exercises = exercises,
                                    prefs = prefs
                                )
                                else -> SettingsScreen(
                                    vm = vm,
                                    gymProfiles = gymProfiles,
                                    prefs = prefs
                                )
                            }
                        }

                        // Bottom Floating Stack: Live Activity Timer Pill + Floating Pill Navigation Dock
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FloatingTimerOverlayContainer(
                                timerFlow = vm.restTimer,
                                onToggleRun = { vm.toggleTimerRun(context) },
                                onAdjust = { vm.adjustTimer(context, it) },
                                onPreset = { vm.startRestTimer(context, it, s.timer.defaultRestLabel) },
                                onReset = { vm.resetTimer(context) },
                                onClose = { vm.toggleTimerPanel(false) }
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(26.dp),
                                color = p.surface,
                                border = BorderStroke(
                                    0.8.dp,
                                    Brush.verticalGradient(listOf(p.specularTop, p.lineStrong))
                                ),
                                shadowElevation = 16.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(62.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    navItems.forEachIndexed { idx, item ->
                                        val selected = idx == currentTab
                                        val interactionSource = remember { MutableInteractionSource() }
                                        val tabBg by animateColorAsState(
                                            targetValue = if (selected) p.accentSoft else Color.Transparent,
                                            animationSpec = MotionSpecs.fluidTween(200),
                                            label = "tab_bg"
                                        )
                                        val tabFg by animateColorAsState(
                                            targetValue = if (selected) p.accent else p.ink3,
                                            animationSpec = MotionSpecs.fluidTween(200),
                                            label = "tab_fg"
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .pressBounce(interactionSource, pressedScale = 0.94f)
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(tabBg)
                                                .clickable(
                                                    interactionSource = interactionSource,
                                                    indication = null
                                                ) { currentTab = idx },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.label,
                                                tint = tabFg,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = item.label,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = tabFg,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            SplashOverlay(
                visible = showSplash,
                accentColor = p.accent,
                bgColor = p.bg,
                onFinished = { showSplash = false }
            )

            val shouldShowUpdateDialog = !showSplash && (
                (prefs.onboardingCompleted && !showPlanWizard) ||
                    updateState is UpdateUiState.Downloading ||
                    updateState is UpdateUiState.ReadyToInstall
                )
            if (shouldShowUpdateDialog) {
                UpdateDialog(
                    state = updateState,
                    onStartDownload = { vm.startUpdateDownload(it) },
                    onCancelDownload = { vm.cancelUpdateDownload() },
                    onInstallReady = { vm.tryInstallReadyApk() },
                    onDismissLater = { vm.dismissUpdatePrompt() },
                    onSkipVersion = { vm.skipUpdateVersion(it) }
                )
            }
        }
    }
}

@Composable
private fun TopTimerTriggerPill(
    timerFlow: StateFlow<RestTimerState>,
    onClick: () -> Unit
) {
    val p = ForgeTheme.palette
    val restTimer by timerFlow.collectAsState()
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (restTimer.isRunning) p.accentSoft else p.surfaceElevated,
        animationSpec = MotionSpecs.fluidTween(200),
        label = "timer_pill_bg"
    )
    val border by animateColorAsState(
        targetValue = if (restTimer.isRunning) p.accent else p.lineStrong,
        animationSpec = MotionSpecs.fluidTween(200),
        label = "timer_pill_border"
    )

    Row(
        modifier = Modifier
            .height(38.dp)
            .pressBounce(interactionSource, pressedScale = 0.94f)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(0.9.dp, border, RoundedCornerShape(14.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = ForgeTheme.strings.nav.timerLabel,
            tint = if (restTimer.isRunning) p.accent else p.ink2,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = if (restTimer.isRunning) restTimer.formatted else ForgeTheme.strings.nav.timerLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (restTimer.isRunning) p.accent else p.ink,
            style = ForgeTheme.tabular
        )
    }
}

@Composable
private fun FloatingTimerOverlayContainer(
    timerFlow: StateFlow<RestTimerState>,
    onToggleRun: () -> Unit,
    onAdjust: (Int) -> Unit,
    onPreset: (Int) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    val restTimer by timerFlow.collectAsState()
    RestTimerFloatingPanel(
        state = restTimer,
        onToggleRun = onToggleRun,
        onAdjust = onAdjust,
        onPreset = onPreset,
        onReset = onReset,
        onClose = onClose
    )
}
