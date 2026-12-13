package com.vipgaming.booster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.vipgaming.booster.apps.LaunchableAppRepository
import com.vipgaming.booster.display.DisplayModeInspector
import com.vipgaming.booster.shizuku.ShizukuManager
import com.vipgaming.booster.ui.VipGamingScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var shizukuManager: ShizukuManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shizukuManager = ShizukuManager(this)
        shizukuManager.register()

        val displayCaps = DisplayModeInspector.inspect(this)
        val launchableApps = LaunchableAppRepository.queryLaunchableApps(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                val status by shizukuManager.status.collectAsState()
                var lastOutput by remember { mutableStateOf("") }

                VipGamingScreen(
                    shizukuStatus = status,
                    displayCaps = displayCaps,
                    launchableApps = launchableApps,
                    onRequestPermission = { shizukuManager.requestPermission() },
                    onApplyCommands = { cmds ->
                        lifecycleScope.launch {
                            shizukuManager.executeCommands(cmds)
                                .onSuccess { lastOutput = it }
                                .onFailure { lastOutput = "Blocked: ${it.message}" }
                        }
                    },
                    onRestoreDefaults = { cmds ->
                        lifecycleScope.launch {
                            shizukuManager.executeCommands(cmds)
                                .onSuccess { lastOutput = "Restored defaults:\n$it" }
                                .onFailure { lastOutput = "Blocked: ${it.message}" }
                        }
                    },
                    onLaunchApp = { pkgName ->
                        val intent = packageManager.getLaunchIntentForPackage(pkgName)
                        if (intent != null) startActivity(intent)
                    },
                    lastOutput = lastOutput
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        shizukuManager.unregister()
    }
}
