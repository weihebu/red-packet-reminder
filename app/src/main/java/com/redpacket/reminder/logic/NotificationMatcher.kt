package com.redpacket.reminder.logic

import com.redpacket.reminder.data.ReminderSettings

data class IncomingNotification(
    val packageName: String,
    val title: String,
    val content: String,
    val currentHourOfDay: Int,
    val timestampMillis: Long
)

data class MatchResult(
    val matched: Boolean,
    val matchedKeyword: String? = null,
    val reason: String? = null
)

class NotificationMatcher(
    private val cooldownMillis: Long = 2_000L
) {
    private val recentFingerprints = LinkedHashMap<String, Long>()

    fun match(
        notification: IncomingNotification,
        settings: ReminderSettings
    ): MatchResult {
        if (!settings.masterEnabled) {
            return MatchResult(false, reason = "master_disabled")
        }

        if (notification.packageName !in settings.enabledPackages) {
            return MatchResult(false, reason = "package_not_monitored")
        }

        if (settings.quietHoursEnabled && isInQuietHours(
                hourOfDay = notification.currentHourOfDay,
                startHour = settings.quietStartHour,
                endHour = settings.quietEndHour
            )
        ) {
            return MatchResult(false, reason = "quiet_hours")
        }

        val combined = "${notification.title} ${notification.content}".trim()
        if (combined.isEmpty()) {
            return MatchResult(false, reason = "empty_content")
        }

        if (settings.whitelistOnlyEnabled) {
            val activeWhitelist = settings.whitelistGroups
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (activeWhitelist.isEmpty() || activeWhitelist.none { combined.contains(it, ignoreCase = true) }) {
                return MatchResult(false, reason = "not_in_whitelist")
            }
        }

        val ignored = settings.ignoreKeywords
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .firstOrNull { combined.contains(it, ignoreCase = true) }
        if (ignored != null) {
            return MatchResult(false, reason = "ignored_keyword:$ignored")
        }

        val matchedKeyword = settings.triggerKeywords
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .firstOrNull { combined.contains(it, ignoreCase = true) }
            ?: return MatchResult(false, reason = "no_keyword_match")

        val fingerprint = "${notification.packageName}|${notification.title}|${notification.content}"
        synchronized(recentFingerprints) {
            val lastSeen = recentFingerprints[fingerprint]
            if (lastSeen != null && notification.timestampMillis - lastSeen < cooldownMillis) {
                return MatchResult(false, reason = "duplicate_cooldown")
            }
            recentFingerprints[fingerprint] = notification.timestampMillis
            if (recentFingerprints.size > 64) {
                val oldestKey = recentFingerprints.keys.firstOrNull()
                if (oldestKey != null) {
                    recentFingerprints.remove(oldestKey)
                }
            }
        }

        return MatchResult(matched = true, matchedKeyword = matchedKeyword)
    }

    companion object {
        fun isInQuietHours(hourOfDay: Int, startHour: Int, endHour: Int): Boolean {
            if (startHour == endHour) return false
            return if (startHour < endHour) {
                hourOfDay in startHour until endHour
            } else {
                hourOfDay >= startHour || hourOfDay < endHour
            }
        }
    }
}
