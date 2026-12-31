package com.redpacket.reminder

import android.app.Application
import com.redpacket.reminder.alert.ReminderAlertManager
import com.redpacket.reminder.data.ReminderRepository

class RedPacketApp : Application() {

    lateinit var repository: ReminderRepository
        private set

    lateinit var alertManager: ReminderAlertManager
        private set

    override fun onCreate() {
        super.onCreate()
        repository = ReminderRepository(this)
        alertManager = ReminderAlertManager(this)
    }
}
