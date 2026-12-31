package com.redpacket.reminder.service

import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.redpacket.reminder.RedPacketApp
import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.logic.IncomingNotification
import com.redpacket.reminder.logic.NotificationMatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

class RedPacketNotificationListenerService : NotificationListenerService() {

    private val matcher = NotificationMatcher()

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _isConnected.value = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        val pkg = statusBarNotification.packageName ?: return
        if (pkg == applicationContext.packageName) return

        val extras = statusBarNotification.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().trim()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().trim()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty().trim()
        val ticker = statusBarNotification.notification?.tickerText?.toString().orEmpty().trim()

        val content = listOf(bigText, text, ticker)
            .firstOrNull { it.isNotBlank() }
            .orEmpty()

        val app = applicationContext as? RedPacketApp ?: return
        val settings = app.repository.settings.value
        val now = System.currentTimeMillis()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        val result = matcher.match(
            notification = IncomingNotification(
                packageName = pkg,
                title = title,
                content = content,
                currentHourOfDay = hour,
                timestampMillis = now
            ),
            settings = settings
        )

        if (!result.matched) return

        val appName = MonitoredApp.fromPackage(pkg)?.displayName ?: pkg
        app.repository.addRecord(
            RedPacketRecord(
                id = now,
                packageName = pkg,
                appName = appName,
                title = title.ifBlank { appName },
                content = content,
                matchedKeyword = result.matchedKeyword.orEmpty(),
                timestampMillis = now
            )
        )

        app.alertManager.triggerAlert(
            appName = appName,
            title = title,
            content = content,
            settings = settings,
            contentIntent = statusBarNotification.notification?.contentIntent
        )
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        fun isNotificationAccessEnabled(context: Context): Boolean {
            val component = ComponentName(context, RedPacketNotificationListenerService::class.java)
            val manager = context.getSystemService(NotificationManager::class.java)
            val grantedByManager = runCatching {
                manager?.isNotificationListenerAccessGranted(component) == true
            }.getOrDefault(false)
            if (grantedByManager) return true

            val enabledPackages = runCatching {
                NotificationManagerCompat.getEnabledListenerPackages(context)
            }.getOrDefault(emptySet())
            return context.packageName in enabledPackages
        }
    }
}
