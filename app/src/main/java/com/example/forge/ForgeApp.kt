package com.example.forge

import android.app.Application
import com.example.forge.data.backup.AutoBackupManager
import com.example.forge.data.local.ForgeDatabase
import com.example.forge.data.preferences.UserPreferencesRepository
import com.example.forge.data.repository.GymRepository
import com.example.forge.worker.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ForgeApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: ForgeDatabase by lazy { ForgeDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val repository: GymRepository by lazy { GymRepository(database, preferencesRepository, this) }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.ensureSeeded()
            val prefs = preferencesRepository.preferencesFlow.first()
            ReminderScheduler.sync(this@ForgeApp, prefs)
            AutoBackupManager.syncSchedule(this@ForgeApp, prefs.autoBackupEnabled, prefs.autoBackupTreeUri)
        }
    }
}
