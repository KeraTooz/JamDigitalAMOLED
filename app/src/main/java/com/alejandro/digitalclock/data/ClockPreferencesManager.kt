package com.alejandro.digitalclock.data

import android.content.Context
import android.content.SharedPreferences
import com.alejandro.digitalclock.model.ClockColorOption

class ClockPreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getTimeColor(): ClockColorOption {
        val savedKey = prefs.getString(KEY_TIME_COLOR, ClockColorOption.PUTIH.key)
        return ClockColorOption.fromKey(savedKey, ClockColorOption.PUTIH)
    }

    fun setTimeColor(option: ClockColorOption) {
        prefs.edit().putString(KEY_TIME_COLOR, option.key).apply()
    }

    fun getDateColor(): ClockColorOption {
        val savedKey = prefs.getString(KEY_DATE_COLOR, ClockColorOption.PUTIH.key)
        return ClockColorOption.fromKey(savedKey, ClockColorOption.PUTIH)
    }

    fun setDateColor(option: ClockColorOption) {
        prefs.edit().putString(KEY_DATE_COLOR, option.key).apply()
    }

    fun getBatteryColor(): ClockColorOption {
        val savedKey = prefs.getString(KEY_BATTERY_COLOR, ClockColorOption.HIJAU.key)
        return ClockColorOption.fromKey(savedKey, ClockColorOption.HIJAU)
    }

    fun setBatteryColor(option: ClockColorOption) {
        prefs.edit().putString(KEY_BATTERY_COLOR, option.key).apply()
    }

    fun isKeepScreenOnEnabled(): Boolean {
        return prefs.getBoolean(KEY_KEEP_SCREEN_ON, true)
    }

    fun setKeepScreenOnEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "jam_digital_amoled_prefs"
        private const val KEY_TIME_COLOR = "key_time_color"
        private const val KEY_DATE_COLOR = "key_date_color"
        private const val KEY_BATTERY_COLOR = "key_battery_color"
        private const val KEY_KEEP_SCREEN_ON = "key_keep_screen_on"
    }
}
