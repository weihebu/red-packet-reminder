package com.redpacket.reminder.data

enum class MonitoredApp(
    val packageName: String,
    val displayName: String,
    val defaultEnabled: Boolean = true
) {
    WECHAT("com.tencent.mm", "微信", true),
    QQ("com.tencent.mobileqq", "QQ", true),
    WECOM("com.tencent.wework", "企业微信", true),
    DINGTALK("com.alibaba.android.rimet", "钉钉", true),
    ALIPAY("com.eg.android.AlipayGphone", "支付宝", false);

    companion object {
        fun fromPackage(packageName: String): MonitoredApp? =
            entries.firstOrNull { it.packageName == packageName }

        fun defaultPackages(): Set<String> =
            entries.filter { it.defaultEnabled }.map { it.packageName }.toSet()
    }
}

enum class AppThemeMode(
    val id: String,
    val displayName: String
) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色"),
    DARK("dark", "深色");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class DirectJumpMode(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    FLOATING_CAPSULE(
        "floating_capsule",
        "悬浮窗胶囊直达",
        "顶部浮出毛玻璃胶囊，点一下进聊天，滑动可立即取消"
    ),
    SMART_DIRECT(
        "smart_direct",
        "智能直达",
        "亮屏直接跳进聊天框；锁屏弹出全屏提醒，点一下进聊天"
    );

    companion object {
        fun fromId(id: String?): DirectJumpMode =
            entries.firstOrNull { it.id == id } ?: SMART_DIRECT
    }
}

enum class AlertSoundPreset(
    val id: String,
    val displayName: String,
    val subtitle: String
) {
    COIN_CHIME("coin_chime", "清脆金币", "明亮双音叮咚，喜庆清脆"),
    CRYSTAL_BELL("crystal_bell", "水晶风铃", "空灵通透四连清音"),
    RADAR_PING("radar_ping", "雷达声呐", "简洁双脉冲探测提示"),
    URGENT_DOUBLE("urgent_double", "急促强提醒", "高穿透力双响，嘈杂环境必闻"),
    SYSTEM_NOTIFICATION("system_notification", "系统通知音", "跟随手机默认通知提示音"),
    SYSTEM_ALARM("system_alarm", "系统闹钟声", "使用手机默认闹钟铃声");

    companion object {
        fun fromId(id: String?): AlertSoundPreset =
            entries.firstOrNull { it.id == id } ?: COIN_CHIME
    }
}

data class ReminderSettings(
    val masterEnabled: Boolean = true,
    val enabledPackages: Set<String> = MonitoredApp.defaultPackages(),
    val triggerKeywords: List<String> = DEFAULT_TRIGGER_KEYWORDS,
    val ignoreKeywords: List<String> = DEFAULT_IGNORE_KEYWORDS,
    val whitelistOnlyEnabled: Boolean = false,
    val whitelistGroups: List<String> = emptyList(),
    val soundEnabled: Boolean = true,
    val alertSoundId: String = AlertSoundPreset.COIN_CHIME.id,
    val vibrationEnabled: Boolean = true,
    val ttsEnabled: Boolean = true,
    val bannerEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val themeModeId: String = AppThemeMode.SYSTEM.id,
    val directJumpModeId: String = DirectJumpMode.SMART_DIRECT.id,
    val downloadProxyPrefix: String = DEFAULT_DOWNLOAD_PROXY
) {
    val alertSoundPreset: AlertSoundPreset
        get() = AlertSoundPreset.fromId(alertSoundId)

    val themeMode: AppThemeMode
        get() = AppThemeMode.fromId(themeModeId)

    val directJumpMode: DirectJumpMode
        get() = DirectJumpMode.fromId(directJumpModeId)

    companion object {
        const val DEFAULT_DOWNLOAD_PROXY = "https://gh-proxy.com/"

        val PRESET_DOWNLOAD_PROXIES = listOf(
            "https://gh-proxy.com/",
            "https://ghfast.top/"
        )

        val DEFAULT_TRIGGER_KEYWORDS = listOf(
            "[微信红包]",
            "[QQ红包]",
            "[拼手气红包]",
            "发了一个红包",
            "红包"
        )
        val DEFAULT_IGNORE_KEYWORDS = listOf(
            "优惠券",
            "营销",
            "广告"
        )
    }
}

data class RedPacketRecord(
    val id: Long,
    val packageName: String,
    val appName: String,
    val title: String,
    val content: String,
    val matchedKeyword: String,
    val timestampMillis: Long
)
