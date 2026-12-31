package com.redpacket.reminder.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun comparesSemanticVersionsCorrectly() {
        assertTrue(UpdateChecker.isNewerVersion("v1.2.1", "1.2.0"))
        assertTrue(UpdateChecker.isNewerVersion("2.0.0", "1.9.9"))
        assertTrue(UpdateChecker.isNewerVersion("v1.2.0", "1.2.0-debug").not())
        assertFalse(UpdateChecker.isNewerVersion("v1.2.0", "1.2.0"))
        assertFalse(UpdateChecker.isNewerVersion("v1.1.9", "1.2.0"))
    }

    @Test
    fun buildsProxyDownloadUrlWithTrailingSlashHandling() {
        val direct = "https://github.com/weihebu/red-packet-reminder/releases/download/v1.2.0/red-packet-reminder-v1.2.0.apk"
        assertEquals(
            "https://gh-proxy.com/$direct",
            UpdateChecker.buildProxyDownloadUrl(direct, "https://gh-proxy.com")
        )
        assertEquals(
            "https://ghfast.top/$direct",
            UpdateChecker.buildProxyDownloadUrl(direct, "https://ghfast.top/")
        )
        assertEquals(
            direct,
            UpdateChecker.buildProxyDownloadUrl(direct, "   ")
        )
    }
}
