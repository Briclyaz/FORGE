package com.example.forge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.BuildConfig
import com.example.forge.data.update.GitHubUpdateManager
import com.example.forge.data.update.UpdateReleaseInfo
import com.example.forge.ui.UpdateUiState
import com.example.forge.ui.theme.ForgeTheme
import kotlin.math.roundToInt

@Composable
fun UpdateDialog(
    state: UpdateUiState,
    onStartDownload: (UpdateReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallReady: () -> Unit,
    onDismissLater: () -> Unit,
    onSkipVersion: (String) -> Unit
) {
    val release = when (state) {
        is UpdateUiState.Available -> if (state.showPrompt) state.release else return
        is UpdateUiState.Downloading -> state.release
        is UpdateUiState.ReadyToInstall -> state.release
        else -> return
    }

    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val u = s.updates
    val uriHandler = LocalUriHandler.current
    val sizeText = GitHubUpdateManager.formatBytesMb(release.apkSizeBytes)

    AlertDialog(
        onDismissRequest = {
            if (state !is UpdateUiState.Downloading) {
                onDismissLater()
            }
        },
        containerColor = p.surface,
        titleContentColor = p.ink,
        textContentColor = p.ink2,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (state) {
                        is UpdateUiState.ReadyToInstall -> Icons.Rounded.InstallMobile
                        is UpdateUiState.Downloading -> Icons.Rounded.Download
                        else -> Icons.Rounded.SystemUpdate
                    },
                    contentDescription = null,
                    tint = p.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = u.dialogTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ink
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (release.isPreRelease) p.accentSoft else p.success.copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (release.isPreRelease) u.prereleaseBadge else u.stableBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (release.isPreRelease) p.accent else p.success
                        )
                    }
                    if (sizeText.isNotEmpty()) {
                        Text(
                            text = sizeText,
                            fontSize = 11.sp,
                            color = p.ink3,
                            style = ForgeTheme.tabular
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = u.dialogSubtitle(BuildConfig.VERSION_NAME, release.displayVersion),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.ink2,
                    style = ForgeTheme.tabular
                )

                when (state) {
                    is UpdateUiState.Available -> {
                        Text(
                            text = u.changelogHeader,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp, max = 210.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.surfaceElevated)
                                .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = release.changelog.ifBlank { u.noChangelogFallback },
                                fontSize = 12.sp,
                                color = p.ink2,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    is UpdateUiState.Downloading -> {
                        val pct = state.progress?.let { (it * 100f).roundToInt().coerceIn(0, 100) }
                        val downloadedMb = GitHubUpdateManager.formatBytesMb(state.downloadedBytes).ifEmpty { "0.0 MB" }
                        val totalMb = GitHubUpdateManager.formatBytesMb(state.totalBytes)

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (state.progress != null) {
                                LinearProgressIndicator(
                                    progress = { state.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = p.accent,
                                    trackColor = p.surfaceElevated
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = p.accent,
                                    trackColor = p.surfaceElevated
                                )
                            }
                            Text(
                                text = u.downloadingProgress(pct, downloadedMb, totalMb),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.ink,
                                style = ForgeTheme.tabular
                            )
                        }
                    }

                    is UpdateUiState.ReadyToInstall -> {
                        Text(
                            text = if (state.needsPermission) u.permissionNeededHint else release.apkName,
                            fontSize = 12.sp,
                            color = if (state.needsPermission) p.accent else p.ink2,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateUiState.Available -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { onStartDownload(release) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.accent,
                                contentColor = p.onAccent
                            )
                        ) {
                            Text(u.downloadAndInstallBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { onSkipVersion(release.tagName) }) {
                                Text(u.skipVersionBtn, fontSize = 12.sp, color = p.ink3)
                            }
                            if (release.htmlUrl.isNotBlank()) {
                                TextButton(onClick = { uriHandler.openUri(release.htmlUrl) }) {
                                    Text(u.openGithubBtn, fontSize = 12.sp, color = p.ink2)
                                }
                            }
                            TextButton(onClick = onDismissLater) {
                                Text(u.laterBtn, fontSize = 12.sp, color = p.ink)
                            }
                        }
                    }
                }

                is UpdateUiState.Downloading -> {
                    OutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(u.cancelDownloadBtn, color = p.ink, fontSize = 13.sp)
                    }
                }

                is UpdateUiState.ReadyToInstall -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onInstallReady,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.accent,
                                contentColor = p.onAccent
                            )
                        ) {
                            Text(
                                text = if (state.needsPermission) u.grantPermissionBtn else u.installApkBtn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onDismissLater) {
                                Text(u.laterBtn, fontSize = 12.sp, color = p.ink2)
                            }
                        }
                    }
                }
            }
        }
    )
}
