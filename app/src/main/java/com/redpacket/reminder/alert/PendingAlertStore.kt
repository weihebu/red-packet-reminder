package com.redpacket.reminder.alert

import android.app.PendingIntent

data class PendingRedPacketAlert(
    val appName: String,
    val title: String,
    val content: String,
    val contentIntent: PendingIntent?,
    val timestampMillis: Long = System.currentTimeMillis()
)

object PendingAlertStore {
    @Volatile
    var latest: PendingRedPacketAlert? = null
}
