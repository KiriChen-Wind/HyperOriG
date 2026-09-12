package com.redwind.hyperorig.utils

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

/** App-owned job survives leaving settings while SystemUI/Bluetooth are restarting. */
object ScopeRestarter {
    enum class Outcome { SUCCESS, PARTIAL, NO_PROCESSES, ROOT_FAILED, TIMEOUT, FAILED }
    data class State(val running: Boolean = false, val outcome: Outcome? = null, val count: Int = 0)
    private val mutableState = MutableStateFlow(State())
    val state = mutableState.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun clearResult(expected: State = mutableState.value) {
        if (!expected.running && expected.outcome != null) {
            mutableState.compareAndSet(expected, State())
        }
    }

    @Synchronized
    fun restart(context: Context) {
        if (mutableState.value.running) return
        mutableState.value = State(running = true)
        val appContext = context.applicationContext
        scope.launch {
            var process: Process? = null
            var output: File? = null
            try {
                val script = appContext.assets.open("restart_scope.sh").bufferedReader().use { it.readText() }
                output = File.createTempFile("scope-restart-", ".log", appContext.cacheDir)
                process = ProcessBuilder("su", "-c", script)
                    .redirectErrorStream(true).redirectOutput(output).start()
                if (!process.waitFor(30, TimeUnit.SECONDS)) {
                    process.destroyForcibly()
                    mutableState.value = State(outcome = Outcome.TIMEOUT)
                } else {
                    val lines = output.readLines()
                    val count = lines.count { it.startsWith("RESTARTED:") }
                    val failed = lines.any { it.startsWith("FAILED:") }
                    val outcome = when {
                        "COMPLETE" !in lines || process.exitValue() != 0 -> Outcome.ROOT_FAILED
                        failed -> Outcome.PARTIAL
                        count == 0 -> Outcome.NO_PROCESSES
                        else -> Outcome.SUCCESS
                    }
                    mutableState.value = State(outcome = outcome, count = count)
                    Log.i("HyperOriG-Restart", "outcome=$outcome count=$count")
                }
            } catch (error: java.io.IOException) {
                Log.e("HyperOriG-Restart", "Cannot execute root restart", error)
                mutableState.value = State(outcome = Outcome.ROOT_FAILED)
            } catch (error: Exception) {
                Log.e("HyperOriG-Restart", "Restart failed", error)
                mutableState.value = State(outcome = Outcome.FAILED)
            } finally {
                process?.let { if (it.isAlive) it.destroyForcibly() }
                output?.delete()
            }
        }
    }
}