package com.redpacket.reminder.logic

import com.redpacket.reminder.data.MonitoredApp
import com.redpacket.reminder.data.ReminderSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationMatcherTest {

    @Test
    fun matchesWeChatRedPacketNotification() {
        val matcher = NotificationMatcher()
        val settings = ReminderSettings()
        val result = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.WECHAT.packageName,
                title = "相亲相爱一家人",
                content = "张三: [微信红包] 恭喜发财，大吉大利",
                currentHourOfDay = 12,
                timestampMillis = 10_000L
            ),
            settings
        )
        assertTrue(result.matched)
        assertEquals("[微信红包]", result.matchedKeyword)
    }

    @Test
    fun ignoresUnmonitoredPackage() {
        val matcher = NotificationMatcher()
        val settings = ReminderSettings(enabledPackages = setOf(MonitoredApp.WECHAT.packageName))
        val result = matcher.match(
            IncomingNotification(
                packageName = "com.example.other",
                title = "群聊",
                content = "[微信红包] 抢红包啦",
                currentHourOfDay = 12,
                timestampMillis = 10_000L
            ),
            settings
        )
        assertFalse(result.matched)
        assertEquals("package_not_monitored", result.reason)
    }

    @Test
    fun respectsIgnoreKeywords() {
        val matcher = NotificationMatcher()
        val settings = ReminderSettings()
        val result = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.WECHAT.packageName,
                title = "商城促销",
                content = "领取红包优惠券立减50元",
                currentHourOfDay = 14,
                timestampMillis = 10_000L
            ),
            settings
        )
        assertFalse(result.matched)
        assertTrue(result.reason.orEmpty().startsWith("ignored_keyword"))
    }

    @Test
    fun respectsOvernightQuietHours() {
        assertTrue(NotificationMatcher.isInQuietHours(hourOfDay = 23, startHour = 23, endHour = 7))
        assertTrue(NotificationMatcher.isInQuietHours(hourOfDay = 2, startHour = 23, endHour = 7))
        assertFalse(NotificationMatcher.isInQuietHours(hourOfDay = 7, startHour = 23, endHour = 7))
        assertFalse(NotificationMatcher.isInQuietHours(hourOfDay = 15, startHour = 23, endHour = 7))
    }

    @Test
    fun suppressesDuplicateWithinCooldownWindow() {
        val matcher = NotificationMatcher(cooldownMillis = 2_000L)
        val settings = ReminderSettings()
        val first = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.QQ.packageName,
                title = "同学群",
                content = "[QQ红包] 拼手气红包",
                currentHourOfDay = 10,
                timestampMillis = 1_000L
            ),
            settings
        )
        val duplicate = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.QQ.packageName,
                title = "同学群",
                content = "[QQ红包] 拼手气红包",
                currentHourOfDay = 10,
                timestampMillis = 2_500L
            ),
            settings
        )
        val afterCooldown = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.QQ.packageName,
                title = "同学群",
                content = "[QQ红包] 拼手气红包",
                currentHourOfDay = 10,
                timestampMillis = 3_500L
            ),
            settings
        )

        assertTrue(first.matched)
        assertFalse(duplicate.matched)
        assertEquals("duplicate_cooldown", duplicate.reason)
        assertTrue(afterCooldown.matched)
    }

    @Test
    fun enforcesVipGroupWhitelistWhenEnabled() {
        val matcher = NotificationMatcher()
        val settings = ReminderSettings(
            whitelistOnlyEnabled = true,
            whitelistGroups = listOf("某某科技", "核心部门群")
        )

        val companyHit = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.WECHAT.packageName,
                title = "2027某某科技全体大群(386)",
                content = "老板: [微信红包] 新年快乐",
                currentHourOfDay = 20,
                timestampMillis = 10_000L
            ),
            settings
        )
        val otherGroup = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.WECHAT.packageName,
                title = "高中同学群",
                content = "小王: [微信红包] 拼手气",
                currentHourOfDay = 20,
                timestampMillis = 15_000L
            ),
            settings
        )
        val emptyWhitelist = matcher.match(
            IncomingNotification(
                packageName = MonitoredApp.WECHAT.packageName,
                title = "2027某某科技全体大群(386)",
                content = "老板: [微信红包] 新年快乐",
                currentHourOfDay = 20,
                timestampMillis = 20_000L
            ),
            settings.copy(whitelistGroups = emptyList())
        )

        assertTrue(companyHit.matched)
        assertFalse(otherGroup.matched)
        assertEquals("not_in_whitelist", otherGroup.reason)
        assertFalse(emptyWhitelist.matched)
        assertEquals("not_in_whitelist", emptyWhitelist.reason)
    }
}
