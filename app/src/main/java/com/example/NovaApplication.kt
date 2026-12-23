package com.example

import android.app.Application
import com.example.data.ai.AiRepository
import com.example.data.ai.GeminiAiRepository
import com.example.data.firebase.NovaFirestoreRepository
import com.example.data.local.NovaDatabase
import com.example.data.local.NovaPreferencesRepository
import com.example.data.repository.NovaDataRepository
import com.example.notifications.NovaNotificationScheduler

class NovaApplication : Application() {
    lateinit var database: NovaDatabase
        private set
    lateinit var dataRepository: NovaDataRepository
        private set
    lateinit var preferencesRepository: NovaPreferencesRepository
        private set
    lateinit var aiRepository: AiRepository
        private set
    lateinit var firestoreRepository: NovaFirestoreRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = NovaDatabase.getInstance(this)
        dataRepository = NovaDataRepository(database.articleDao())
        preferencesRepository = NovaPreferencesRepository(this)
        aiRepository = GeminiAiRepository()
        firestoreRepository = NovaFirestoreRepository(this)
        NovaNotificationScheduler.ensureChannel(this)
    }
}
