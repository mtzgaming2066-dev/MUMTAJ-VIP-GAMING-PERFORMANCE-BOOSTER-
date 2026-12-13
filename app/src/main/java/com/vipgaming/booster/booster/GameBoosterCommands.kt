package com.vipgaming.booster.booster

import android.os.Build

enum class FpsTarget(val value: Int) {
    FPS_60(60),
    FPS_90(90),
    FPS_120(120)
}

enum class GameModeOption(val cliValue: String, val label: String) {
    STANDARD("standard", "Standard"),
    PERFORMANCE("performance", "Performance"),
    BATTERY("battery", "Battery")
}

object GameBoosterCommands {

    private val VALID_PACKAGE_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$")

    fun isValidPackage(packageName: String): Boolean =
        VALID_PACKAGE_REGEX.matches(packageName.trim())

    fun buildApplyCommands(
        packageName: String,
        fpsTarget: FpsTarget,
        selectedRefreshRateHz: Int,
        maxPanelHz: Int,
        gameMode: GameModeOption,
        lockMinRefreshRate: Boolean
    ): List<String> {
        require(isValidPackage(packageName)) { "Invalid Android package name." }
        val safePkg = packageName.trim()
        val safeHz = selectedRefreshRateHz.coerceAtMost(maxPanelHz).coerceAtLeast(60)
        val safeFps = fpsTarget.value.coerceAtMost(maxPanelHz)

        val commands = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            commands += "cmd game mode ${gameMode.cliValue} $safePkg"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            commands += "cmd game set --fps $safeFps $safePkg"
        }

        commands += "settings put system peak_refresh_rate $safeHz.0"
        if (lockMinRefreshRate) {
            commands += "settings put system min_refresh_rate $safeHz.0"
        }
        return commands
    }

    fun buildRestoreCommands(packageName: String?): List<String> {
        val commands = mutableListOf(
            "settings delete system peak_refresh_rate",
            "settings delete system min_refresh_rate"
        )
        if (!packageName.isNullOrBlank() && isValidPackage(packageName) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            commands += "cmd game mode standard ${packageName.trim()}"
        }
        return commands
    }
}
