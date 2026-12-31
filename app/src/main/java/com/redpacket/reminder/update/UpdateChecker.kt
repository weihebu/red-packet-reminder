package com.redpacket.reminder.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object UpdateChecker {

    const val RELEASES_PAGE_URL = "https://github.com/weihebu/red-packet-reminder/releases"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/weihebu/red-packet-reminder/releases/latest"

    suspend fun checkLatestRelease(currentVersionName: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    useCaches = false
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("Cache-Control", "no-cache")
                    setRequestProperty("Pragma", "no-cache")
                    setRequestProperty("User-Agent", "RedPacketReminder-Android/$currentVersionName")
                }

                try {
                    val code = connection.responseCode
                    if (code != HttpURLConnection.HTTP_OK) {
                        return@withContext UpdateCheckResult.Error("服务器返回状态码 $code")
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val release = parseReleaseJson(body)
                        ?: return@withContext UpdateCheckResult.Error("未解析到有效的版本信息")

                    if (isNewerVersion(release.versionName, currentVersionName)) {
                        UpdateCheckResult.UpdateAvailable(release)
                    } else {
                        UpdateCheckResult.UpToDate(currentVersionName)
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrElse { error ->
                UpdateCheckResult.Error(error.message ?: "网络连接失败，请稍后重试")
            }
        }

    fun parseReleaseJson(jsonText: String): ReleaseInfo? {
        val obj = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        val tagName = obj.optString("tag_name", "").trim()
        if (tagName.isEmpty()) return null

        val versionName = normalizeVersion(tagName)
        val htmlUrl = obj.optString("html_url", RELEASES_PAGE_URL).ifBlank { RELEASES_PAGE_URL }
        val releaseTitle = obj.optString("name", tagName).ifBlank { tagName }
        val releaseNotes = obj.optString("body", "").trim()

        var apkUrl = htmlUrl
        var apkName = "red-packet-reminder-$tagName.apk"
        var apkSize = 0L

        val assets = obj.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", htmlUrl).ifBlank { htmlUrl }
                    apkName = name
                    apkSize = asset.optLong("size", 0L)
                    break
                }
            }
        }

        return ReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            releaseTitle = releaseTitle,
            releaseNotes = releaseNotes,
            htmlUrl = htmlUrl,
            apkDownloadUrl = apkUrl,
            apkFileName = apkName,
            apkSizeBytes = apkSize
        )
    }

    fun normalizeVersion(version: String): String =
        version.trim().removePrefix("v").removePrefix("V").substringBefore("-")

    fun isNewerVersion(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = parseVersionNumbers(remoteVersion)
        val currentParts = parseVersionNumbers(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    fun buildProxyDownloadUrl(directUrl: String, proxyPrefix: String): String {
        val trimmedProxy = proxyPrefix.trim()
        if (trimmedProxy.isEmpty()) return directUrl
        val normalizedProxy = if (trimmedProxy.endsWith("/")) trimmedProxy else "$trimmedProxy/"
        return "$normalizedProxy$directUrl"
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.2f MB", mb)
    }

    private fun parseVersionNumbers(version: String): List<Int> =
        normalizeVersion(version)
            .split(".")
            .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
}
