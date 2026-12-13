package com.vipgaming.booster.shizuku

import com.vipgaming.booster.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.system.exitProcess

/**
 * Executed by Shizuku inside the privileged shell (UID 2000) process.
 * A normal app process never calls this directly without Shizuku binder authorization.
 */
class ShellUserService : IShellService.Stub() {

    override fun runCommand(command: String): String {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()

            val output = BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.readText()
            }
            val exitCode = process.waitFor()
            "EXIT=$exitCode\n$output".trim()
        } catch (t: Throwable) {
            "EXIT=-1\n" + (t.message ?: "Command execution failed")
        }
    }

    override fun destroy() {
        exitProcess(0)
    }
}
