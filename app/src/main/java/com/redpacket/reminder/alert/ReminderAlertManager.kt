package com.redpacket.reminder.alert

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.redpacket.reminder.MainActivity
import com.redpacket.reminder.R
import com.redpacket.reminder.data.ReminderSettings
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

class ReminderAlertManager(context: Context) {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val notificationIdCounter = AtomicInteger(1000)

    @Volatile
    private var ttsReady = false
    private var tts: TextToSpeech? = null
    private var activeRingtone: Ringtone? = null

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
            playAlertSound()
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
    }

    private fun playAlertSound() {
        handler.post {
            runCatching {
                activeRingtone?.stop()
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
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
                    }, 3_500L)
                }
            }
        }
    }

    private fun triggerVibration() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(VibratorManager::class.java)
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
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
            .setSmallIcon(R.drawable.ic_launcher_foreground)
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
        runCatching { activeRingtone?.stop() }
        runCatching { tts?.shutdown() }
    }

    companion object {
        const val CHANNEL_ID = "red_packet_urgent_alert"
    }
}
