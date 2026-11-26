import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.delay

fun main() = application {
    val timer = remember { RcpTimer() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            timer.tick()
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Cronômetro RCP"
    ) {
        RcpScreen(timer = timer)
    }
}
