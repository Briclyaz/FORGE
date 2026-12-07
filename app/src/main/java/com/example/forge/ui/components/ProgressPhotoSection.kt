package com.example.forge.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.ProgressPhotoEntity
import com.example.forge.data.media.ProgressPhotoStore
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.theme.ForgeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressPhotoSection(
    photos: List<ProgressPhotoEntity>,
    weightUnit: WeightUnit,
    latestWeightKg: Float?,
    latestBodyFatPct: Float?,
    onAddPhoto: (uri: Uri, poseTag: String, epochDay: Long, weightKg: Float?, bodyFatPct: Float?) -> Unit,
    onDeletePhoto: (ProgressPhotoEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd.MM.yy") }

    var selectedPose by remember { mutableStateOf("FRONT") }
    var compareModeIdx by remember { mutableIntStateOf(0) } // 0 = slider, 1 = side-by-side
    var pickingBeforeSlot by remember { mutableStateOf(true) }
    var pendingDelete by remember { mutableStateOf<ProgressPhotoEntity?>(null) }

    val poseOptions = remember(s) {
        listOf(
            "FRONT" to s.analytics.poseFront,
            "SIDE" to s.analytics.poseSide,
            "BACK" to s.analytics.poseBack
        )
    }

    val filteredAsc = remember(photos, selectedPose) {
        photos.filter { it.poseTag == selectedPose }.sortedBy { it.epochDay }
    }

    var beforePhotoId by remember(selectedPose, filteredAsc.size) {
        mutableStateOf(filteredAsc.firstOrNull()?.id)
    }
    var afterPhotoId by remember(selectedPose, filteredAsc.size) {
        mutableStateOf(filteredAsc.lastOrNull()?.id)
    }

    val beforePhoto = filteredAsc.find { it.id == beforePhotoId } ?: filteredAsc.firstOrNull()
    val afterPhoto = filteredAsc.find { it.id == afterPhotoId } ?: filteredAsc.lastOrNull()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddPhoto(
                uri,
                selectedPose,
                LocalDate.now().toEpochDay(),
                latestWeightKg,
                latestBodyFatPct
            )
        }
    }

    ForgeCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.analytics.photosSectionTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ink
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = p.ink3,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = s.analytics.photosPrivateHint,
                        fontSize = 10.sp,
                        color = p.ink3,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Pose filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            poseOptions.forEach { (tag, label) ->
                val count = photos.count { it.poseTag == tag }
                val active = selectedPose == tag
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) p.accentSoft else p.surfaceElevated)
                        .border(
                            0.8.dp,
                            if (active) p.accent else p.line,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedPose = tag }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (count > 0) "$label ($count)" else label,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) p.accent else p.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
        ) {
            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(s.analytics.addPhotoBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        Spacer(Modifier.height(10.dp))

        when {
            filteredAsc.isEmpty() -> {
                Text(
                    text = s.analytics.photosEmptyHint,
                    fontSize = 12.sp,
                    color = p.ink2
                )
            }
            filteredAsc.size == 1 && beforePhoto != null -> {
                SinglePhotoPreview(
                    photo = beforePhoto,
                    dateFmt = dateFmt,
                    weightUnit = weightUnit,
                    unitLabel = unitLabel,
                    onDelete = { pendingDelete = beforePhoto }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = s.analytics.photosNeedTwoHint,
                    fontSize = 11.sp,
                    color = p.ink3
                )
            }
            beforePhoto != null && afterPhoto != null -> {
                SegmentedRow(
                    items = listOf(s.analytics.compareSliderMode, s.analytics.compareSideBySideMode),
                    selectedIndex = compareModeIdx,
                    onSelect = { compareModeIdx = it }
                )
                Spacer(Modifier.height(10.dp))

                if (compareModeIdx == 0) {
                    CurtainCompareViewer(
                        beforePhoto = beforePhoto,
                        afterPhoto = afterPhoto,
                        dateFmt = dateFmt
                    )
                } else {
                    SideBySideCompareViewer(
                        beforePhoto = beforePhoto,
                        afterPhoto = afterPhoto,
                        dateFmt = dateFmt
                    )
                }

                // Weight & Body Fat comparison strip
                PhotoMetricsDeltaBar(
                    beforePhoto = beforePhoto,
                    afterPhoto = afterPhoto,
                    weightUnit = weightUnit,
                    unitLabel = unitLabel
                )

                Spacer(Modifier.height(10.dp))

                // Slot selector + Thumbnail strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val bDate = LocalDate.ofEpochDay(beforePhoto.epochDay).format(dateFmt)
                    val aDate = LocalDate.ofEpochDay(afterPhoto.epochDay).format(dateFmt)
                    SlotSelectorChip(
                        label = "${s.analytics.compareBeforeLabel}: $bDate",
                        active = pickingBeforeSlot,
                        onClick = { pickingBeforeSlot = true },
                        modifier = Modifier.weight(1f)
                    )
                    SlotSelectorChip(
                        label = "${s.analytics.compareAfterLabel}: $aDate",
                        active = !pickingBeforeSlot,
                        onClick = { pickingBeforeSlot = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredAsc.reversed(), key = { it.id }) { photo ->
                        val isBefore = photo.id == beforePhoto.id
                        val isAfter = photo.id == afterPhoto.id
                        val tagBadge = when {
                            isBefore && isAfter -> "${s.analytics.compareBeforeLabel}/${s.analytics.compareAfterLabel}"
                            isBefore -> s.analytics.compareBeforeLabel
                            isAfter -> s.analytics.compareAfterLabel
                            else -> null
                        }
                        PhotoThumbnailTile(
                            photo = photo,
                            dateLabel = LocalDate.ofEpochDay(photo.epochDay).format(dateFmt),
                            slotBadge = tagBadge,
                            onSelect = {
                                if (pickingBeforeSlot) {
                                    beforePhotoId = photo.id
                                    pickingBeforeSlot = false
                                } else {
                                    afterPhotoId = photo.id
                                    pickingBeforeSlot = true
                                }
                            },
                            onDelete = { pendingDelete = photo }
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = p.surface,
            title = { Text(s.common.delete, color = p.ink, fontWeight = FontWeight.SemiBold) },
            text = {
                val dt = LocalDate.ofEpochDay(target.epochDay).format(dateFmt)
                Text("${s.analytics.photosSectionTitle} · $dt", color = p.ink2)
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeletePhoto(target)
                    pendingDelete = null
                }) {
                    Text(s.common.delete, color = p.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(s.common.cancel, color = p.ink)
                }
            }
        )
    }
}

@Composable
private fun rememberPrivateBitmap(relativePath: String, sampleSize: Int = 1): ImageBitmap? {
    val context = LocalContext.current
    val bitmapState by produceState<ImageBitmap?>(initialValue = null, key1 = relativePath, key2 = sampleSize) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val file = ProgressPhotoStore.resolveFile(context, relativePath)
                if (!file.exists()) return@runCatching null
                val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
            }.getOrNull()
        }
    }
    return bitmapState
}

@Composable
private fun SinglePhotoPreview(
    photo: ProgressPhotoEntity,
    dateFmt: DateTimeFormatter,
    weightUnit: WeightUnit,
    unitLabel: String,
    onDelete: () -> Unit
) {
    val p = ForgeTheme.palette
    val bmp = rememberPrivateBitmap(photo.relativePath, sampleSize = 1)
    val dtStr = LocalDate.ofEpochDay(photo.epochDay).format(dateFmt)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(16.dp))
            .background(p.surfaceElevated)
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = dtStr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(dtStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, style = ForgeTheme.tabular)
            photo.linkedWeightKg?.let { w ->
                Text(
                    "${WeightUnitConverter.formatValue(w, weightUnit)} $unitLabel",
                    fontSize = 11.sp,
                    color = p.accent,
                    fontWeight = FontWeight.SemiBold,
                    style = ForgeTheme.tabular
                )
            }
            photo.linkedBodyFatPct?.let { bf ->
                Text("${String.format(Locale.US, "%.1f", bf)}%", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun CurtainCompareViewer(
    beforePhoto: ProgressPhotoEntity,
    afterPhoto: ProgressPhotoEntity,
    dateFmt: DateTimeFormatter
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val beforeBmp = rememberPrivateBitmap(beforePhoto.relativePath, sampleSize = 1)
    val afterBmp = rememberPrivateBitmap(afterPhoto.relativePath, sampleSize = 1)
    var splitFraction by remember(beforePhoto.id, afterPhoto.id) { mutableFloatStateOf(0.5f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(16.dp))
            .background(p.surfaceElevated)
            .pointerInput(beforePhoto.id, afterPhoto.id) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    if (size.width > 0) {
                        splitFraction = (splitFraction + dragAmount / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                    }
                }
            }
            .pointerInput(beforePhoto.id, afterPhoto.id) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        splitFraction = (offset.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                    }
                }
            }
    ) {
        if (beforeBmp != null) {
            Image(
                bitmap = beforeBmp,
                contentDescription = s.analytics.compareBeforeLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (afterBmp != null) {
            Image(
                bitmap = afterBmp,
                contentDescription = s.analytics.compareAfterLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        clipRect(left = size.width * splitFraction) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )
        }

        val dividerX = (constraints.maxWidth * splitFraction).roundToInt()
        val density = LocalDensity.current
        val halfLinePx = with(density) { 1.dp.roundToPx() }
        val halfHandlePx = with(density) { 17.dp.roundToPx() }

        // Vertical curtain divider line
        Box(
            modifier = Modifier
                .offset { IntOffset(dividerX - halfLinePx, 0) }
                .width(2.dp)
                .fillMaxHeight()
                .background(p.accent)
        )

        // Draggable handle pill in the center
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(dividerX - halfHandlePx, 0) }
                .size(34.dp)
                .clip(CircleShape)
                .background(p.accent)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = null,
                tint = p.onAccent,
                modifier = Modifier.size(18.dp)
            )
        }

        // Top corner badges
        val bDate = LocalDate.ofEpochDay(beforePhoto.epochDay).format(dateFmt)
        val aDate = LocalDate.ofEpochDay(afterPhoto.epochDay).format(dateFmt)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "${s.analytics.compareBeforeLabel} · $bDate",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = ForgeTheme.tabular
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "${s.analytics.compareAfterLabel} · $aDate",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = p.accent,
                style = ForgeTheme.tabular
            )
        }
    }
}

@Composable
private fun SideBySideCompareViewer(
    beforePhoto: ProgressPhotoEntity,
    afterPhoto: ProgressPhotoEntity,
    dateFmt: DateTimeFormatter
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val beforeBmp = rememberPrivateBitmap(beforePhoto.relativePath, sampleSize = 1)
    val afterBmp = rememberPrivateBitmap(afterPhoto.relativePath, sampleSize = 1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            Triple(beforeBmp, s.analytics.compareBeforeLabel, beforePhoto),
            Triple(afterBmp, s.analytics.compareAfterLabel, afterPhoto)
        ).forEachIndexed { idx, (bmp, badge, item) ->
            val dtStr = LocalDate.ofEpochDay(item.epochDay).format(dateFmt)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.surfaceElevated)
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = badge,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$badge · $dtStr",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (idx == 1) p.accent else Color.White,
                        style = ForgeTheme.tabular
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoMetricsDeltaBar(
    beforePhoto: ProgressPhotoEntity,
    afterPhoto: ProgressPhotoEntity,
    weightUnit: WeightUnit,
    unitLabel: String
) {
    val p = ForgeTheme.palette
    val parts = buildList {
        val bw1 = beforePhoto.linkedWeightKg
        val bw2 = afterPhoto.linkedWeightKg
        if (bw1 != null && bw2 != null) {
            val dDisp = WeightUnitConverter.toDisplay(bw2 - bw1, weightUnit)
            val sign = if (dDisp > 0.05f) "+" else ""
            add(
                "${WeightUnitConverter.formatValue(bw1, weightUnit)} → ${WeightUnitConverter.formatValue(bw2, weightUnit)} $unitLabel " +
                    "(${String.format(Locale.US, "%s%.1f", sign, dDisp)})"
            )
        }
        val bf1 = beforePhoto.linkedBodyFatPct
        val bf2 = afterPhoto.linkedBodyFatPct
        if (bf1 != null && bf2 != null) {
            val d = bf2 - bf1
            val sign = if (d > 0.05f) "+" else ""
            add(
                String.format(Locale.US, "%.1f%% → %.1f%% (%s%.1f%%)", bf1, bf2, sign, d)
            )
        }
    }
    if (parts.isEmpty()) return

    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(p.surfaceElevated)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = parts.joinToString("  ·  "),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.ink,
            style = ForgeTheme.tabular
        )
    }
}

@Composable
private fun SlotSelectorChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) p.accentSoft else p.surfaceElevated)
            .border(0.8.dp, if (active) p.accent else p.line, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) p.accent else p.ink2,
            style = ForgeTheme.tabular
        )
    }
}

@Composable
private fun PhotoThumbnailTile(
    photo: ProgressPhotoEntity,
    dateLabel: String,
    slotBadge: String?,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val p = ForgeTheme.palette
    val thumb = rememberPrivateBitmap(photo.relativePath, sampleSize = 4)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.surfaceElevated)
                .border(
                    width = if (slotBadge != null) 1.5.dp else 0.8.dp,
                    color = if (slotBadge != null) p.accent else p.line,
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable(onClick = onSelect)
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb,
                    contentDescription = dateLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (slotBadge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(p.accent)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(slotBadge, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = p.onAccent)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = dateLabel,
            fontSize = 9.sp,
            color = p.ink3,
            style = ForgeTheme.tabular,
            maxLines = 1
        )
    }
}
