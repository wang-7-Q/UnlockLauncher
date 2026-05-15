package com.example.unlocklauncher

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PreferencesHelper(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("unlock_launcher", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_ENABLED, value) }

    var targetPackage: String?
        get() = prefs.getString(KEY_TARGET_PACKAGE, null)
        set(value) = prefs.edit { putString(KEY_TARGET_PACKAGE, value) }

    var lastTriggerDate: String
        get() = prefs.getString(KEY_LAST_TRIGGER_DATE, "") ?: ""
        set(value) = prefs.edit { putString(KEY_LAST_TRIGGER_DATE, value) }

    fun isTriggeredToday(): Boolean {
        val today = java.time.LocalDate.now().toString()
        return lastTriggerDate == today
    }

    companion object {
        private const val KEY_ENABLED = "enabled"
        private const val KEY_TARGET_PACKAGE = "target_package"
        private const val KEY_LAST_TRIGGER_DATE = "last_trigger_date"
    }
}
