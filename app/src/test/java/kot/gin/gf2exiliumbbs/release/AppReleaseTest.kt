package kot.gin.gf2exiliumbbs.release

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class AppReleaseTest {

    @Test
    fun compareVersionsComparesNumbersNotLexicographically() {
        assertTrue(compareVersions("0.10.0", "0.9.0") > 0)
        assertTrue(compareVersions("v0.2.4", "0.2.3") > 0)
        assertEquals(0, compareVersions("v0.2.3", "0.2.3"))
        assertTrue(compareVersions("0.2.3", "0.2.3-beta") > 0)
    }

    @Test
    fun isNewerRejectsDevAndInvalidVersions() {
        assertTrue(isNewer("v0.2.4", "0.2.3"))
        assertFalse(isNewer("v0.2.3", "0.2.3"))
        assertFalse(isNewer("android-dev-20261227-103000", "0.2.3"))
        assertFalse(isNewer("latest", "0.2.3"))
        assertFalse(isNewer("", "0.2.3"))
    }

    @Test
    fun devVersionDetectedBySuffix() {
        assertTrue(isDevVersion("0.2.3-dev"))
        assertTrue(isDevVersion("0.2.3-debug"))
        assertFalse(isDevVersion("0.2.3"))
    }

    @Test
    fun parseStableReleasesFiltersTagsAndLimitsFive() {
        val json = buildString {
            append("[")
            for (i in 1..7) {
                if (i > 1) append(",")
                append("""{"tag_name":"v0.$i.0","name":"v0.$i.0","body":"b","draft":false,"prerelease":false}""")
            }
            append(""",{"tag_name":"v0.1.9-apple","draft":false,"prerelease":false}""")
            append(""",{"tag_name":"v0.99.0","draft":true,"prerelease":false}""")
            append(""",{"tag_name":"v0.98.0","draft":false,"prerelease":true}""")
            append("]")
        }
        val releases = parseStableReleases(json)
        assertEquals(5, releases.size)
        assertEquals("v0.1.0", releases.first().tagName)
        assertEquals(2, parseStableReleases(json, limit = 2).size)
    }

    @Test
    fun parseDevReleasesAcceptsOnlyDevPrereleaseTags() {
        val json = """
            [
              {"tag_name":"android-dev-20261227-103000","name":"dev","prerelease":true,"draft":false,
               "assets":[{"name":"GF2ExiliumBBS-debug.apk","browser_download_url":"https://example.com/app.apk","download_count":12}]},
              {"tag_name":"v0.2.4","prerelease":false,"draft":false},
              {"tag_name":"android-dev-bad","prerelease":true,"draft":false},
              {"tag_name":"android-dev-20261227-103001","prerelease":true,"draft":true}
            ]
        """.trimIndent()
        val releases = parseDevReleases(json)
        assertEquals(1, releases.size)
        assertEquals("android-dev-20261227-103000", releases.first().tagName)
        assertEquals("https://example.com/app.apk", releases.first().apkAssetUrl)
        assertEquals(12, releases.first().apkDownloadCount)
    }

    @Test
    fun parseReleaseListToleratesInvalidJson() {
        assertNull(parseReleaseList("not json"))
        assertNotNull(parseReleaseList("[]"))
        assertEquals(0, parseStableReleases("not json").size)
        assertEquals(0, parseDevReleases("{}").size)
    }

    @Test
    fun proxyAndRequestUrlsPreferProxyThenDirect() {
        val direct = "https://api.github.com/repos/AgMonk/GF2-exilium-bbs/releases"
        assertEquals("https://v4.gh-proxy.org/$direct", toGitHubProxyUrl(direct))
        assertEquals(listOf("https://v4.gh-proxy.org/$direct", direct), gitHubRequestUrls(direct))
        assertEquals(listOf("https://v4.gh-proxy.org/x"), gitHubRequestUrls("https://v4.gh-proxy.org/x"))
        assertEquals(emptyList<String>(), gitHubRequestUrls(""))
    }

    @Test
    fun formatReleaseTimeConvertsUtcToSystemZone() {
        assertEquals(
            "2026-12-27 18:00",
            formatReleaseTime("2026-12-27T10:00:00Z", ZoneId.of("Asia/Shanghai")),
        )
        assertNull(formatReleaseTime(""))
        assertEquals("unknown", formatReleaseTime("unknown"))
    }
}