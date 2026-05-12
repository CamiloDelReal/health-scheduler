package com.snacks.util

import java.io.BufferedInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.LineEvent

class SystemNotifier {

    /**
     * Sends a native macOS notification banner via osascript and plays a sound.
     * The notification appears over all windows in the top-right corner.
     */
    fun notify(title: String, message: String) {
        sendMacOsNotification(title, message)
        playSound()
    }

    private fun sendMacOsNotification(title: String, message: String) {
        try {
            val safeTitle = title.replace("\"", "\\\"")
            val safeMessage = message.replace("\"", "\\\"")
            val script = """display notification "$safeMessage" with title "$safeTitle" sound name "Glass""""
            ProcessBuilder("osascript", "-e", script)
                .redirectErrorStream(true)
                .start()
        } catch (_: Exception) {
            // Fallback: AWT beep if osascript is unavailable
            java.awt.Toolkit.getDefaultToolkit().beep()
        }
    }

    private fun playSound() {
        try {
            val resource = javaClass.getResourceAsStream("/notification.wav")
            if (resource != null) {
                val audioStream = AudioSystem.getAudioInputStream(BufferedInputStream(resource))
                val clip = AudioSystem.getClip()
                clip.open(audioStream)
                clip.addLineListener { event ->
                    if (event.type == LineEvent.Type.STOP) clip.close()
                }
                clip.start()
            }
            // osascript already plays "Glass" sound, so no extra beep needed as fallback
        } catch (_: Exception) {
            // Sound already handled by the osascript notification
        }
    }
}
