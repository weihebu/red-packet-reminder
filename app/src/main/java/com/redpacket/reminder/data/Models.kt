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

data class ReminderSettings(
    val masterEnabled: Boolean = true,
    val enabledPackages: Set<String> = MonitoredApp.defaultPackages(),
    val triggerKeywords: List<String> = DEFAULT_TRIGGER_KEYWORDS,
    val ignoreKeywords: List<String> = DEFAULT_IGNORE_KEYWORDS,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val ttsEnabled: Boolean = true,
    val bannerEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val dynamicColorEnabled: Boolean = false,
    val downloadProxyPrefix: String = DEFAULT_DOWNLOAD_PROXY
) {
    companion object {
        const val DEFAULT_DOWNLOAD_PROXY = "https://gh-proxy.com/"

        val PRESET_DOWNLOAD_PROXIES = listOf(
            "https://gh-proxy.com/",
            "https://ghfast.top/",
            "https://mirror.ghproxy.com/"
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
