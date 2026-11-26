import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.delay

fun main() = application {
    val timer = remember { RcpTimer() }
    val state by timer.state.collectAsState()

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

    Window(
        onCloseRequest = ::exitApplication,
        title = "Cronômetro RCP"
    ) {
        RcpScreen(timer = timer)
    }
}
