import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.LineEvent
import kotlin.math.PI
import kotlin.math.sin

object RcpAudio {
    private const val SAMPLE_RATE = 22050

    fun playClick(frequencyHz: Double = 1320.0, durationMs: Int = 60, volume: Double = 0.8) {
        val sampleCount = (SAMPLE_RATE * durationMs / 1000.0).toInt()
        val audioData = ByteArray(sampleCount * 2)

        for (i in 0 until sampleCount) {
            val time = i.toDouble() / SAMPLE_RATE
            val decay = Math.exp(-time * 30.0)
            val wave = sin(2.0 * PI * frequencyHz * time) * decay * volume
            val sample = (wave * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767)

            audioData[i * 2] = (sample and 0xFF).toByte()
            audioData[i * 2 + 1] = ((sample shr 8) and 0xFF).toByte()
        }

        val format = AudioFormat(
            SAMPLE_RATE.toFloat(),
            16,
            1,
            true,
            false
        )

        try {
            val line = AudioSystem.getSourceDataLine(format)
            line.open(format)
            line.start()
            line.write(audioData, 0, audioData.size)
            line.drain()
            line.stop()
            line.close()
        } catch (_: Exception) {
        }
    }

    fun playCompression() {
        playClick(frequencyHz = 1320.0, durationMs = 60)
    }

    fun playVentilation() {
        playClick(frequencyHz = 820.0, durationMs = 90)
    }

    fun playCycleAlarm() {
        playClick(frequencyHz = 880.0, durationMs = 150)
        Thread.sleep(80)
        playClick(frequencyHz = 1046.5, durationMs = 150)
        Thread.sleep(80)
        playClick(frequencyHz = 1318.5, durationMs = 150)
    }
}
