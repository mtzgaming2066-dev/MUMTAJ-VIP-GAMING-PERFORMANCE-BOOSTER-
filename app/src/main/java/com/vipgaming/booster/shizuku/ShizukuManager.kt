package com.vipgaming.booster.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.vipgaming.booster.IShellService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

enum class ShizukuStatus {
    NOT_RUNNING,
    PERMISSION_REQUIRED,
    AUTHORIZED
}

class ShizukuManager(private val context: Context) {

    private val _status = MutableStateFlow(ShizukuStatus.NOT_RUNNING)
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    private var shellService: IShellService? = null

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ShellUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("shell_service")
            .debuggable(false)
            .version(1)
    }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            shellService = IShellService.Stub.asInterface(service)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        _status.value = ShizukuStatus.NOT_RUNNING
    }

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_CODE_SHIZUKU) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    refreshStatus()
                } else {
                    _status.value = ShizukuStatus.PERMISSION_REQUIRED
                }
            }
        }

    fun register() {
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        refreshStatus()
    }

    fun unregister() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        if (shellService != null) {
            runCatching { Shizuku.unbindUserService(userServiceArgs, userServiceConnection, true) }
            shellService = null
        }
    }

    fun refreshStatus() {
        if (!Shizuku.pingBinder()) {
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        val granted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        _status.value = if (granted) {
            bindShellServiceIfNeeded()
            ShizukuStatus.AUTHORIZED
        } else {
            ShizukuStatus.PERMISSION_REQUIRED
        }
    }

    fun requestPermission() {
        if (!Shizuku.pingBinder()) {
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            refreshStatus()
            return
        }
        Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
    }

    private fun bindShellServiceIfNeeded() {
        if (shellService == null && Shizuku.getVersion() >= 10) {
            runCatching {
                Shizuku.bindUserService(userServiceArgs, userServiceConnection)
            }
        }
    }

    suspend fun executeCommands(commands: List<String>): Result<String> = withContext(Dispatchers.IO) {
        if (!Shizuku.pingBinder()) {
            return@withContext Result.failure(IllegalStateException("Shizuku service is not running."))
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            return@withContext Result.failure(SecurityException("Shizuku permission is not granted."))
        }
        val service = shellService
            ?: return@withContext Result.failure(IllegalStateException("Shizuku UserService is still binding. Retry in a moment."))

        val logs = StringBuilder()
        for (cmd in commands) {
            logs.append("$ ").append(cmd).append("\n")
            logs.append(service.runCommand(cmd)).append("\n\n")
        }
        Result.success(logs.toString().trim())
    }

    companion object {
        private const val REQUEST_CODE_SHIZUKU = 1001
    }
}
