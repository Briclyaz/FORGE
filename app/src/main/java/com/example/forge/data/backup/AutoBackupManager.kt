package com.example.forge.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.forge.data.repository.GymRepository
import com.example.forge.worker.AutoBackupWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.concurrent.TimeUnit

object AutoBackupManager {
    const val WORK_NAME = "forge_weekly_auto_backup"
    const val FILE_PREFIX = "FORGE_AutoBackup_"
    const val FILE_SUFFIX = ".json"
    const val MAX_COPIES_TO_KEEP = 4

    fun persistTreePermission(context: Context, treeUri: Uri) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
        }
    }

    fun syncSchedule(context: Context, enabled: Boolean, treeUriString: String) {
        val wm = WorkManager.getInstance(context)
        if (enabled && treeUriString.isNotBlank()) {
            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(7, TimeUnit.DAYS).build()
            wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        } else {
            wm.cancelUniqueWork(WORK_NAME)
        }
    }

    /**
     * Writes today's JSON snapshot to the persisted SAF folder and rotates older snapshots
     * so at most [MAX_COPIES_TO_KEEP] auto-backup files remain.
     */
    suspend fun performBackupToTree(
        context: Context,
        repo: GymRepository,
        treeUriString: String,
        today: LocalDate = LocalDate.now()
    ): Boolean = withContext(Dispatchers.IO) {
        if (treeUriString.isBlank()) return@withContext false
        runCatching {
            val treeUri = Uri.parse(treeUriString)
            val root = DocumentFile.fromTreeUri(context, treeUri) ?: return@runCatching false
            if (!root.canWrite()) return@runCatching false

            val fileName = "$FILE_PREFIX$today$FILE_SUFFIX"
            // Replace if today's snapshot already exists
            root.findFile(fileName)?.delete()
            val targetDoc = root.createFile("application/json", fileName) ?: return@runCatching false

            val payloadJson = repo.createBackupJson()
            context.contentResolver.openOutputStream(targetDoc.uri, "wt")?.use { out ->
                out.write(payloadJson.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return@runCatching false

            // Rotate old auto-backups
            val existingAutoFiles = root.listFiles()
                .filter { f ->
                    val n = f.name.orEmpty()
                    n.startsWith(FILE_PREFIX) && n.endsWith(FILE_SUFFIX)
                }
            val toDeleteNames = selectFilesToDeleteForRotation(
                fileNames = existingAutoFiles.mapNotNull { it.name },
                keepCount = MAX_COPIES_TO_KEEP
            ).toSet()
            existingAutoFiles
                .filter { it.name in toDeleteNames }
                .forEach { it.delete() }

            repo.prefs.update { it.copy(lastAutoBackupAt = System.currentTimeMillis()) }
            true
        }.getOrDefault(false)
    }

    /**
     * Pure rotation logic: keeps the [keepCount] lexicographically newest `FORGE_AutoBackup_YYYY-MM-DD.json` files
     * and returns the names of older files that should be removed.
     */
    internal fun selectFilesToDeleteForRotation(
        fileNames: List<String>,
        keepCount: Int = MAX_COPIES_TO_KEEP
    ): List<String> {
        val matching = fileNames
            .filter { it.startsWith(FILE_PREFIX) && it.endsWith(FILE_SUFFIX) }
            .distinct()
            .sortedDescending()
        if (matching.size <= keepCount) return emptyList()
        return matching.drop(keepCount)
    }
}
