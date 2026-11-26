import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.delay

fun main() = application {
    val timer = remember { RcpTimer() }
    val state by timer.state.collectAsState()
    val lastSpoken = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            timer.tick()
        }
    }

    LaunchedEffect(state.isRunning, state.isPaused, state.mode) {
        if (!state.isRunning || state.isPaused) return@LaunchedEffect

        val config = RcpDefaults.configs.getValue(state.mode)
        val intervalMs = (60_000L / config.bpm)

        while (true) {
            RcpAudio.playCompression()
            delay(intervalMs)
        }
    }

    LaunchedEffect(state.cycle) {
        if (state.cycle > 1) {
            RcpAudio.playCycleAlarm()
        }
    }

    LaunchedEffect(state.totalSeconds, state.isRunning, state.isPaused) {
        if (!state.isRunning || state.isPaused) return@LaunchedEffect

        val config = RcpDefaults.configs.getValue(state.mode)

        config.reminders.forEach { reminder ->
            val last = lastSpoken[reminder.title] ?: 0
            val elapsed = state.totalSeconds - last

            if (elapsed >= reminder.intervalSeconds) {
                RcpVoice.speak(reminder.message)
                lastSpoken[reminder.title] = state.totalSeconds
            }
        }
    }

    LaunchedEffect(state.isRunning) {
        if (!state.isRunning) {
            lastSpoken.clear()
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Cronômetro RCP"
    ) {
        RcpScreen(timer = timer)
    }
}
