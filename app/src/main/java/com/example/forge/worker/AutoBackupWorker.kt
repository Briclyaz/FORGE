package com.example.forge.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.forge.ForgeApp
import com.example.forge.data.backup.AutoBackupManager
import kotlinx.coroutines.flow.first

class AutoBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ForgeApp ?: return Result.failure()
        val prefs = app.preferencesRepository.preferencesFlow.first()
        if (!prefs.autoBackupEnabled || prefs.autoBackupTreeUri.isBlank()) {
            return Result.success()
        }
        val ok = AutoBackupManager.performBackupToTree(
            context = applicationContext,
            repo = app.repository,
            treeUriString = prefs.autoBackupTreeUri
        )
        return if (ok) Result.success() else Result.retry()
    }
}
