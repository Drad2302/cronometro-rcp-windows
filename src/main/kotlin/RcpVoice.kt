import java.io.File

object RcpVoice {
    fun speak(text: String) {
        if (text.isBlank()) return

        try {
            val safeText = text
                .replace("\"", "'")
                .replace("\n", " ")
                .replace("\r", " ")

            val command = """
                Add-Type -AssemblyName System.Speech;
                ${'$'}voice = New-Object System.Speech.Synthesis.SpeechSynthesizer;
                ${'$'}voice.SelectVoice((Get-Culture).Name);
                ${'$'}voice.Speak("$safeText");
            """.trimIndent()

            val process = ProcessBuilder(
                "powershell",
                "-NoProfile",
                "-ExecutionPolicy",
                "Bypass",
                "-Command",
                command
            ).start()

            process.waitFor()
        } catch (_: Exception) {
        }
    }
}
