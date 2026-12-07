package com.example.forge.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import com.example.forge.ui.components.ExerciseAnimatedPreview
import com.example.forge.ui.components.ExerciseThumbnail
import com.example.forge.ui.components.MuscleMapDiagram
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.ProgramDayWithExercises
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.TemplateExerciseWithInfo
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.WeightMode
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.components.ChartPoint
import com.example.forge.ui.components.LineTrendChart
import com.example.forge.ui.components.ForgeCard
import com.example.forge.ui.components.SegmentedRow
import com.example.forge.ui.theme.ForgeTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgramsAndCatalogScreen(
    vm: AppViewModel,
    programs: List<ProgramWithDays>,
    exercises: List<ExerciseEntity>,
    completedSessions: List<WorkoutSessionWithDetails>,
    modifier: Modifier = Modifier
) {
    val s = ForgeTheme.strings
    var subTab by remember { mutableIntStateOf(0) } // 0 = Programs, 1 = Exercise Catalog
    var editingProgramId by remember { mutableStateOf<String?>(null) }
    val editingProgram = programs.find { it.program.id == editingProgramId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SegmentedRow(
            items = listOf(s.catalog.programsTab(programs.size), s.catalog.catalogTab(exercises.size)),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )

        if (subTab == 0) {
            ProgramsListPane(
                vm = vm,
                programs = programs,
                onEditProgram = { editingProgramId = it.program.id }
            )
        } else {
            ExerciseCatalogPane(
                vm = vm,
                exercises = exercises,
                completedSessions = completedSessions
            )
        }
    }

    if (editingProgram != null) {
        ProgramBuilderSheet(
            vm = vm,
            program = editingProgram,
            allExercises = exercises,
            onDismiss = { editingProgramId = null }
        )
    }
}

@Composable
private fun ProgramsListPane(
    vm: AppViewModel,
    programs: List<ProgramWithDays>,
    onEditProgram: (ProgramWithDays) -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }

    val importProgramLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.onSuccess { raw ->
                if (!raw.isNullOrBlank()) vm.importProgramJson(raw)
            }.onFailure {
                vm.emitToast(s.ecosystem.programImportErrorToast)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = s.catalog.createCustomProgramBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { importProgramLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = p.accent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.ecosystem.programImportBtn, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        items(programs, key = { it.program.id }) { prog ->
            val isActive = prog.program.isActive
            val progDesc = s.programDescription(prog.program)
            ForgeCard(borderColor = if (isActive) p.accent.copy(alpha = 0.6f) else p.line) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = s.enums.splitType(prog.program.splitType).uppercase(),
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) p.accent else p.ink3
                            )
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(p.accent.copy(alpha = 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(s.catalog.activeBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = p.accent)
                                }
                            }
                        }
                        Text(
                            text = s.programName(prog.program),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.ink,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        if (progDesc.isNotBlank()) {
                            Text(
                                text = progDesc,
                                fontSize = 12.sp,
                                color = p.ink2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        Text(
                            text = s.catalog.weeksDaysSummary(prog.program.weeksCount, prog.days.size),
                            fontSize = 11.sp,
                            color = p.ink3,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isActive) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.accent)
                                .clickable { vm.setActiveProgram(prog.program.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(s.catalog.selectProgramBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.onAccent)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                            .clickable { onEditProgram(prog) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = p.ink, modifier = Modifier.size(14.dp))
                            Text(s.catalog.builderBtn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.ink)
                        }
                    }

                    IconButton(
                        onClick = { vm.shareProgram(context, prog) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = s.ecosystem.programShareContentDesc, tint = p.accent, modifier = Modifier.size(16.dp))
                    }

                    IconButton(
                        onClick = { vm.cloneProgram(prog) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = s.catalog.cloneContentDesc, tint = p.ink2, modifier = Modifier.size(16.dp))
                    }

                    if (!prog.program.isBuiltIn) {
                        IconButton(
                            onClick = { vm.deleteProgram(prog.program.id) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.surfaceElevated)
                                .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.danger, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateProgramDialog(
            onCreate = { name, split, weeks, desc ->
                vm.createProgram(name, split, weeks, desc)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }
}

@Composable
private fun CreateProgramDialog(
    onCreate: (String, SplitType, Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var weeks by remember { mutableStateOf("4") }
    var split by remember { mutableStateOf(SplitType.FULL_BODY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = { Text(s.catalog.newProgramTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.catalog.programNameHint) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.accent, focusedTextColor = p.ink, unfocusedTextColor = p.ink)
                )
                OutlinedTextField(
                    value = weeks,
                    onValueChange = { weeks = it.filter { ch -> ch.isDigit() } },
                    label = { Text(s.catalog.durationWeeksLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.accent, focusedTextColor = p.ink, unfocusedTextColor = p.ink)
                )
                Text(s.catalog.splitTypeLabel, fontSize = 12.sp, color = p.ink2)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SplitType.entries) { sp ->
                        FilterChipBox(s.enums.splitType(sp), split == sp) { split = sp }
                    }
                }
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(s.catalog.descriptionOptionalLabel) },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.accent, focusedTextColor = p.ink, unfocusedTextColor = p.ink)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, split, weeks.toIntOrNull() ?: 1, desc) },
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(s.common.create, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.common.cancel, color = p.ink2) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgramBuilderSheet(
    vm: AppViewModel,
    program: ProgramWithDays,
    allExercises: List<ExerciseEntity>,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var selectedWeek by remember { mutableIntStateOf(1) }
    val weekDays = program.days.filter { it.day.weekNumber == selectedWeek }.sortedBy { it.day.dayOrder }
    var selectedDayId by remember(selectedWeek, weekDays.size) {
        mutableStateOf(weekDays.firstOrNull()?.day?.id)
    }
    val activeDay = weekDays.find { it.day.id == selectedDayId } ?: weekDays.firstOrNull()

    var showAddExercisePicker by remember { mutableStateOf(false) }
    var showAddDayDialog by remember { mutableStateOf(false) }
    var editingTemplate by remember { mutableStateOf<TemplateExerciseWithInfo?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.bg,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(620.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.catalog.builderHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.accent, fontWeight = FontWeight.Bold)
                    Text(s.programName(program.program), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = onDismiss) {
                    Text(s.common.done, color = p.accent, fontWeight = FontWeight.Bold)
                }
            }

            // Week selector
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items((1..program.program.weeksCount).toList()) { w ->
                    FilterChipBox(s.workout.weekTab(w), selectedWeek == w) { selectedWeek = w }
                }
            }

            // Day selector + Add Day
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(weekDays, key = { it.day.id }) { d ->
                    FilterChipBox("${s.dayCodeDisplay(d.day.code)}: ${s.programDayTitle(d.day)}", activeDay?.day?.id == d.day.id) {
                        selectedDayId = d.day.id
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                            .clickable { showAddDayDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(s.catalog.addDayBtn, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = p.accent)
                    }
                }
            }

            if (activeDay != null) {
                val sortedItems = activeDay.exercises.sortedBy { it.template.orderIndex }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.catalog.exercisesCountLabel(sortedItems.size), fontSize = 12.sp, color = p.ink2)
                    if (weekDays.size > 1) {
                        Text(
                            text = s.catalog.deleteDayBtn,
                            fontSize = 11.sp,
                            color = p.danger,
                            modifier = Modifier
                                .clickable { vm.deleteProgramDay(activeDay.day.id) }
                                .padding(4.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    itemsIndexed(sortedItems, key = { _, item -> item.template.id }) { idx, item ->
                        val t = item.template
                        val ex = item.exercise
                        val repStr = if (t.repMin == t.repMax) "${t.repMin}" else "${t.repMin}–${t.repMax}"
                        val isLinkedPrev = idx > 0 && t.supersetGroupId != null && t.supersetGroupId == sortedItems[idx - 1].template.supersetGroupId
                        val blockDisplay = s.blockLabel(t.blockLabel)

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = p.surface,
                            border = BorderStroke(1.dp, if (t.supersetGroupId != null) p.warning.copy(alpha = 0.5f) else p.line)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (t.supersetGroupId != null) s.catalog.supersetPrefix(blockDisplay) else blockDisplay,
                                            fontSize = 10.sp,
                                            color = if (t.supersetGroupId != null) p.warning else p.ink3,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(s.exerciseName(ex), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                                        Text(
                                            text = s.catalog.templateSummary(
                                                t.targetSets,
                                                repStr,
                                                t.targetRpe?.let { String.format("%.1f", it) } ?: "—",
                                                t.restSeconds
                                            ),
                                            fontSize = 11.sp,
                                            color = p.ink2,
                                            style = ForgeTheme.tabular
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { vm.moveTemplateExercise(activeDay, idx, -1) },
                                            enabled = idx > 0,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = s.common.upContentDesc, tint = if (idx > 0) p.ink2 else p.line, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { vm.moveTemplateExercise(activeDay, idx, 1) },
                                            enabled = idx < sortedItems.lastIndex,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = s.common.downContentDesc, tint = if (idx < sortedItems.lastIndex) p.ink2 else p.line, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { editingTemplate = item },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { vm.deleteTemplateExercise(t.id) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.danger, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                if (idx > 0) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(p.surfaceElevated)
                                            .clickable {
                                                val prev = sortedItems[idx - 1].template
                                                if (isLinkedPrev) {
                                                    vm.updateTemplateExercise(t.copy(supersetGroupId = null))
                                                } else {
                                                    val gid = prev.supersetGroupId ?: "ss_${prev.id.take(6)}"
                                                    if (prev.supersetGroupId == null) {
                                                        vm.updateTemplateExercise(prev.copy(supersetGroupId = gid, restSeconds = 0))
                                                    }
                                                    vm.updateTemplateExercise(t.copy(supersetGroupId = gid))
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Link, contentDescription = null, tint = if (isLinkedPrev) p.warning else p.ink3, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = if (isLinkedPrev) s.catalog.unlinkSuperset else s.catalog.linkSuperset,
                                            fontSize = 11.sp,
                                            color = if (isLinkedPrev) p.warning else p.ink3
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { showAddExercisePicker = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.catalog.addExerciseToDayBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    if (showAddExercisePicker && activeDay != null) {
        ExercisePickerModal(
            exercises = allExercises,
            title = s.catalog.addToDayModalTitle(s.programDayTitle(activeDay.day)),
            onSelect = { ex ->
                vm.addExerciseToProgramDay(activeDay, ex)
                showAddExercisePicker = false
            },
            onDismiss = { showAddExercisePicker = false }
        )
    }

    if (showAddDayDialog) {
        var code by remember { mutableStateOf("${weekDays.size + 1}") }
        var title by remember { mutableStateOf(s.catalog.defaultDayTitle(weekDays.size + 1)) }
        AlertDialog(
            onDismissRequest = { showAddDayDialog = false },
            containerColor = p.surface,
            title = { Text(s.catalog.addDayDialogTitle(selectedWeek), color = p.ink, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text(s.catalog.dayCodeHint) }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(s.catalog.dayTitleHint) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.addProgramDay(program.program.id, selectedWeek, weekDays.size, code, title)
                        showAddDayDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) { Text(s.common.add) }
            },
            dismissButton = { TextButton(onClick = { showAddDayDialog = false }) { Text(s.common.cancel, color = p.ink2) } }
        )
    }

    editingTemplate?.let { item ->
        EditTemplateExerciseDialog(
            item = item,
            onSave = { updated ->
                vm.updateTemplateExercise(updated)
                editingTemplate = null
            },
            onDismiss = { editingTemplate = null }
        )
    }
}

@Composable
private fun EditTemplateExerciseDialog(
    item: TemplateExerciseWithInfo,
    onSave: (TemplateExerciseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val t = item.template
    var sets by remember { mutableStateOf(t.targetSets.toString()) }
    var repMin by remember { mutableStateOf(t.repMin.toString()) }
    var repMax by remember { mutableStateOf(t.repMax.toString()) }
    var rpe by remember { mutableStateOf(t.targetRpe?.toString() ?: "8.0") }
    var rest by remember { mutableStateOf(t.restSeconds.toString()) }
    var progType by remember { mutableStateOf(t.progressionType) }
    var note by remember { mutableStateOf(t.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = { Text(s.exerciseName(item.exercise), color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sets, onValueChange = { sets = it.filter(Char::isDigit) }, label = { Text(s.catalog.setsLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = rest, onValueChange = { rest = it.filter(Char::isDigit) }, label = { Text(s.catalog.restSecLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = repMin, onValueChange = { repMin = it.filter(Char::isDigit) }, label = { Text(s.catalog.repsMinLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = repMax, onValueChange = { repMax = it.filter(Char::isDigit) }, label = { Text(s.catalog.repsMaxLabel) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = rpe, onValueChange = { rpe = it }, label = { Text("RPE") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Text(s.catalog.progressionModelLabel, fontSize = 11.sp, color = p.ink2)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ProgressionType.entries) { pt ->
                        FilterChipBox(s.enums.progressionType(pt), progType == pt) { progType = pt }
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(s.catalog.noteLabel) }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rMin = (repMin.toIntOrNull() ?: t.repMin).coerceAtLeast(1)
                    val rMax = (repMax.toIntOrNull() ?: rMin).coerceAtLeast(rMin)
                    onSave(
                        t.copy(
                            targetSets = (sets.toIntOrNull() ?: t.targetSets).coerceIn(1, 15),
                            repMin = rMin,
                            repMax = rMax,
                            targetRpe = rpe.replace(',', '.').toFloatOrNull()?.coerceIn(5f, 10f),
                            restSeconds = (rest.toIntOrNull() ?: t.restSeconds).coerceIn(0, 600),
                            progressionType = progType,
                            notes = note
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) { Text(s.common.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.common.cancel, color = p.ink2) } }
    )
}

@Composable
private fun ExerciseCatalogPane(
    vm: AppViewModel,
    exercises: List<ExerciseEntity>,
    completedSessions: List<WorkoutSessionWithDetails>
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedEquip by remember { mutableStateOf<EquipmentType?>(null) }
    var onlyFav by remember { mutableStateOf(false) }

    var detailEx by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showCreateCustom by remember { mutableStateOf(false) }

    val filtered = remember(exercises, query, selectedMuscle, selectedEquip, onlyFav, s) {
        val q = query.trim().lowercase()
        exercises.filter { ex ->
            (!onlyFav || ex.isFavorite) &&
                (selectedMuscle == null || ex.primaryMuscle == selectedMuscle) &&
                (selectedEquip == null || ex.equipment == selectedEquip) &&
                (q.isEmpty() || s.exerciseName(ex).lowercase().contains(q) || ex.nameRu.lowercase().contains(q) || ex.nameEn.lowercase().contains(q) || s.secondaryMuscles(ex.secondaryMusclesCsv).lowercase().contains(q))
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.surface)
                    .border(1.dp, p.lineStrong, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = p.ink3, modifier = Modifier.size(18.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(p.accent),
                    textStyle = TextStyle(color = p.ink, fontSize = 14.sp),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text(s.catalog.searchFromCount(exercises.size), fontSize = 13.sp, color = p.ink3)
                        inner()
                    }
                )
            }

            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.accent)
                    .clickable { showCreateCustom = true }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(s.catalog.addCustomShortBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.onAccent)
            }
        }

        // Muscle filters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { FilterChipBox(s.catalog.filterFavorites, onlyFav) { onlyFav = !onlyFav } }
            item { FilterChipBox(s.catalog.filterAllMuscles, selectedMuscle == null) { selectedMuscle = null } }
            items(MuscleGroup.entries) { m ->
                FilterChipBox(s.enums.muscleGroup(m), selectedMuscle == m) {
                    selectedMuscle = if (selectedMuscle == m) null else m
                }
            }
        }

        // Equipment filters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { FilterChipBox(s.catalog.filterAllEquipment, selectedEquip == null) { selectedEquip = null } }
            items(EquipmentType.entries) { eq ->
                FilterChipBox(s.enums.equipmentType(eq), selectedEquip == eq) {
                    selectedEquip = if (selectedEquip == eq) null else eq
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 116.dp)
        ) {
            items(filtered, key = { it.id }) { ex ->
                val eff1RM = vm.getEffective1RM(ex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(p.surface)
                        .border(1.dp, p.line, RoundedCornerShape(14.dp))
                        .clickable { detailEx = ex }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ExerciseThumbnail(mediaKey = ex.mediaKey, size = 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.exerciseName(ex), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${s.enums.muscleGroup(ex.primaryMuscle)} · ${s.enums.equipmentType(ex.equipment)}", fontSize = 11.sp, color = p.ink3)
                            if (eff1RM != null) {
                                Text(
                                    text = "1RM ${BarbellPlateSolver.formatWeightShort(eff1RM)} ${s.common.kg}",
                                    fontSize = 11.sp,
                                    color = p.accent,
                                    fontWeight = FontWeight.Medium,
                                    style = ForgeTheme.tabular
                                )
                            }
                        }
                    }
                    IconButton(onClick = { vm.toggleExerciseFavorite(ex.id) }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (ex.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = s.common.favoriteContentDesc,
                            tint = if (ex.isFavorite) p.warning else p.ink3,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    detailEx?.let { ex ->
        val freshEx = exercises.find { it.id == ex.id } ?: ex
        ExerciseDetailSheet(
            vm = vm,
            exercise = freshEx,
            completedSessions = completedSessions,
            onDismiss = { detailEx = null }
        )
    }

    if (showCreateCustom) {
        CreateCustomExerciseDialog(
            onCreate = { name, m, eq, wm, step, tip ->
                vm.createCustomExercise(name, m, eq, wm, step, tip)
                showCreateCustom = false
            },
            onDismiss = { showCreateCustom = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseDetailSheet(
    vm: AppViewModel,
    exercise: ExerciseEntity,
    completedSessions: List<WorkoutSessionWithDetails>,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val eff1RM = vm.getEffective1RM(exercise)
    var pmInput by remember(exercise.id) { mutableStateOf(exercise.manual1RM?.let { BarbellPlateSolver.formatWeightShort(it) } ?: "") }
    var coefInput by remember(exercise.id) { mutableStateOf(exercise.baseCoef.toString()) }
    var personalNotesInput by remember(exercise.id, exercise.personalNotes) { mutableStateOf(exercise.personalNotes) }

    val fmt = remember { SimpleDateFormat("dd.MM", Locale.getDefault()) }
    val historyPoints = remember(completedSessions, exercise.id) {
        completedSessions
            .sortedBy { it.session.startedAt }
            .mapNotNull { ws ->
                val exLog = ws.exercises.find { it.exercise.id == exercise.id } ?: return@mapNotNull null
                val bestE1rm = exLog.sets
                    .filter { it.isCompleted && it.setType != SetType.WARMUP && it.weightKg > 0f && it.reps > 0 }
                    .mapNotNull { st -> RtsRpeEngine.calcE1RM(st.weightKg, st.reps, st.rpe ?: 9.5f) }
                    .maxOrNull() ?: return@mapNotNull null
                ChartPoint(fmt.format(Date(ws.session.startedAt)), bestE1rm)
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${s.enums.muscleGroup(exercise.primaryMuscle)} · ${s.enums.equipmentType(exercise.equipment)}", fontSize = 11.sp, color = p.accent, fontWeight = FontWeight.SemiBold)
                    Text(s.exerciseName(exercise), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    val altName = if (s.language == AppLanguage.EN) exercise.nameRu else exercise.nameEn
                    if (altName.isNotBlank() && altName != s.exerciseName(exercise)) {
                        Text(altName, fontSize = 12.sp, color = p.ink3)
                    }
                }
                if (exercise.isCustom) {
                    IconButton(onClick = {
                        vm.deleteCustomExercise(exercise.id)
                        onDismiss()
                    }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.danger)
                    }
                }
            }

            if (exercise.secondaryMusclesCsv.isNotBlank()) {
                Text(s.catalog.secondaryMusclesLabel(s.secondaryMuscles(exercise.secondaryMusclesCsv)), fontSize = 12.sp, color = p.ink2)
            }
            Text(s.catalog.trackingModeLabel(s.enums.weightMode(exercise.weightMode)), fontSize = 12.sp, color = p.ink2)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExerciseAnimatedPreview(
                    mediaKey = exercise.mediaKey,
                    modifier = Modifier.weight(1.15f)
                )
                MuscleMapDiagram(
                    primaryMuscle = exercise.primaryMuscle,
                    secondaryMusclesCsv = exercise.secondaryMusclesCsv,
                    modifier = Modifier.weight(1f)
                )
            }

            val cues = s.exerciseInstructions(exercise)
            if (cues.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.lineStrong, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.catalog.techniqueHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                        Text(cues, fontSize = 13.sp, color = p.ink, lineHeight = 18.sp)
                    }
                }
            }

            ForgeCard(backgroundColor = p.surfaceElevated, borderColor = p.lineStrong) {
                Text(s.catalog.personalNotesHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.accent, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = personalNotesInput,
                    onValueChange = {
                        personalNotesInput = it
                        vm.updateExercisePersonalNotes(exercise.id, it)
                    },
                    placeholder = { Text(s.catalog.personalNotesHint, fontSize = 12.sp, color = p.ink3) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
            }

            ForgeCard(backgroundColor = p.surfaceElevated, borderColor = p.lineStrong) {
                Text(s.catalog.strengthHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(s.catalog.personalRecordLabel, fontSize = 11.sp, color = p.ink3)
                        Text(
                            text = eff1RM?.let { "${BarbellPlateSolver.formatWeightShort(it)} ${s.common.kg}" } ?: s.common.noData,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            style = ForgeTheme.tabular
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = pmInput,
                        onValueChange = {
                            pmInput = it
                            vm.updateManual1RM(exercise.id, it.replace(',', '.').toFloatOrNull())
                        },
                        label = { Text(s.catalog.manual1RmLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (exercise.baseExerciseId != null) {
                        OutlinedTextField(
                            value = coefInput,
                            onValueChange = {
                                coefInput = it
                                it.replace(',', '.').toFloatOrNull()?.let { c -> vm.updateBaseCoef(exercise.id, c) }
                            },
                            label = { Text(s.catalog.baseCoefLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ForgeCard(backgroundColor = p.surfaceElevated, borderColor = p.lineStrong) {
                Text(s.catalog.e1rmProgressionTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                LineTrendChart(primary = historyPoints)
            }
        }
    }
}

@Composable
private fun CreateCustomExerciseDialog(
    onCreate: (String, MuscleGroup, EquipmentType, WeightMode, Float, String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf(MuscleGroup.CHEST) }
    var equip by remember { mutableStateOf(EquipmentType.BARBELL) }
    var mode by remember { mutableStateOf(WeightMode.BARBELL_TOTAL) }
    var step by remember { mutableStateOf("2.5") }
    var tip by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = { Text(s.catalog.newExerciseTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(s.catalog.exerciseNameLabel) }, singleLine = true)
                Text(s.catalog.muscleGroupLabel, fontSize = 11.sp, color = p.ink2)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MuscleGroup.entries) { m -> FilterChipBox(s.enums.muscleGroup(m), muscle == m) { muscle = m } }
                }
                Text(s.catalog.equipmentLabel, fontSize = 11.sp, color = p.ink2)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EquipmentType.entries) { e ->
                        FilterChipBox(s.enums.equipmentType(e), equip == e) {
                            equip = e
                            mode = when (e) {
                                EquipmentType.BARBELL, EquipmentType.SMITH -> WeightMode.BARBELL_TOTAL
                                EquipmentType.DUMBBELL -> WeightMode.DUMBBELL_PER_HAND
                                EquipmentType.BODYWEIGHT -> WeightMode.BODYWEIGHT_ADDED
                                EquipmentType.CARDIO -> WeightMode.CARDIO
                                else -> WeightMode.STACK_MACHINE
                            }
                        }
                    }
                }
                OutlinedTextField(value = step, onValueChange = { step = it }, label = { Text(s.catalog.weightStepLabel) }, singleLine = true)
                OutlinedTextField(value = tip, onValueChange = { tip = it }, label = { Text(s.catalog.techniqueTipLabel) }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name, muscle, equip, mode, step.replace(',', '.').toFloatOrNull() ?: 2.5f, tip)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) { Text(s.common.create) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.common.cancel, color = p.ink2) } }
    )
}
