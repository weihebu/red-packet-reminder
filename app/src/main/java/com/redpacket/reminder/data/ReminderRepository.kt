package com.redpacket.reminder.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class ReminderRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    private val _history = MutableStateFlow(loadHistory())
    val history: StateFlow<List<RedPacketRecord>> = _history.asStateFlow()

    fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        saveSettings(updated)
    }

    fun addRecord(record: RedPacketRecord) {
        val updated = (listOf(record) + _history.value).take(MAX_HISTORY_SIZE)
        _history.value = updated
        saveHistory(updated)
    }

    fun clearHistory() {
        _history.value = emptyList()
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    private fun loadSettings(): ReminderSettings {
        val enabledPackages = prefs.getStringSet(KEY_ENABLED_PACKAGES, null)
            ?.toSet()
            ?: MonitoredApp.defaultPackages()

        val triggerKeywords = prefs.getString(KEY_TRIGGER_KEYWORDS, null)
            ?.split(KEYWORD_DELIMITER)
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: ReminderSettings.DEFAULT_TRIGGER_KEYWORDS

        val ignoreKeywords = prefs.getString(KEY_IGNORE_KEYWORDS, null)
            ?.split(KEYWORD_DELIMITER)
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: ReminderSettings.DEFAULT_IGNORE_KEYWORDS

        val whitelistGroups = prefs.getString(KEY_WHITELIST_GROUPS, null)
            ?.split(KEYWORD_DELIMITER)
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        val proxyPrefix = prefs.getString(KEY_DOWNLOAD_PROXY, null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: ReminderSettings.DEFAULT_DOWNLOAD_PROXY

        val alertSoundId = prefs.getString(KEY_ALERT_SOUND_ID, null)
            ?: AlertSoundPreset.COIN_CHIME.id

        val themeModeId = prefs.getString(KEY_THEME_MODE_ID, null)
            ?: AppThemeMode.SYSTEM.id

        val directJumpModeId = DirectJumpMode.fromId(
            prefs.getString(KEY_DIRECT_JUMP_MODE_ID, null)
        ).id

        return ReminderSettings(
            masterEnabled = prefs.getBoolean(KEY_MASTER_ENABLED, true),
            enabledPackages = enabledPackages,
            triggerKeywords = triggerKeywords,
            ignoreKeywords = ignoreKeywords,
            whitelistOnlyEnabled = prefs.getBoolean(KEY_WHITELIST_ONLY_ENABLED, false),
            whitelistGroups = whitelistGroups,
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            alertSoundId = alertSoundId,
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
            ttsEnabled = prefs.getBoolean(KEY_TTS_ENABLED, true),
            bannerEnabled = prefs.getBoolean(KEY_BANNER_ENABLED, true),
            quietHoursEnabled = prefs.getBoolean(KEY_QUIET_HOURS_ENABLED, false),
            quietStartHour = prefs.getInt(KEY_QUIET_START_HOUR, 23).coerceIn(0, 23),
            quietEndHour = prefs.getInt(KEY_QUIET_END_HOUR, 7).coerceIn(0, 23),
            themeModeId = themeModeId,
            directJumpModeId = directJumpModeId,
            downloadProxyPrefix = proxyPrefix
        )
    }

    private fun saveSettings(settings: ReminderSettings) {
        prefs.edit()
            .putBoolean(KEY_MASTER_ENABLED, settings.masterEnabled)
            .putStringSet(KEY_ENABLED_PACKAGES, settings.enabledPackages)
            .putString(KEY_TRIGGER_KEYWORDS, settings.triggerKeywords.joinToString(KEYWORD_DELIMITER))
            .putString(KEY_IGNORE_KEYWORDS, settings.ignoreKeywords.joinToString(KEYWORD_DELIMITER))
            .putBoolean(KEY_WHITELIST_ONLY_ENABLED, settings.whitelistOnlyEnabled)
            .putString(KEY_WHITELIST_GROUPS, settings.whitelistGroups.joinToString(KEYWORD_DELIMITER))
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putString(KEY_ALERT_SOUND_ID, settings.alertSoundId)
            .putBoolean(KEY_VIBRATION_ENABLED, settings.vibrationEnabled)
            .putBoolean(KEY_TTS_ENABLED, settings.ttsEnabled)
            .putBoolean(KEY_BANNER_ENABLED, settings.bannerEnabled)
            .putBoolean(KEY_QUIET_HOURS_ENABLED, settings.quietHoursEnabled)
            .putInt(KEY_QUIET_START_HOUR, settings.quietStartHour)
            .putInt(KEY_QUIET_END_HOUR, settings.quietEndHour)
            .putString(KEY_THEME_MODE_ID, settings.themeModeId)
            .putString(KEY_DIRECT_JUMP_MODE_ID, settings.directJumpModeId)
            .putString(KEY_DOWNLOAD_PROXY, settings.downloadProxyPrefix)
            .apply()
    }

    private fun loadHistory(): List<RedPacketRecord> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        RedPacketRecord(
                            id = obj.optLong("id", i.toLong()),
                            packageName = obj.optString("packageName", ""),
                            appName = obj.optString("appName", ""),
                            title = obj.optString("title", ""),
                            content = obj.optString("content", ""),
                            matchedKeyword = obj.optString("matchedKeyword", ""),
                            timestampMillis = obj.optLong("timestampMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveHistory(records: List<RedPacketRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject().apply {
                    put("id", record.id)
                    put("packageName", record.packageName)
                    put("appName", record.appName)
                    put("title", record.title)
                    put("content", record.content)
                    put("matchedKeyword", record.matchedKeyword)
                    put("timestampMillis", record.timestampMillis)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "red_packet_reminder_prefs"
        private const val KEY_MASTER_ENABLED = "master_enabled"
        private const val KEY_ENABLED_PACKAGES = "enabled_packages"
        private const val KEY_TRIGGER_KEYWORDS = "trigger_keywords"
        private const val KEY_IGNORE_KEYWORDS = "ignore_keywords"
        private const val KEY_WHITELIST_ONLY_ENABLED = "whitelist_only_enabled"
        private const val KEY_WHITELIST_GROUPS = "whitelist_groups"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_ALERT_SOUND_ID = "alert_sound_id"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_TTS_ENABLED = "tts_enabled"
        private const val KEY_BANNER_ENABLED = "banner_enabled"
        private const val KEY_QUIET_HOURS_ENABLED = "quiet_hours_enabled"
        private const val KEY_QUIET_START_HOUR = "quiet_start_hour"
        private const val KEY_QUIET_END_HOUR = "quiet_end_hour"
        private const val KEY_THEME_MODE_ID = "theme_mode_id"
        private const val KEY_DIRECT_JUMP_MODE_ID = "direct_jump_mode_id"
        private const val KEY_DOWNLOAD_PROXY = "download_proxy_prefix"
        private const val KEY_HISTORY = "history"
        private const val KEYWORD_DELIMITER = "\n"
        private const val MAX_HISTORY_SIZE = 100
    }
}
