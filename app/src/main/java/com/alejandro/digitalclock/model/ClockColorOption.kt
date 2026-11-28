package com.alejandro.digitalclock.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.alejandro.digitalclock.R

enum class ClockColorOption(
    val key: String,
    @ColorRes val colorRes: Int,
    @StringRes val labelRes: Int
) {
    MERAH("red", R.color.clock_red, R.string.color_red),
    KUNING("yellow", R.color.clock_yellow, R.string.color_yellow),
    HIJAU("green", R.color.clock_green, R.string.color_green),
    BIRU("blue", R.color.clock_blue, R.string.color_blue),
    PUTIH("white", R.color.clock_white, R.string.color_white);

    companion object {
        fun fromKey(key: String?, defaultOption: ClockColorOption): ClockColorOption {
            return entries.firstOrNull { it.key == key } ?: defaultOption
        }
    }
}
