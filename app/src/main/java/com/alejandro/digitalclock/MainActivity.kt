package com.alejandro.digitalclock

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.alejandro.digitalclock.data.ClockPreferencesManager
import com.alejandro.digitalclock.databinding.ActivityMainBinding
import com.alejandro.digitalclock.manager.BatteryMonitorManager
import com.alejandro.digitalclock.manager.ClockTickerManager
import com.alejandro.digitalclock.manager.ScreenWakeManager
import com.alejandro.digitalclock.model.ClockColorOption
import com.alejandro.digitalclock.model.ClockElementTarget
import com.alejandro.digitalclock.ui.SidebarSettingsController
import com.alejandro.digitalclock.util.DateTimeFormatterHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var preferencesManager: ClockPreferencesManager
    private lateinit var screenWakeManager: ScreenWakeManager
    private lateinit var sidebarController: SidebarSettingsController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferencesManager = ClockPreferencesManager(this)
        screenWakeManager = ScreenWakeManager(this)

        setupImmersiveWindow()
        setupSavedPreferences()
        setupSidebarController()
        setupLifecycleManagers()
        setupBackNavigation()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            screenWakeManager.applyImmersiveBlackSystemBars()
        }
    }

    private fun setupImmersiveWindow() {
        screenWakeManager.applyImmersiveBlackSystemBars()
        val keepScreenOn = preferencesManager.isKeepScreenOnEnabled()
        screenWakeManager.setKeepScreenOn(keepScreenOn)
    }

    private fun setupSavedPreferences() {
        applyElementColor(ClockElementTarget.TIME, preferencesManager.getTimeColor())
        applyElementColor(ClockElementTarget.DATE, preferencesManager.getDateColor())
        applyElementColor(ClockElementTarget.BATTERY, preferencesManager.getBatteryColor())
    }

    private fun setupSidebarController() {
        sidebarController = SidebarSettingsController(
            drawerLayout = binding.drawerLayout,
            sidebarBinding = binding.includeSidebarSettings,
            onColorSelected = { target, option ->
                saveAndApplyColor(target, option)
            },
            onKeepScreenOnToggled = { enabled ->
                preferencesManager.setKeepScreenOnEnabled(enabled)
                screenWakeManager.setKeepScreenOn(enabled)
            }
        )

        sidebarController.initialize(
            initialTimeColor = preferencesManager.getTimeColor(),
            initialDateColor = preferencesManager.getDateColor(),
            initialBatteryColor = preferencesManager.getBatteryColor(),
            initialKeepScreenOn = preferencesManager.isKeepScreenOnEnabled()
        )

        binding.includeClockDisplay.btnMenuSettings.setOnClickListener {
            sidebarController.openSidebar()
        }
    }

    private fun setupLifecycleManagers() {
        val formatterHelper = DateTimeFormatterHelper()
        val clockTicker = ClockTickerManager(formatterHelper) { formattedTime, formattedDate ->
            binding.includeClockDisplay.tvDigitalTime.text = formattedTime
            binding.includeClockDisplay.tvDigitalDate.text = formattedDate
        }

        val batteryMonitor = BatteryMonitorManager(this) { percentage ->
            binding.includeClockDisplay.tvBatteryPercent.text =
                getString(R.string.battery_format, percentage)
        }

        lifecycle.addObserver(clockTicker)
        lifecycle.addObserver(batteryMonitor)
    }

    private fun saveAndApplyColor(target: ClockElementTarget, option: ClockColorOption) {
        when (target) {
            ClockElementTarget.TIME -> preferencesManager.setTimeColor(option)
            ClockElementTarget.DATE -> preferencesManager.setDateColor(option)
            ClockElementTarget.BATTERY -> preferencesManager.setBatteryColor(option)
        }
        applyElementColor(target, option)
    }

    private fun applyElementColor(target: ClockElementTarget, option: ClockColorOption) {
        val resolvedColor = ContextCompat.getColor(this, option.colorRes)
        when (target) {
            ClockElementTarget.TIME -> {
                binding.includeClockDisplay.tvDigitalTime.setTextColor(resolvedColor)
            }
            ClockElementTarget.DATE -> {
                binding.includeClockDisplay.tvDigitalDate.setTextColor(resolvedColor)
            }
            ClockElementTarget.BATTERY -> {
                binding.includeClockDisplay.tvBatteryPercent.setTextColor(resolvedColor)
                binding.includeClockDisplay.ivBatteryIcon.setColorFilter(resolvedColor)
            }
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!sidebarController.closeSidebarIfOpen()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }
}
