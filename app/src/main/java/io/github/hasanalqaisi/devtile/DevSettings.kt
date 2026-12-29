package io.github.hasanalqaisi.devtile

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings

object DevSettings {
    private const val DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED
    private const val USB = Settings.Global.ADB_ENABLED
    private const val WIFI = "adb_wifi_enabled"

    private const val PREFS = "dev_settings"
    private const val RESTORE_WIFI = "restore_wifi"

    val watchedUris: List<Uri> = listOf(DEV, USB).map(Settings.Global::getUriFor)

    fun hasPermission(context: Context) =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun isDevOn(context: Context) = read(context, DEV)
    fun isUsbOn(context: Context) = read(context, USB)

    /** Throws SecurityException if the permission is missing or the phone maker blocks the change. */
    fun set(context: Context, on: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (on) {
            write(context, DEV, 1)
            write(context, USB, 1)
            if (prefs.getBoolean(RESTORE_WIFI, false)) {
                write(context, WIFI, 1)
                prefs.edit().remove(RESTORE_WIFI).apply()
            }
        } else {
            // Wireless debugging goes off too, as it does when Settings turns developer options off.
            // Remember whether it was on, so that turning on again can bring it back.
            val wifiOn = read(context, WIFI)
            prefs.edit().putBoolean(RESTORE_WIFI, wifiOn).apply()
            if (wifiOn) write(context, WIFI, 0)
            write(context, USB, 0)
            write(context, DEV, 0)
        }
    }

    private fun read(context: Context, key: String) =
        Settings.Global.getInt(context.contentResolver, key, 0) == 1

    private fun write(context: Context, key: String, value: Int) {
        Settings.Global.putInt(context.contentResolver, key, value)
    }
}
