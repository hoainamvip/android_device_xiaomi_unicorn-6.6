package org.xiaomi.unicorn.netdefaults

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_APPLIED, false)) return

        val cr = context.contentResolver
        runCatching {
            Settings.Global.putInt(cr, "mobile_data_always_on", 0)
            Settings.Global.putInt(cr, "wifi_scan_always_enabled", 0)
            Settings.Global.putInt(cr, "wifi_scan_throttle_enabled", 1)
            Settings.Global.putInt(cr, "wifi_power_save", 0)
            Settings.Secure.putInt(cr, "adaptive_connectivity_enabled", 0)
            Settings.System.putInt(cr, "smart_5g1", 0)
            Settings.System.putInt(cr, "smart_5g2", 0)
            prefs.edit().putBoolean(KEY_APPLIED, true).apply()
            Log.i(TAG, "Applied default network stability flags")
        }.onFailure {
            Log.e(TAG, "Failed to apply network defaults: ${it.message}")
        }
    }

    companion object {
        private const val TAG = "UnicornNetDefaults"
        private const val PREFS_NAME = "unicorn_net_defaults"
        private const val KEY_APPLIED = "applied_v1"
    }
}
