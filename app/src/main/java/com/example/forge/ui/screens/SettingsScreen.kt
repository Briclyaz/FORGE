package com.example.forge.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.BuildConfig
import com.example.forge.data.health.HealthConnectAvailability
import com.example.forge.data.health.HealthConnectManager
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.PlateSpec
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.ThemeMode
import com.example.forge.domain.model.UpdateChannel
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.UpdateUiState
import com.example.forge.ui.components.ForgeCard
import com.example.forge.ui.components.SegmentedRow
import com.example.forge.ui.theme.ForgeTheme
import com.example.forge.worker.ReminderScheduler
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    vm: AppViewModel,
    gymProfiles: List<GymProfileEntity>,
    prefs: UserPreferences,
    modifier: Modifier = Modifier
) {
    val s = ForgeTheme.strings
    var subTab by remember { mutableIntStateOf(0) } // 0 = Settings, 1 = Info

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SegmentedRow(
            items = listOf(s.settings.subTabSettings, s.settings.subTabInfo),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )

        if (subTab == 0) {
            SettingsMainPane(vm = vm, gymProfiles = gymProfiles, prefs = prefs)
        } else {
            AppInfoPane()
        }
    }
}

@Composable
private fun SettingsMainPane(
    vm: AppViewModel,
    gymProfiles: List<GymProfileEntity>,
    prefs: UserPreferences
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updateState by vm.updateState.collectAsState()
    var showCreateGymDialog by remember { mutableStateOf(false) }
    var editingGymProfile by remember { mutableStateOf<GymProfileEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val data = vm.exportJsonString()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray(Charsets.UTF_8)) }
                }.onSuccess { vm.emitToast(s.toast.jsonBackupSaved) }
                    .onFailure { vm.emitToast(s.toast.jsonBackupError) }
            }
        }
    }

    val exportXlsxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val bytes = vm.exportXlsxBytes()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                }.onSuccess { vm.emitToast(s.toast.excelSaved) }
                    .onFailure { vm.emitToast(s.toast.excelError) }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.onSuccess { txt ->
                    if (txt != null) vm.importJsonString(txt)
                }.onFailure { vm.emitToast(s.toast.fileOpenError) }
            }
        }
    }

    val autoBackupFolderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            vm.onAutoBackupFolderSelected(uri)
        }
    }

    val hcAvailability = remember(context) { HealthConnectManager.checkAvailability(context) }
    var hcPermissionsGranted by remember { mutableStateOf(false) }
    LaunchedEffect(hcAvailability, prefs.healthConnectEnabled) {
        hcPermissionsGranted = HealthConnectManager.hasAllPermissions(context)
    }

    val hcPermissionLauncher = rememberLauncherForActivityResult(
        contract = HealthConnectManager.createPermissionContract()
    ) { grantedSet ->
        val allGranted = grantedSet.containsAll(HealthConnectManager.REQUIRED_PERMISSIONS)
        hcPermissionsGranted = allGranted
        if (allGranted) {
            vm.setHealthConnectEnabled(true)
        } else {
            vm.emitToast(s.ecosystem.healthConnectPermissionsDenied)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        // App Language
        item {
            ForgeCard(borderColor = p.accent.copy(alpha = 0.45f)) {
                Text(s.settings.languageSectionTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Text(s.settings.languageSectionHint, fontSize = 11.sp, color = p.ink3, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(10.dp))
                SegmentedRow(
                    items = AppLanguage.entries.map { it.nativeName },
                    selectedIndex = AppLanguage.entries.indexOf(prefs.language).coerceAtLeast(0),
                    onSelect = { idx -> vm.setLanguage(AppLanguage.entries[idx]) }
                )
            }
        }

        // Theme & Accent
        item {
            ForgeCard {
                Text(s.settings.appearanceSectionTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChipBox(s.enums.themeMode(mode), prefs.themeMode == mode) { vm.setThemeMode(mode) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(s.settings.accentColorLabel, fontSize = 11.sp, color = p.ink3)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentOption.entries.forEach { acc ->
                        val selected = prefs.accentOption == acc
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(acc.hex))
                                .border(if (selected) 3.dp else 1.dp, if (selected) p.ink else p.lineStrong, CircleShape)
                                .clickable { vm.setAccent(acc) }
                        )
                    }
                }
            }
        }

        // Training & Modules
        item {
            ForgeCard {
                Text(s.settings.trainingModulesTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(8.dp))
                Text(s.settings.intensityScaleLabel, fontSize = 11.sp, color = p.ink3)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IntensityMetric.entries.forEach { m ->
                        FilterChipBox(s.enums.intensityMetric(m), prefs.intensityMetric == m) {
                            vm.updatePreferences { it.copy(intensityMetric = m) }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(s.settings.weightUnitLabel, fontSize = 11.sp, color = p.ink3)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightUnit.entries.forEach { unit ->
                        FilterChipBox(s.coaching.weightUnitName(unit), prefs.weightUnit == unit) {
                            vm.setWeightUnit(unit)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                ToggleSettingRow(s.settings.autoStartTimer, prefs.autoStartRestTimer) { v ->
                    vm.updatePreferences { it.copy(autoStartRestTimer = v) }
                }
                ToggleSettingRow(s.settings.vibrateOnRestEnd, prefs.hapticsEnabled) { v ->
                    vm.updatePreferences { it.copy(hapticsEnabled = v) }
                }
                ToggleSettingRow(s.settings.timerSoundChime, prefs.soundEnabled) { v ->
                    vm.updatePreferences { it.copy(soundEnabled = v) }
                }
                ToggleSettingRow(s.settings.keepScreenOnWorkout, prefs.keepScreenOnDuringWorkout) { v ->
                    vm.updatePreferences { it.copy(keepScreenOnDuringWorkout = v) }
                }
                ToggleSettingRow(s.settings.enableReadinessCheckIn, prefs.enableReadinessCheckIn) { v ->
                    vm.updatePreferences { it.copy(enableReadinessCheckIn = v) }
                }
                ToggleSettingRow(s.settings.moduleNutritionTracker, prefs.enableNutritionTracker) { v ->
                    vm.updatePreferences { it.copy(enableNutritionTracker = v) }
                }
                ToggleSettingRow(s.settings.moduleBodyMeasurements, prefs.enableBodyMeasurements) { v ->
                    vm.updatePreferences { it.copy(enableBodyMeasurements = v) }
                }
            }
        }

        // Athlete Profile
        item {
            var heightTxt by remember(prefs.heightCm) { mutableStateOf(prefs.heightCm.roundToInt().toString()) }
            var weightTxt by remember(prefs.startWeightKg) { mutableStateOf(BarbellPlateSolver.formatWeightShort(prefs.startWeightKg)) }
            ForgeCard {
                Text(s.settings.athleteProfileTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gender.entries.forEach { g ->
                        FilterChipBox(s.enums.gender(g), prefs.gender == g) { vm.updatePreferences { it.copy(gender = g) } }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.settings.heightCmLabel, fontSize = 10.sp, color = p.ink3)
                        CompactNumericBox(heightTxt, "175", false, {
                            heightTxt = it
                            it.toFloatOrNull()?.let { h -> vm.updatePreferences { pr -> pr.copy(heightCm = h) } }
                        }, Modifier.fillMaxWidth())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.settings.baseWeightKgLabel, fontSize = 10.sp, color = p.ink3)
                        CompactNumericBox(weightTxt, "80", true, {
                            weightTxt = it
                            it.replace(',', '.').toFloatOrNull()?.let { w -> vm.updatePreferences { pr -> pr.copy(startWeightKg = w) } }
                        }, Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // Gym Profiles
        item {
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.settings.gymProfilesTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    TextButton(onClick = { showCreateGymDialog = true }) {
                        Text(s.settings.addShortBtn, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                gymProfiles.forEach { gp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, if (gp.isActive) p.accent else p.lineStrong, RoundedCornerShape(12.dp))
                            .clickable { vm.setActiveGymProfile(gp.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.gymProfileName(gp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                            Text(
                                text = s.settings.gymProfileSpecLine(
                                    BarbellPlateSolver.formatWeightShort(gp.barbellWeightKg),
                                    BarbellPlateSolver.formatWeightShort(gp.barbellStepKg),
                                    BarbellPlateSolver.formatWeightShort(gp.maxDumbbellKg)
                                ),
                                fontSize = 11.sp,
                                color = p.ink3
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(onClick = { editingGymProfile = gp }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.Edit, contentDescription = s.settings.editGymTitle, tint = p.ink2, modifier = Modifier.size(16.dp))
                            }
                            if (gymProfiles.size > 1) {
                                IconButton(onClick = { vm.deleteGymProfile(gp.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.danger, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nutrition Targets
        if (prefs.enableNutritionTracker) {
            item {
                var tk by remember(prefs.trainTargetKcal) { mutableStateOf(prefs.trainTargetKcal.toString()) }
                var rk by remember(prefs.restTargetKcal) { mutableStateOf(prefs.restTargetKcal.toString()) }
                var qs by remember(prefs.quickStepPreset) { mutableStateOf(prefs.quickStepPreset.toString()) }
                ForgeCard {
                    Text(s.settings.nutritionTargetsTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.settings.kcalTrainingLabel, fontSize = 10.sp, color = p.ink3)
                            CompactNumericBox(tk, "2200", false, {
                                tk = it; it.toIntOrNull()?.let { v -> vm.updatePreferences { pr -> pr.copy(trainTargetKcal = v) } }
                            }, Modifier.fillMaxWidth())
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.settings.kcalRestLabel, fontSize = 10.sp, color = p.ink3)
                            CompactNumericBox(rk, "1950", false, {
                                rk = it; it.toIntOrNull()?.let { v -> vm.updatePreferences { pr -> pr.copy(restTargetKcal = v) } }
                            }, Modifier.fillMaxWidth())
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.settings.quickStepsLabel, fontSize = 10.sp, color = p.ink3)
                            CompactNumericBox(qs, "5000", false, {
                                qs = it; it.toIntOrNull()?.let { v -> vm.updatePreferences { pr -> pr.copy(quickStepPreset = v) } }
                            }, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        // Android Health Connect
        item {
            val eco = s.ecosystem
            val statusText = when {
                hcAvailability == HealthConnectAvailability.NOT_SUPPORTED -> eco.healthConnectStatusUnsupported
                hcAvailability == HealthConnectAvailability.NOT_INSTALLED -> eco.healthConnectStatusNotInstalled
                hcPermissionsGranted -> eco.healthConnectStatusConnected
                else -> eco.healthConnectStatusAvailable
            }
            val statusColor = when {
                hcAvailability != HealthConnectAvailability.AVAILABLE -> p.ink3
                hcPermissionsGranted -> p.success
                else -> p.accent
            }
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text(eco.healthConnectTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(statusText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusColor)
                    }
                }
                Text(eco.healthConnectSubtitle, fontSize = 11.sp, color = p.ink3, modifier = Modifier.padding(top = 4.dp))
                if (hcAvailability == HealthConnectAvailability.AVAILABLE) {
                    Spacer(Modifier.height(8.dp))
                    ToggleSettingRow(eco.healthConnectToggle, prefs.healthConnectEnabled && hcPermissionsGranted) { enable ->
                        if (enable && !hcPermissionsGranted) {
                            hcPermissionLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                        } else {
                            vm.setHealthConnectEnabled(enable)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (!hcPermissionsGranted) {
                        OutlinedButton(
                            onClick = { hcPermissionLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS) },
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(eco.healthConnectGrantBtn, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { vm.syncHealthConnectNow(silent = false) },
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(eco.healthConnectSyncNowBtn, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Scheduled Local Reminders
        item {
            val eco = s.ecosystem
            val locale = remember(s.language) { Locale.forLanguageTag(s.language.localeTag) }
            val selectedDays = remember(prefs.workoutReminderDaysCsv) {
                ReminderScheduler.parseDaysCsv(prefs.workoutReminderDaysCsv)
            }
            ForgeCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                    Text(eco.remindersTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                }
                Spacer(Modifier.height(8.dp))
                ToggleSettingRow(eco.remindersWorkoutToggle, prefs.workoutReminderEnabled) { enabled ->
                    vm.updateReminderSettings { it.copy(workoutReminderEnabled = enabled) }
                }
                if (prefs.workoutReminderEnabled) {
                    Spacer(Modifier.height(6.dp))
                    Text(eco.remindersWorkoutDaysLabel, fontSize = 11.sp, color = p.ink3)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DayOfWeek.entries.forEach { dow ->
                            val active = dow.value in selectedDays
                            val label = dow.getDisplayName(TextStyle.SHORT, locale).take(2).uppercase(locale)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) p.accentSoft else p.surfaceElevated)
                                    .border(
                                        0.8.dp,
                                        if (active) p.accent else p.line,
                                        RoundedCornerShape(9.dp)
                                    )
                                    .clickable {
                                        val next = if (active) selectedDays - dow.value else selectedDays + dow.value
                                        if (next.isNotEmpty()) {
                                            vm.updateReminderSettings {
                                                it.copy(workoutReminderDaysCsv = ReminderScheduler.formatDaysCsv(next))
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) p.accent else p.ink2
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    ReminderTimeStepperRow(
                        timeText = eco.remindersTimeLabel(prefs.workoutReminderHour, prefs.workoutReminderMinute),
                        onMinusHour = {
                            val nextH = (prefs.workoutReminderHour + 23) % 24
                            vm.updateReminderSettings { it.copy(workoutReminderHour = nextH) }
                        },
                        onPlusHour = {
                            val nextH = (prefs.workoutReminderHour + 1) % 24
                            vm.updateReminderSettings { it.copy(workoutReminderHour = nextH) }
                        }
                    )
                }

                if (prefs.enableNutritionTracker) {
                    Spacer(Modifier.height(6.dp))
                    ToggleSettingRow(eco.remindersEveningToggle, prefs.eveningTrackerReminderEnabled) { enabled ->
                        vm.updateReminderSettings { it.copy(eveningTrackerReminderEnabled = enabled) }
                    }
                    if (prefs.eveningTrackerReminderEnabled) {
                        Spacer(Modifier.height(6.dp))
                        ReminderTimeStepperRow(
                            timeText = eco.remindersTimeLabel(prefs.eveningTrackerReminderHour, prefs.eveningTrackerReminderMinute),
                            onMinusHour = {
                                val nextH = (prefs.eveningTrackerReminderHour + 23) % 24
                                vm.updateReminderSettings { it.copy(eveningTrackerReminderHour = nextH) }
                            },
                            onPlusHour = {
                                val nextH = (prefs.eveningTrackerReminderHour + 1) % 24
                                vm.updateReminderSettings { it.copy(eveningTrackerReminderHour = nextH) }
                            }
                        )
                    }
                }
            }
        }

        // Export / Import + Scheduled SAF Auto-Backup
        item {
            val eco = s.ecosystem
            val hasFolder = prefs.autoBackupTreeUri.isNotBlank()
            val backupFmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
            ForgeCard {
                Text(s.settings.dataBackupTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { exportXlsxLauncher.launch("FORGE_Export_${LocalDate.now()}.xlsx") },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) {
                    Text(s.settings.exportExcelBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { exportJsonLauncher.launch("FORGE_Backup_${LocalDate.now()}.json") },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(s.settings.backupJsonBtn, color = p.ink, fontSize = 12.sp) }
                    OutlinedButton(
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(s.settings.importJsonBtn, color = p.ink, fontSize = 12.sp) }
                }

                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(eco.autoBackupTitle, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    ToggleSettingRow(eco.autoBackupToggle, prefs.autoBackupEnabled && hasFolder) { enabled ->
                        if (enabled && !hasFolder) {
                            autoBackupFolderLauncher.launch(null)
                        } else {
                            vm.setAutoBackupEnabled(enabled)
                        }
                    }
                    Text(
                        text = if (hasFolder) eco.autoBackupFolderSelected else eco.autoBackupFolderNotSet,
                        fontSize = 11.sp,
                        color = if (hasFolder) p.accent else p.ink3
                    )
                    if (prefs.lastAutoBackupAt > 0L) {
                        Text(
                            text = eco.autoBackupLastRun(backupFmt.format(Date(prefs.lastAutoBackupAt))),
                            fontSize = 10.sp,
                            color = p.ink3,
                            style = ForgeTheme.tabular
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { autoBackupFolderLauncher.launch(null) },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = p.accent, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(eco.autoBackupChooseFolderBtn, color = p.ink, fontSize = 11.sp)
                        }
                        if (hasFolder) {
                            OutlinedButton(
                                onClick = { vm.runAutoBackupNow() },
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(eco.autoBackupRunNowBtn, color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(s.settings.resetAllBtn, color = p.danger, fontSize = 12.sp) }
            }
        }

        // GitHub APK Updates
        item {
            val u = s.updates
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(u.sectionTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.accentSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = u.currentVersionLabel(BuildConfig.VERSION_NAME),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            style = ForgeTheme.tabular
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                ToggleSettingRow(u.autoCheckToggle, prefs.autoCheckUpdates) { enabled ->
                    vm.updatePreferences { it.copy(autoCheckUpdates = enabled) }
                }
                Spacer(Modifier.height(6.dp))
                Text(u.channelLabel, fontSize = 11.sp, color = p.ink3)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UpdateChannel.entries.forEach { ch ->
                        FilterChipBox(u.channelName(ch), prefs.updateChannel == ch) {
                            vm.setUpdateChannel(ch)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                when (val st = updateState) {
                    is UpdateUiState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = p.accent
                            )
                            Text(u.checkingLabel, fontSize = 12.sp, color = p.ink2)
                        }
                    }
                    is UpdateUiState.UpToDate -> {
                        Text(u.upToDateLabel, fontSize = 12.sp, color = p.success, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                    }
                    is UpdateUiState.Available -> {
                        Text(
                            text = u.availableBadge(st.release.displayVersion),
                            fontSize = 12.sp,
                            color = p.accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { vm.openUpdatePrompt(st.release) }
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { vm.startUpdateDownload(st.release) },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                        ) {
                            Text(u.downloadAndInstallBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    is UpdateUiState.Error -> {
                        Text(
                            text = if (st.isRateLimit) u.rateLimitError else u.errorPrefix(st.message),
                            fontSize = 12.sp,
                            color = p.danger
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    else -> Unit
                }
                if (updateState !is UpdateUiState.Checking && updateState !is UpdateUiState.Available) {
                    OutlinedButton(
                        onClick = { vm.checkForUpdates(manual = true) },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(u.checkNowBtn, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showCreateGymDialog) {
        GymProfileEditorDialog(
            existing = null,
            initialPlateSpecs = BarbellPlateSolver.DEFAULT_PLATES,
            onSave = { name, bar, bStep, dStep, maxD, plates ->
                vm.saveGymProfile(null, name, bar, bStep, dStep, maxD, plates)
                showCreateGymDialog = false
            },
            onDismiss = { showCreateGymDialog = false }
        )
    }

    editingGymProfile?.let { existing ->
        val existingSpecs = remember(existing.id, existing.platesJson) {
            vm.repo.parsePlates(existing)
        }
        GymProfileEditorDialog(
            existing = existing,
            initialPlateSpecs = existingSpecs,
            onSave = { name, bar, bStep, dStep, maxD, plates ->
                vm.saveGymProfile(existing.id, name, bar, bStep, dStep, maxD, plates)
                editingGymProfile = null
            },
            onDismiss = { editingGymProfile = null }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = p.surface,
            title = { Text(s.settings.resetConfirmTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
            text = { Text(s.settings.resetConfirmBody, color = p.ink2) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    vm.resetAllData()
                }) { Text(s.settings.resetConfirmAction, color = p.danger, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text(s.common.cancel, color = p.ink) } }
        )
    }
}

@Composable
fun AppInfoPane(
    bottomPaddingDp: Int = 116
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = bottomPaddingDp.dp)
    ) {
        item {
            ForgeCard(borderColor = p.accent.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = p.accent, modifier = Modifier.size(20.dp))
                        Text(s.info.aboutTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.accentSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("v${BuildConfig.VERSION_NAME}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.accent)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = s.info.aboutDescription,
                    fontSize = 13.sp,
                    color = p.ink2,
                    lineHeight = 19.sp
                )
            }
        }

        item {
            ForgeCard {
                Text(s.info.goalsHeader, fontSize = 10.sp, letterSpacing = 0.9.sp, color = p.accent, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.info.goalBullets.forEach { t ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", color = p.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(t, fontSize = 12.sp, color = p.ink2, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }

        item {
            ForgeCard {
                Text(s.info.developerHeader, fontSize = 10.sp, letterSpacing = 0.9.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = p.accent, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(s.info.developerName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.ink)
                        Text(s.info.developerRole, fontSize = 11.sp, color = p.ink3)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Telegram link
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(13.dp))
                        .clickable { runCatching { uriHandler.openUri("https://t.me/briclyaz") } }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(s.info.telegramLabel, fontSize = 11.sp, color = p.ink3)
                            Text("t.me/briclyaz", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = p.ink3, modifier = Modifier.size(16.dp))
                }

                Spacer(Modifier.height(8.dp))

                // GitHub link
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(13.dp))
                        .clickable { runCatching { uriHandler.openUri("https://github.com/briclyaz") } }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(s.info.githubLabel, fontSize = 11.sp, color = p.ink3)
                            Text("github.com/briclyaz", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = p.ink3, modifier = Modifier.size(16.dp))
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "FORGE v${BuildConfig.VERSION_NAME}",
                    fontSize = 12.sp,
                    color = p.ink3,
                    fontWeight = FontWeight.Medium,
                    style = ForgeTheme.tabular
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAppBottomSheet(onDismiss: () -> Unit) {
    val p = ForgeTheme.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.bg,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .padding(horizontal = 16.dp)
        ) {
            AppInfoPane(bottomPaddingDp = 24)
        }
    }
}

@Composable
private fun ToggleSettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = ForgeTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = p.ink, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = p.onAccent, checkedTrackColor = p.accent)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GymProfileEditorDialog(
    existing: GymProfileEntity?,
    initialPlateSpecs: List<PlateSpec>,
    onSave: (String, Float, Float, Float, Float, List<PlateSpec>) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val maxPairsByWeight = remember(existing?.id, initialPlateSpecs) {
        initialPlateSpecs.associate { it.weightKg to it.maxPairs }
    }
    var name by remember(existing?.id) {
        mutableStateOf(existing?.let { s.gymProfileName(it) } ?: s.settings.defaultGymName)
    }
    var barW by remember(existing?.id) {
        mutableStateOf(BarbellPlateSolver.formatWeightShort(existing?.barbellWeightKg ?: 20f))
    }
    var barStep by remember(existing?.id) {
        mutableStateOf(BarbellPlateSolver.formatWeightShort(existing?.barbellStepKg ?: 2.5f))
    }
    var dbStep by remember(existing?.id) {
        mutableStateOf(BarbellPlateSolver.formatWeightShort(existing?.dumbbellStepKg ?: 2f))
    }
    var maxDb by remember(existing?.id) {
        mutableStateOf(BarbellPlateSolver.formatWeightShort(existing?.maxDumbbellKg ?: 40f))
    }
    val selectedPlates = remember(existing?.id) {
        mutableStateListOf<Float>().apply {
            val weights = initialPlateSpecs.map { it.weightKg }.ifEmpty { listOf(25f, 20f, 15f, 10f, 5f, 2.5f, 1.25f) }
            addAll(weights)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = {
            Text(
                text = if (existing == null) s.settings.newGymTitle else s.settings.editGymTitle,
                color = p.ink,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.settings.gymNameLabel) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = barW, onValueChange = { barW = it }, label = { Text(s.settings.barKgLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = barStep, onValueChange = { barStep = it }, label = { Text(s.settings.barStepLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dbStep, onValueChange = { dbStep = it }, label = { Text(s.settings.dumbbellStepLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = maxDb, onValueChange = { maxDb = it }, label = { Text(s.settings.maxDumbbellLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Text(s.settings.availablePlatesLabel, fontSize = 11.sp, color = p.ink2)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(25f, 20f, 15f, 10f, 5f, 2.5f, 1.25f, 0.5f).forEach { pl ->
                        val active = pl in selectedPlates
                        FilterChipBox("${BarbellPlateSolver.formatWeightShort(pl)} ${s.common.kg}", active) {
                            if (active) selectedPlates.remove(pl) else selectedPlates.add(pl)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val specs = selectedPlates.sortedDescending().map { PlateSpec(it, maxPairsByWeight[it]) }
                    onSave(
                        name,
                        barW.replace(',', '.').toFloatOrNull() ?: 20f,
                        barStep.replace(',', '.').toFloatOrNull() ?: 2.5f,
                        dbStep.replace(',', '.').toFloatOrNull() ?: 2f,
                        maxDb.replace(',', '.').toFloatOrNull() ?: 40f,
                        specs.ifEmpty { BarbellPlateSolver.DEFAULT_PLATES }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) { Text(s.common.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.common.cancel, color = p.ink2) } }
    )
}

@Composable
private fun ReminderTimeStepperRow(
    timeText: String,
    onMinusHour: () -> Unit,
    onPlusHour: () -> Unit
) {
    val p = ForgeTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(p.surfaceElevated)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMinusHour, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Rounded.Remove, contentDescription = null, tint = p.ink2, modifier = Modifier.size(16.dp))
        }
        Text(
            text = timeText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = p.ink,
            style = ForgeTheme.tabular
        )
        IconButton(onClick = onPlusHour, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
        }
    }
}
