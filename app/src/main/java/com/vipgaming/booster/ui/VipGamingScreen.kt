package com.vipgaming.booster.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vipgaming.booster.apps.LaunchableAppInfo
import com.vipgaming.booster.booster.FpsTarget
import com.vipgaming.booster.booster.GameBoosterCommands
import com.vipgaming.booster.booster.GameModeOption
import com.vipgaming.booster.display.DisplayCapabilities
import com.vipgaming.booster.shizuku.ShizukuStatus

@Composable
fun VipGamingScreen(
    shizukuStatus: ShizukuStatus,
    displayCaps: DisplayCapabilities,
    launchableApps: List<LaunchableAppInfo>,
    onRequestPermission: () -> Unit,
    onApplyCommands: (List<String>) -> Unit,
    onRestoreDefaults: (List<String>) -> Unit,
    onLaunchApp: (String) -> Unit,
    lastOutput: String
) {
    var selectedApp by remember(launchableApps) {
        mutableStateOf(launchableApps.firstOrNull())
    }
    var selectedFps by remember { mutableStateOf(FpsTarget.FPS_120) }
    var selectedHz by remember(displayCaps) {
        mutableStateOf(displayCaps.supportedRefreshRatesHz.lastOrNull() ?: 60)
    }
    var selectedMode by remember { mutableStateOf(GameModeOption.PERFORMANCE) }
    val lockMinHz = true

    val refreshChoices = remember(displayCaps) {
        (displayCaps.supportedRefreshRatesHz + listOf(120, 240)).distinct().sorted()
    }

    val glassSurface = Color(0xA6121A2A)
    val glassBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    val backdropBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF070B12), Color(0xFF0D1524), Color(0xFF070B12))
    )

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backdropBrush)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "VipGaming",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF8FAFC)
            )

            // 1. Shizuku status glass surface
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = glassSurface,
                border = glassBorder
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Shizuku Connection", style = MaterialTheme.typography.titleMedium)
                    val statusTint by animateColorAsState(
                        targetValue = when (shizukuStatus) {
                            ShizukuStatus.AUTHORIZED -> Color(0xFF34D399)
                            ShizukuStatus.PERMISSION_REQUIRED -> Color(0xFFFBBF24)
                            ShizukuStatus.NOT_RUNNING -> Color(0xFFFB7185)
                        },
                        animationSpec = tween(durationMillis = 180),
                        label = "shizuku_status_color"
                    )
                    Text(
                        text = when (shizukuStatus) {
                            ShizukuStatus.AUTHORIZED -> "Authorized (non-root shell ready)"
                            ShizukuStatus.PERMISSION_REQUIRED -> "Shizuku running — authorization required"
                            ShizukuStatus.NOT_RUNNING -> "Shizuku not running — start Shizuku first"
                        },
                        color = statusTint,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (shizukuStatus != ShizukuStatus.AUTHORIZED) {
                        Button(onClick = onRequestPermission) {
                            Text(
                                if (shizukuStatus == ShizukuStatus.PERMISSION_REQUIRED)
                                    "Authorize Shizuku"
                                else
                                    "Retry Shizuku Connection"
                            )
                        }
                    }
                }
            }

            // 2. Free Fire / Free Fire MAX Selector
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = glassSurface,
                border = glassBorder
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target Game (Free Fire / Free Fire MAX)", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        launchableApps.forEach { game ->
                            FilterChip(
                                selected = selectedApp?.packageName == game.packageName,
                                onClick = { selectedApp = game },
                                label = {
                                    Text(
                                        if (game.isInstalled) game.label else "${game.label} (Not installed)"
                                    )
                                }
                            )
                        }
                    }
                    selectedApp?.let {
                        Text(
                            text = it.packageName,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // 3. FPS Target Selector (60 / 90 / 120)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("FPS Target", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FpsTarget.entries.forEach { fps ->
                        FilterChip(
                            selected = selectedFps == fps,
                            onClick = { selectedFps = fps },
                            label = { Text("${fps.value} FPS") }
                        )
                    }
                }
            }

            // 4. Refresh Rate Selector (Device-supported + 120 / 240 Hz options)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Refresh Rate (Panel max: ${displayCaps.maxSupportedHz} Hz)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    refreshChoices.forEach { hz ->
                        val supported = displayCaps.supportedRefreshRatesHz.contains(hz)
                        FilterChip(
                            selected = selectedHz == hz,
                            enabled = supported,
                            onClick = { selectedHz = hz },
                            label = { Text(if (supported) "$hz Hz" else "$hz Hz (Unsupported)") }
                        )
                    }
                }
            }

            // 5. Android Game Mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Android Game Mode", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameModeOption.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }

            // 6. Hardware & Privilege Guardrail Notice
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = glassSurface,
                border = glassBorder
            ) {
                Text(
                    text = "Important limits: Cannot physically exceed a 60 Hz panel. Vendor frame-rate caps may still apply. Commands run only after Shizuku authorization.",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // 7. Actions
            val targetPkg = selectedApp?.packageName
            val canExecute = shizukuStatus == ShizukuStatus.AUTHORIZED && targetPkg != null

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = canExecute,
                    onClick = {
                        if (targetPkg != null) {
                            val cmds = GameBoosterCommands.buildApplyCommands(
                                packageName = targetPkg,
                                fpsTarget = selectedFps,
                                selectedRefreshRateHz = selectedHz,
                                maxPanelHz = displayCaps.maxSupportedHz,
                                gameMode = selectedMode,
                                lockMinRefreshRate = lockMinHz
                            )
                            onApplyCommands(cmds)
                        }
                    }
                ) {
                    Text("Apply via Shizuku")
                }

                OutlinedButton(
                    enabled = shizukuStatus == ShizukuStatus.AUTHORIZED,
                    onClick = {
                        onRestoreDefaults(GameBoosterCommands.buildRestoreCommands(targetPkg))
                    }
                ) {
                    Text("Restore")
                }
            }

            if (targetPkg != null) {
                OutlinedButton(onClick = { onLaunchApp(targetPkg) }) {
                    Text("Launch Selected App")
                }
            }

            if (lastOutput.isNotBlank()) {
                Text(
                    text = lastOutput,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // 8. Developer Attribution
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = glassSurface,
                border = glassBorder
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Developer: MumTaJ ReJa",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Contact: mtzgaming2066@gmail.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}
