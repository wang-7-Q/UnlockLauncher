package com.example.unlocklauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class UnlockReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_USER_PRESENT) return

        val prefs = PreferencesHelper(context)

        if (prefs.isTriggeredToday()) {
            Log.d(TAG, "Already triggered today, ignoring")
            return
        }

        val targetPackage = prefs.targetPackage
        if (targetPackage.isNullOrBlank()) {
            Log.d(TAG, "No target package set")
            return
        }

        val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackage)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            Log.d(TAG, "Launching $targetPackage")
        } else {
            Log.w(TAG, "Cannot launch $targetPackage — app may be uninstalled")
        }

        prefs.lastTriggerDate = java.time.LocalDate.now().toString()

        val serviceIntent = Intent(context, UnlockMonitorService::class.java)
        serviceIntent.action = UnlockMonitorService.ACTION_TRIGGERED
        context.startForegroundService(serviceIntent)
    }

    companion object {
        private const val TAG = "UnlockReceiver"
    }
}
