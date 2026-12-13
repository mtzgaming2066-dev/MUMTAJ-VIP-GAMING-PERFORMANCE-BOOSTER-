package com.vipgaming.booster.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import kotlin.math.roundToInt

data class DisplayCapabilities(
    val supportedRefreshRatesHz: List<Int>,
    val activeRefreshRateHz: Int,
    val maxSupportedHz: Int
) {
    val is60HzHardwareOnly: Boolean get() = maxSupportedHz <= 60
}

object DisplayModeInspector {

    fun inspect(context: Context): DisplayCapabilities {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return DisplayCapabilities(listOf(60), 60, 60)

        val activeHz = display.refreshRate.roundToInt().coerceAtLeast(60)
        val rates = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            display.supportedModes
                .map { it.refreshRate.roundToInt() }
                .distinct()
                .sorted()
        } else {
            listOf(activeHz)
        }

        val normalized = if (rates.isEmpty()) listOf(activeHz) else rates
        return DisplayCapabilities(
            supportedRefreshRatesHz = normalized,
            activeRefreshRateHz = activeHz,
            maxSupportedHz = normalized.maxOrNull() ?: 60
        )
    }
}
