package com.example.unlocklauncher

import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesHelper
    private lateinit var switchEnable: SwitchCompat
    private lateinit var btnSelectApp: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = PreferencesHelper(this)

        switchEnable = findViewById(R.id.switch_enable)
        btnSelectApp = findViewById(R.id.btn_select_app)

        switchEnable.isChecked = prefs.enabled
        updateAppButtonLabel()

        switchEnable.setOnCheckedChangeListener { _, isChecked ->
            prefs.enabled = isChecked
            if (isChecked) {
                startMonitorService()
            } else {
                stopMonitorService()
            }
        }

        btnSelectApp.setOnClickListener { showAppPicker() }
    }

    private fun startMonitorService() {
        val intent = Intent(this, UnlockMonitorService::class.java)
        startForegroundService(intent)
    }

    private fun stopMonitorService() {
        val intent = Intent(this, UnlockMonitorService::class.java)
        stopService(intent)
        UnlockMonitorService.cancelAlarm(this)
    }

    private fun showAppPicker() {
        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val activities: List<ResolveInfo> = if (android.os.Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val appNames = activities.map { it.loadLabel(pm).toString() }.toTypedArray()
        val appPackages = activities.map { it.activityInfo.packageName }

        AlertDialog.Builder(this)
            .setTitle("选择目标应用")
            .setItems(appNames) { _, which ->
                prefs.targetPackage = appPackages[which]
                updateAppButtonLabel()
            }
            .show()
    }

    private fun updateAppButtonLabel() {
        val pkg = prefs.targetPackage
        if (pkg != null) {
            try {
                val appName = packageManager.getApplicationLabel(
                    packageManager.getApplicationInfo(pkg, 0)
                )
                btnSelectApp.text = appName
                return
            } catch (_: PackageManager.NameNotFoundException) {
                prefs.targetPackage = null
            }
        }
        btnSelectApp.text = getString(R.string.no_app_selected)
    }
}
