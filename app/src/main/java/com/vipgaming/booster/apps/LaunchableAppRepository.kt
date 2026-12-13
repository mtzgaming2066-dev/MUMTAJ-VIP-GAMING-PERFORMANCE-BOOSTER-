package com.vipgaming.booster.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

data class LaunchableAppInfo(
    val label: String,
    val packageName: String,
    val isInstalled: Boolean
)

object LaunchableAppRepository {

    private val SUPPORTED_GAMES = listOf(
        "com.dts.freefireth" to "Free Fire",
        "com.dts.freefiremax" to "Free Fire MAX"
    )

    fun queryLaunchableApps(context: Context): List<LaunchableAppInfo> {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val installedPackages = resolved
            .mapNotNull { it.activityInfo?.packageName }
            .toSet()

        return SUPPORTED_GAMES.map { (pkgName, displayName) ->
            LaunchableAppInfo(
                label = displayName,
                packageName = pkgName,
                isInstalled = installedPackages.contains(pkgName)
            )
        }
    }
}
