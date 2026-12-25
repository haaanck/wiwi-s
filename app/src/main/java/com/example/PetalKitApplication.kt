package com.example

import android.app.Application
import com.example.data.PetalKitDatabase
import com.example.data.PetalKitRepository
import com.example.data.PreferencesStore
import com.example.reminders.ReminderScheduler

class AppContainer(application: Application) {
    val database: PetalKitDatabase = PetalKitDatabase.getInstance(application)
    val preferencesStore: PreferencesStore = PreferencesStore(application)
    val repository: PetalKitRepository = PetalKitRepository(database, preferencesStore)
}

class PetalKitApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ReminderScheduler.ensureChannel(this)
    }
}
