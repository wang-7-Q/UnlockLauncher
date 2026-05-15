package com.example.unlocklauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MidnightReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = PreferencesHelper(context)
        if (!prefs.enabled) return

        val serviceIntent = Intent(context, UnlockMonitorService::class.java)
        context.startForegroundService(serviceIntent)
    }
}
