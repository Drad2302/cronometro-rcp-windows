import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class RcpMode(val label: String) {
    ADULTO_ACLS("Adulto ACLS"),
    PEDIATRICO_PALS("Pediátrico PALS"),
    NEONATAL("Neonatal")
}

enum class CompressionPattern(
    val label: String,
    val compressions: Int,
    val ventilations: Int,
    val isContinuous: Boolean
) {
    RATIO_30_2("30 compressões / 2 ventilações", 30, 2, false),
    RATIO_15_2("15 compressões / 2 ventilações", 15, 2, false),
    RATIO_3_1("3 compressões / 1 ventilação", 3, 1, false),
    CONTINUOUS("Compressões contínuas", 0, 0, true)
}

enum class RcpEventType(val label: String) {
    CHOQUE("Choque"),
    ADRENALINA("Adrenalina"),
    AMIODARONA("Amiodarona"),
    OUTRO_ANTIARRITMICO("Outro antiarrítmico"),
    VERIFICAR_RITMO("Verificar ritmo"),
    TROCAR_COMPRESSOR("Trocar compressor"),
    INTUBACAO("Intubação"),
    ACESSO("Acesso"),
    PERSONALIZADO("Personalizado")
}

data class RcpEvent(
    val type: RcpEventType,
    val customTitle: String?,
    val elapsedSeconds: Int,
    val cycle: Int
)

data class ReminderConfig(
    val title: String,
    val intervalSeconds: Int,
    val message: String
)

data class ModeConfig(
    val mode: RcpMode,
    val cycleSeconds: Int,
    val bpm: Int,
    val pattern: CompressionPattern,
    val reminders: List<ReminderConfig>
)

data class RcpState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val mode: RcpMode = RcpMode.ADULTO_ACLS,
    val cycle: Int = 1,
    val cycleRemainingSeconds: Int = 120,
    val totalSeconds: Int = 0,
    val phase: String = "Pronto",
    val events: List<RcpEvent> = emptyList()
)

object RcpDefaults {
    val configs = mapOf(
        RcpMode.ADULTO_ACLS to ModeConfig(
            mode = RcpMode.ADULTO_ACLS,
            cycleSeconds = 120,
            bpm = 110,
            pattern = CompressionPattern.RATIO_30_2,
            reminders = listOf(
                ReminderConfig("Adrenalina", 240, "Momento de aplicar adrenalina."),
                ReminderConfig("Verificar ritmo", 120, "Verificar ritmo."),
                ReminderConfig("Trocar compressor", 120, "Trocar o compressor.")
            )
        ),
        RcpMode.PEDIATRICO_PALS to ModeConfig(
            mode = RcpMode.PEDIATRICO_PALS,
            cycleSeconds = 120,
            bpm = 110,
            pattern = CompressionPattern.RATIO_15_2,
            reminders = listOf(
                ReminderConfig("Adrenalina", 240, "Momento de aplicar adrenalina pediátrica."),
                ReminderConfig("Verificar ritmo", 120, "Verificar ritmo."),
                ReminderConfig("Trocar compressor", 120, "Trocar o compressor.")
            )
        ),
        RcpMode.NEONATAL to ModeConfig(
            mode = RcpMode.NEONATAL,
            cycleSeconds = 60,
            bpm = 120,
            pattern = CompressionPattern.RATIO_3_1,
            reminders = listOf(
                ReminderConfig("Adrenalina", 240, "Momento de avaliar adrenalina neonatal."),
                ReminderConfig("Verificar ritmo", 60, "Reavaliar frequência cardíaca e ritmo."),
                ReminderConfig("Trocar compressor", 120, "Trocar o compressor.")
            )
        )
    )
}

class RcpTimer {
    private val _state = MutableStateFlow(RcpState())
    val state: StateFlow<RcpState> = _state.asStateFlow()

    fun selectMode(mode: RcpMode) {
        val config = RcpDefaults.configs.getValue(mode)
        _state.value = RcpState(
            mode = mode,
            cycleRemainingSeconds = config.cycleSeconds
        )
    }

    fun start() {
        _state.value = _state.value.copy(
            isRunning = true,
            isPaused = false,
            phase = "Compressões"
        )
    }

    fun pause() {
        _state.value = _state.value.copy(isPaused = true, phase = "Pausado")
    }

    fun resume() {
        _state.value = _state.value.copy(isPaused = false, phase = "Compressões")
    }

    fun stop() {
        _state.value = RcpState(mode = _state.value.mode)
    }

    fun registerEvent(type: RcpEventType, customTitle: String? = null) {
        val current = _state.value
        val event = RcpEvent(
            type = type,
            customTitle = customTitle,
            elapsedSeconds = current.totalSeconds,
            cycle = current.cycle
        )

        _state.value = current.copy(
            events = listOf(event) + current.events
        )
    }

    fun tick() {
        val current = _state.value
        if (!current.isRunning || current.isPaused) return

        val config = RcpDefaults.configs.getValue(current.mode)
        val nextRemaining = current.cycleRemainingSeconds - 1
        val nextTotal = current.totalSeconds + 1

        if (nextRemaining <= 0) {
            _state.value = current.copy(
                cycle = current.cycle + 1,
                cycleRemainingSeconds = config.cycleSeconds,
                totalSeconds = nextTotal,
                phase = "Verificar ritmo"
            )
        } else {
            _state.value = current.copy(
                cycleRemainingSeconds = nextRemaining,
                totalSeconds = nextTotal
            )
        }
    }
}
