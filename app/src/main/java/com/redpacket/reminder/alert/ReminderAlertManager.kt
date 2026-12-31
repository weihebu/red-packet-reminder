package com.redpacket.reminder.alert

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.redpacket.reminder.MainActivity
import com.redpacket.reminder.R
import com.redpacket.reminder.data.AlertSoundPreset
import com.redpacket.reminder.data.ReminderSettings
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

class ReminderAlertManager(context: Context) {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val notificationIdCounter = AtomicInteger(1000)
    private val floatingCapsuleManager = FloatingCapsuleManager(appContext)

    @Volatile
    private var ttsReady = false
    private var tts: TextToSpeech? = null
    private var activeRingtone: Ringtone? = null
    private var activeMediaPlayer: MediaPlayer? = null

    init {
        ensureNotificationChannel()
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.CHINA)
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    fun ensureNotificationChannel() {
        val manager = appContext.getSystemService(NotificationManager::class.java) ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            appContext.getString(R.string.channel_red_packet_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = appContext.getString(R.string.channel_red_packet_desc)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 280, 120, 280)
            setBypassDnd(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun triggerAlert(
        appName: String,
        title: String,
        content: String,
        settings: ReminderSettings,
        contentIntent: PendingIntent? = null
    ) {
        if (settings.soundEnabled) {
            playAlertSound(settings.alertSoundPreset)
        }
        if (settings.vibrationEnabled) {
            triggerVibration()
        }
        if (settings.ttsEnabled) {
            val sender = title.takeIf { it.isNotBlank() } ?: appName
            speak("来红包了，来自$sender")
        }
        if (settings.bannerEnabled) {
            postHighPriorityNotification(appName, title, content, contentIntent)
        }
        handleDirectJump(appName, title, content, settings, contentIntent)
    }

    private fun handleDirectJump(
        appName: String,
        title: String,
        content: String,
        settings: ReminderSettings,
        contentIntent: PendingIntent?
    ) {
        when (settings.directJumpMode) {
            com.redpacket.reminder.data.DirectJumpMode.NOTIFY_ONLY -> Unit
            com.redpacket.reminder.data.DirectJumpMode.FLOATING_CAPSULE -> {
                floatingCapsuleManager.show(
                    appName = appName,
                    title = title,
                    content = content,
                    contentIntent = contentIntent
                )
            }
            com.redpacket.reminder.data.DirectJumpMode.AUTO_JUMP -> {
                val powerManager = appContext.getSystemService(android.os.PowerManager::class.java)
                val keyguardManager = appContext.getSystemService(android.app.KeyguardManager::class.java)
                val isScreenUnlocked = (powerManager?.isInteractive == true) &&
                    (keyguardManager?.isKeyguardLocked != true)

                if (contentIntent != null && isScreenUnlocked) {
                    val jumped = FloatingCapsuleManager.sendPendingIntentSafely(contentIntent)
                    if (!jumped) {
                        floatingCapsuleManager.show(
                            appName = appName,
                            title = title,
                            content = content,
                            contentIntent = contentIntent
                        )
                    }
                } else if (contentIntent != null) {
                    floatingCapsuleManager.show(
                        appName = appName,
                        title = title,
                        content = content,
                        contentIntent = contentIntent
                    )
                }
            }
        }
    }

    fun previewSound(preset: AlertSoundPreset) {
        playAlertSound(preset)
    }

    private fun playAlertSound(preset: AlertSoundPreset) {
        handler.post {
            stopActiveAudio()
            val rawResId = when (preset) {
                AlertSoundPreset.COIN_CHIME -> R.raw.sound_coin_chime
                AlertSoundPreset.CRYSTAL_BELL -> R.raw.sound_crystal_bell
                AlertSoundPreset.RADAR_PING -> R.raw.sound_radar_ping
                AlertSoundPreset.URGENT_DOUBLE -> R.raw.sound_urgent_double
                AlertSoundPreset.SYSTEM_NOTIFICATION,
                AlertSoundPreset.SYSTEM_ALARM -> null
            }

            if (rawResId != null) {
                playRawResource(rawResId)
            } else {
                val type = if (preset == AlertSoundPreset.SYSTEM_ALARM) {
                    RingtoneManager.TYPE_ALARM
                } else {
                    RingtoneManager.TYPE_NOTIFICATION
                }
                playSystemRingtone(type)
            }
        }
    }

    private fun playRawResource(rawResId: Int) {
        runCatching {
            val afd = appContext.resources.openRawResourceFd(rawResId) ?: return
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (activeMediaPlayer === mp) {
                        activeMediaPlayer = null
                    }
                }
                prepare()
                start()
            }
            activeMediaPlayer = player
        }
    }

    private fun playSystemRingtone(type: Int) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(type)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(appContext, uri)
            if (ringtone != null) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                ringtone.play()
                activeRingtone = ringtone
                handler.postDelayed({
                    runCatching {
                        if (ringtone.isPlaying) ringtone.stop()
                    }
                }, 3_200L)
            }
        }
    }

    private fun stopActiveAudio() {
        runCatching { activeRingtone?.stop() }
        activeRingtone = null
        runCatching {
            activeMediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        activeMediaPlayer = null
    }

    private fun triggerVibration() {
        runCatching {
            val manager = appContext.getSystemService(VibratorManager::class.java)
            val vibrator = manager?.defaultVibrator ?: return
            if (!vibrator.hasVibrator()) return

            val timings = longArrayOf(0, 260, 110, 260, 110, 360)
            val amplitudes = intArrayOf(0, 220, 0, 240, 0, 255)
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(timings, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
            vibrator.vibrate(effect)
        }
    }

    private fun speak(text: String) {
        if (!ttsReady) return
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "red_packet_${System.currentTimeMillis()}")
        }
    }

    private fun postHighPriorityNotification(
        appName: String,
        title: String,
        content: String,
        originalIntent: PendingIntent?
    ) {
        if (ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val fallbackIntent = PendingIntent.getActivity(
            appContext,
            0,
            Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationTitle = if (title.isNotBlank()) {
            "🧧 $appName 来红包了 · $title"
        } else {
            "🧧 $appName 来红包了"
        }

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_envelope)
            .setContentTitle(notificationTitle)
            .setContentText(content.ifBlank { "快点击查看红包消息" })
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(originalIntent ?: fallbackIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext)
                .notify(notificationIdCounter.incrementAndGet(), notification)
        }
    }

    fun shutdown() {
        stopActiveAudio()
        runCatching { tts?.shutdown() }
    }

    companion object {
        const val CHANNEL_ID = "red_packet_urgent_alert"
    }
}
