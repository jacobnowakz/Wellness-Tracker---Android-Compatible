package com.example

import android.app.Application
import com.example.data.local.PreferencesManager
import com.example.data.local.WellnessDatabase
import com.example.data.repository.WellnessRepository

class WellnessApplication : Application() {
    val database: WellnessDatabase by lazy { WellnessDatabase.getInstance(this) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
    val repository: WellnessRepository by lazy {
        WellnessRepository(
            context = this,
            dao = database.wellnessDao(),
            prefs = preferencesManager
        )
    }
}
