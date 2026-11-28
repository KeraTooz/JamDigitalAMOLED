package com.alejandro.digitalclock.manager

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class BatteryMonitorManager(
    private val context: Context,
    private val onBatteryPercentageChanged: (percentage: Int) -> Unit
) : DefaultLifecycleObserver {

    private var isRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val percentage = extractBatteryPercentage(intent)
            if (percentage in 0..100) {
                onBatteryPercentageChanged(percentage)
            }
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        registerMonitor()
    }

    override fun onStop(owner: LifecycleOwner) {
        unregisterMonitor()
    }

    private fun registerMonitor() {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val stickyIntent = ContextCompat.registerReceiver(
            context,
            batteryReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isRegistered = true

        val initialPercentage = extractBatteryPercentage(stickyIntent)
        if (initialPercentage in 0..100) {
            onBatteryPercentageChanged(initialPercentage)
        }
    }

    private fun unregisterMonitor() {
        if (isRegistered) {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            isRegistered = false
        }
    }

    private fun extractBatteryPercentage(intent: Intent?): Int {
        if (intent == null) return -1
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return -1
        return ((level * 100f) / scale.toFloat()).toInt()
    }
}
