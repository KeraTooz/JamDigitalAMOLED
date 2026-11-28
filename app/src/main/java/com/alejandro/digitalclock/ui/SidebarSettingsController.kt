package com.alejandro.digitalclock.ui

import android.view.View
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.alejandro.digitalclock.R
import com.alejandro.digitalclock.databinding.LayoutSidebarSettingsBinding
import com.alejandro.digitalclock.databinding.ViewColorSelectorRowBinding
import com.alejandro.digitalclock.model.ClockColorOption
import com.alejandro.digitalclock.model.ClockElementTarget

class SidebarSettingsController(
    private val drawerLayout: DrawerLayout,
    private val sidebarBinding: LayoutSidebarSettingsBinding,
    private val onColorSelected: (target: ClockElementTarget, option: ClockColorOption) -> Unit,
    private val onKeepScreenOnToggled: (enabled: Boolean) -> Unit
) {

    fun initialize(
        initialTimeColor: ClockColorOption,
        initialDateColor: ClockColorOption,
        initialBatteryColor: ClockColorOption,
        initialKeepScreenOn: Boolean
    ) {
        setupColorRow(
            rowBinding = sidebarBinding.colorRowClock,
            target = ClockElementTarget.TIME,
            selectedOption = initialTimeColor
        )
        setupColorRow(
            rowBinding = sidebarBinding.colorRowDate,
            target = ClockElementTarget.DATE,
            selectedOption = initialDateColor
        )
        setupColorRow(
            rowBinding = sidebarBinding.colorRowBattery,
            target = ClockElementTarget.BATTERY,
            selectedOption = initialBatteryColor
        )

        setupWakeLockControl(initialKeepScreenOn)
    }

    fun openSidebar() {
        if (!drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    fun closeSidebarIfOpen(): Boolean {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
            return true
        }
        return false
    }

    private fun setupColorRow(
        rowBinding: ViewColorSelectorRowBinding,
        target: ClockElementTarget,
        selectedOption: ClockColorOption
    ) {
        updateRowSelectionVisuals(rowBinding, selectedOption)

        rowBinding.swatchRed.setOnClickListener {
            handleColorClick(rowBinding, target, ClockColorOption.MERAH)
        }
        rowBinding.swatchYellow.setOnClickListener {
            handleColorClick(rowBinding, target, ClockColorOption.KUNING)
        }
        rowBinding.swatchGreen.setOnClickListener {
            handleColorClick(rowBinding, target, ClockColorOption.HIJAU)
        }
        rowBinding.swatchBlue.setOnClickListener {
            handleColorClick(rowBinding, target, ClockColorOption.BIRU)
        }
        rowBinding.swatchWhite.setOnClickListener {
            handleColorClick(rowBinding, target, ClockColorOption.PUTIH)
        }
    }

    private fun handleColorClick(
        rowBinding: ViewColorSelectorRowBinding,
        target: ClockElementTarget,
        option: ClockColorOption
    ) {
        updateRowSelectionVisuals(rowBinding, option)
        onColorSelected(target, option)
    }

    private fun updateRowSelectionVisuals(
        rowBinding: ViewColorSelectorRowBinding,
        selected: ClockColorOption
    ) {
        rowBinding.checkRed.visibility =
            if (selected == ClockColorOption.MERAH) View.VISIBLE else View.GONE
        rowBinding.checkYellow.visibility =
            if (selected == ClockColorOption.KUNING) View.VISIBLE else View.GONE
        rowBinding.checkGreen.visibility =
            if (selected == ClockColorOption.HIJAU) View.VISIBLE else View.GONE
        rowBinding.checkBlue.visibility =
            if (selected == ClockColorOption.BIRU) View.VISIBLE else View.GONE
        rowBinding.checkWhite.visibility =
            if (selected == ClockColorOption.PUTIH) View.VISIBLE else View.GONE
    }

    private fun setupWakeLockControl(initialEnabled: Boolean) {
        sidebarBinding.switchKeepScreenOn.setOnCheckedChangeListener(null)
        sidebarBinding.switchKeepScreenOn.isChecked = initialEnabled
        updatePadlockStatusUi(initialEnabled)

        sidebarBinding.switchKeepScreenOn.setOnCheckedChangeListener { _, isChecked ->
            updatePadlockStatusUi(isChecked)
            onKeepScreenOnToggled(isChecked)
        }

        sidebarBinding.cardWakeLock.setOnClickListener {
            sidebarBinding.switchKeepScreenOn.toggle()
        }
    }

    private fun updatePadlockStatusUi(isLockedOn: Boolean) {
        val context = sidebarBinding.root.context
        if (isLockedOn) {
            sidebarBinding.ivPadlockIcon.setImageResource(R.drawable.ic_lock_closed)
            sidebarBinding.tvPadlockStatus.text =
                context.getString(R.string.padlock_status_on)
        } else {
            sidebarBinding.ivPadlockIcon.setImageResource(R.drawable.ic_lock_open)
            sidebarBinding.tvPadlockStatus.text =
                context.getString(R.string.padlock_status_off)
        }
    }
}
