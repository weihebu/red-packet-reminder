package com.redpacket.reminder.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.redpacket.reminder.RedPacketApp
import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.RedPacketRecord
import com.redpacket.reminder.logic.IncomingNotification
import com.redpacket.reminder.logic.NotificationMatcher
import java.util.Calendar

class RedPacketNotificationListenerService : NotificationListenerService() {

    private val matcher = NotificationMatcher()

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
        fun isNotificationAccessEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val expected = ComponentName(context, RedPacketNotificationListenerService::class.java)
            return flat.split(":").any { component ->
                ComponentName.unflattenFromString(component) == expected
            }
        }
    }
}
