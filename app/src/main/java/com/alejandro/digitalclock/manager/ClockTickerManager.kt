package com.alejandro.digitalclock.manager

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.alejandro.digitalclock.util.DateTimeFormatterHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

class ClockTickerManager(
    private val formatterHelper: DateTimeFormatterHelper,
    private val onTick: (formattedTime: String, formattedDate: String) -> Unit
) : DefaultLifecycleObserver {

    private var tickerJob: Job? = null

    override fun onStart(owner: LifecycleOwner) {
        startTicking(owner)
    }

    override fun onStop(owner: LifecycleOwner) {
        stopTicking()
    }

    private fun startTicking(owner: LifecycleOwner) {
        stopTicking()
        tickerJob = owner.lifecycleScope.launch {
            while (isActive) {
                val now = Calendar.getInstance()
                val timeText = formatterHelper.formatCurrentTime(now)
                val dateText = formatterHelper.formatCurrentDate(now)
                onTick(timeText, dateText)

                val millisUntilNextSecond = 1000L - (now.get(Calendar.MILLISECOND) % 1000L)
                delay(millisUntilNextSecond.coerceAtLeast(50L))
            }
        }
    }

    private fun stopTicking() {
        tickerJob?.cancel()
        tickerJob = null
    }
}
