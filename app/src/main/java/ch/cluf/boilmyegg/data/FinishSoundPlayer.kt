package ch.cluf.boilmyegg.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import androidx.annotation.RawRes

/**
 * Lecture des sonneries de fin de cuisson sur le canal alarme : sons intégrés
 * (MediaPlayer, une fois) et sonneries système / téléphone (RingtoneManager).
 * Une URI devenue invalide ou un échec de lecture retombe sur le son de poule
 * par défaut, puis sur l'alarme système.
 */
class FinishSoundPlayer(context: Context) {

    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var ringtone: Ringtone? = null

    fun play(sound: FinishSound, phoneUri: String?): Boolean {
        val started = when (sound) {
            FinishSound.PHONE -> playRingtoneUri(phoneUri)
            FinishSound.SYSTEM -> playSystemDefault()
            else -> sound.rawRes?.let(::playRaw) == true
        }
        if (started) return true

        // Repli : son par défaut de l'app, puis alarme système.
        return when (sound) {
            FinishSound.PHONE -> {
                val defaultRaw = FinishSound.CHICKEN.rawRes
                if (defaultRaw != null && playRaw(defaultRaw)) true else playSystemDefault()
            }
            FinishSound.SYSTEM -> false
            else -> playSystemDefault()
        }
    }

    /** Joue une ressource brute une fois ; false si échec. */
    fun playRaw(@RawRes resId: Int): Boolean {
        stop()
        var player: MediaPlayer? = null
        return try {
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(ALARM_ATTRIBUTES)
            val afd = appContext.resources.openRawResourceFd(resId)
            try {
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            } finally {
                afd.close()
            }
            mp.setOnCompletionListener { completed ->
                runCatching { completed.release() }
                if (mediaPlayer === completed) {
                    mediaPlayer = null
                }
            }
            mp.prepare()
            mp.start()
            mediaPlayer = mp
            true
        } catch (e: Exception) {
            runCatching { player?.release() }
            false
        }
    }

    /** Joue une URI de sonnerie (système ou téléphone) ; false si invalide. */
    fun playRingtoneUri(uriString: String?): Boolean {
        val normalized = FinishSoundPreferences.normalizePhoneUri(uriString) ?: return false
        val uri = runCatching { Uri.parse(normalized) }.getOrNull() ?: return false
        return playRingtone(uri)
    }

    fun playSystemDefault(): Boolean {
        stop()
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return false
        return playRingtone(uri)
    }

    private fun playRingtone(uri: Uri): Boolean {
        stop()
        return try {
            val tone = RingtoneManager.getRingtone(appContext, uri) ?: return false
            tone.audioAttributes = ALARM_ATTRIBUTES
            ringtone = tone
            tone.play()
            true
        } catch (e: Exception) {
            stop()
            false
        }
    }

    fun stop() {
        mediaPlayer?.let { player ->
            runCatching { player.stop() }
            runCatching { player.release() }
        }
        mediaPlayer = null
        ringtone?.let { tone ->
            runCatching { tone.stop() }
        }
        ringtone = null
    }

    companion object {
        private val ALARM_ATTRIBUTES: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }
}
