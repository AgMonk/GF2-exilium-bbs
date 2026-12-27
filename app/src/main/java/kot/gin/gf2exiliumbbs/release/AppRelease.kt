package kot.gin.gf2exiliumbbs.release

import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * 版本更新（参考 NGA-Next NGA-ANDROID-JPC 的 AppRelease 实现）。
 *
 * - 数据来自 GitHub Releases：筛选最近最多 5 个正式版 + 最近最多 5 个开发版；
 * - 请求代理优先（https://v4.gh-proxy.org/）、直连兜底；
 * - 检查结果缓存 6 小时，手动刷新 force 跳过缓存；
 * - 本文件不自动下载 / 安装，下载按钮只把 APK 地址交给系统 DownloadManager。
 */

/** GitHub Release 资产条目。 */
@Serializable
data class GithubAsset(
    val name: String? = null,
    @SerialName("browser_download_url")
    val browserDownloadUrl: String? = null,
    @SerialName("download_count")
    val downloadCount: Int? = null,
)

/** GitHub Release 条目。 */
@Serializable
data class GithubRelease(
    val id: Long = 0L,
    @SerialName("tag_name")
    val tagName: String? = null,
    val name: String? = null,
    val body: String? = null,
    @SerialName("html_url")
    val htmlUrl: String? = null,
    val assets: List<GithubAsset> = emptyList(),
    @SerialName("published_at")
    val publishedAt: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
) {
    /** 挑扩展名 `.apk` 的资产（文件名或下载 URL 后缀，大小写不敏感）。 */
    val apkAsset: GithubAsset?
        get() = assets.firstOrNull { asset ->
            asset.name?.endsWith(".apk", ignoreCase = true) == true ||
                asset.browserDownloadUrl?.endsWith(".apk", ignoreCase = true) == true
        }

    val apkAssetUrl: String?
        get() = apkAsset?.browserDownloadUrl

    val apkAssetName: String?
        get() = apkAsset?.name

    val apkDownloadCount: Int?
        get() = apkAsset?.downloadCount

    /** 卡片标题：优先 Release name，缺失时回退 tagName。 */
    val displayTitle: String
        get() = name?.takeIf { it.isNotBlank() } ?: tagName.orEmpty()
}

/** 更新时间展示格式：系统时区 `yyyy-MM-dd HH:mm`。 */
private val RELEASE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

/** 宽松 JSON 解析：忽略未知字段、缺失值给默认。 */
internal val releaseJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    encodeDefaults = true
}

/** 解析 GitHub Release 列表 JSON；非法 JSON 返回 null，空数组返回空列表。 */
internal fun parseReleaseList(
    json: String,
    jsonDecoder: Json = releaseJson,
): List<GithubRelease>? = runCatching {
    jsonDecoder.decodeFromString(ListSerializer(GithubRelease.serializer()), json)
}.getOrNull()

/** 正式版最多展示最近 5 个。 */
const val STABLE_RELEASE_LIMIT = 5

/** 开发版最多展示最近 5 个。 */
const val DEV_RELEASE_LIMIT = 5

/** 正式版 tag 规则：v + 数字版本号，兼容 v0.2.3 / v1.0.0。 */
private val stableTagRegex = Regex("^v\\d+(?:\\.\\d+)*$", RegexOption.IGNORE_CASE)

/** 开发版 tag 规则：android-dev-yyyyMMdd-HHmmss（GitHub Actions 预发布）。 */
private val devTagRegex = Regex("^android-dev-\\d{8}-\\d{6}$", RegexOption.IGNORE_CASE)

/** 正式版 tag 前缀（供页面提示文案使用）。 */
const val STABLE_RELEASE_TAG_EXAMPLE = "v<版本号>"

/** 开发版 tag 前缀（供页面提示文案使用）。 */
const val DEV_RELEASE_TAG_PREFIX = "android-dev-"

/** 正式版 tag 是否合法。 */
fun isStableVersionTag(tag: String?): Boolean {
    val trimmed = tag?.trim().orEmpty()
    return trimmed.isNotEmpty() && stableTagRegex.matches(trimmed)
}

/** 开发版 tag 是否合法。 */
fun isDevVersionTag(tag: String?): Boolean {
    val trimmed = tag?.trim().orEmpty()
    return trimmed.isNotEmpty() && devTagRegex.matches(trimmed)
}

private fun filterStableReleases(releases: List<GithubRelease>): List<GithubRelease> =
    releases.filter { !it.draft && !it.prerelease && isStableVersionTag(it.tagName) }

private fun filterDevReleases(releases: List<GithubRelease>): List<GithubRelease> =
    releases.filter { !it.draft && it.prerelease && isDevVersionTag(it.tagName) }

/**
 * 从 GitHub `/releases` 列表 JSON 中筛选最近最多 [limit] 个 Android 正式版。
 * 非法 JSON 返回空列表。
 */
fun parseStableReleases(
    json: String,
    jsonDecoder: Json = releaseJson,
    limit: Int = STABLE_RELEASE_LIMIT,
): List<GithubRelease> = parseReleaseList(json, jsonDecoder)
    ?.let { filterStableReleases(it).take(limit.coerceAtLeast(0)) }
    .orEmpty()

/** 从 GitHub `/releases` 列表 JSON 中筛选最近最多 [limit] 个 Android 开发版。 */
fun parseDevReleases(
    json: String,
    jsonDecoder: Json = releaseJson,
    limit: Int = DEV_RELEASE_LIMIT,
): List<GithubRelease> = parseReleaseList(json, jsonDecoder)
    ?.let { filterDevReleases(it).take(limit.coerceAtLeast(0)) }
    .orEmpty()

/** GitHub `published_at`（UTC ISO 8601）→ 当前系统时区 `yyyy-MM-dd HH:mm`；异常返回原串。 */
fun formatReleaseTime(
    publishedAt: String?,
    zone: ZoneId = ZoneId.systemDefault(),
): String? {
    val raw = publishedAt?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return runCatching {
        OffsetDateTime.parse(raw).atZoneSameInstant(zone).format(RELEASE_TIME_FORMATTER)
    }.getOrDefault(raw)
}

private val versionCoreRegex = Regex("\\d+(?:\\.\\d+)*")

/** 解析后的版本号：数字段列表 + 预发布后缀。 */
private data class ParsedVersion(
    val core: List<Int>,
    val suffix: String,
    val isRelease: Boolean,
    val hasDigits: Boolean,
)

private fun parseVersion(raw: String): ParsedVersion {
    val trimmed = raw.trim().lowercase().removePrefix("v")
    val withoutBuild = trimmed.substringBefore('+')
    val match = versionCoreRegex.find(withoutBuild)
        ?: return ParsedVersion(emptyList(), "", true, hasDigits = false)
    val core = match.value.split('.').map { it.toIntOrNull() ?: 0 }
    val rest = withoutBuild.substring(match.range.last + 1)
    val suffix = if (rest.startsWith('-')) rest.removePrefix("-") else ""
    return ParsedVersion(core, suffix, suffix.isBlank(), hasDigits = true)
}

/**
 * 语义化版本比较：按 `.` 分段按数值比较，缺失段补 0；同核心版本下正式版 > 预发布版。
 * 返回正数表示 a > b，负数表示 a < b，0 表示相等。
 */
fun compareVersions(a: String, b: String): Int {
    val pa = parseVersion(a)
    val pb = parseVersion(b)
    val size = maxOf(pa.core.size, pb.core.size)
    for (i in 0 until size) {
        val x = pa.core.getOrElse(i) { 0 }
        val y = pb.core.getOrElse(i) { 0 }
        if (x != y) return x.compareTo(y)
    }
    val releaseCmp = pa.isRelease.compareTo(pb.isRelease)
    if (releaseCmp != 0) return releaseCmp
    return pa.suffix.compareTo(pb.suffix)
}

/** 远端版本是否比本地新；开发版 tag、非法版本串返回 false。 */
fun isNewer(latestTag: String, currentVersion: String): Boolean {
    val tag = latestTag.trim()
    if (tag.startsWith(DEV_RELEASE_TAG_PREFIX, ignoreCase = true)) return false
    if (!parseVersion(tag).hasDigits || !parseVersion(currentVersion).hasDigits) return false
    return compareVersions(tag, currentVersion) > 0
}

/** 当前安装的是否为开发版（versionName 带 -dev / -debug 等预发布后缀）。 */
fun isDevVersion(versionName: String): Boolean {
    val parsed = parseVersion(versionName)
    return parsed.hasDigits && !parsed.isRelease
}

/** 正式版检查结果。 */
sealed interface StableReleaseCheck {
    /** 成功拿到最近最多 5 个正式版（可能为空列表）。 */
    data class Releases(
        val currentVersion: String,
        val releases: List<GithubRelease>,
    ) : StableReleaseCheck {
        /** 当前不是开发版，且最新正式版版本号高于本地版本时才提示更新。 */
        val hasUpdate: Boolean
            get() = !isDevVersion(currentVersion) &&
                releases.firstOrNull()?.let { isNewer(it.tagName.orEmpty(), currentVersion) } == true
    }

    /** 网络或解析失败，可重试。 */
    data object Failed : StableReleaseCheck
}

/** 开发版检查结果；不做版本号比较，存在即可下载。 */
sealed interface DevReleaseCheck {
    data class Releases(val releases: List<GithubRelease>) : DevReleaseCheck
    data object NotFound : DevReleaseCheck
    data object Failed : DevReleaseCheck
}

/** GitHub 加速代理前缀（与 NGA-Next JPC 口径一致）。 */
const val GITHUB_PROXY_PREFIX = "https://v4.gh-proxy.org/"

/** GitHub 地址 → 代理地址；空串原样返回，已带代理前缀时不重复拼接。 */
fun toGitHubProxyUrl(url: String): String {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return trimmed
    if (trimmed.startsWith(GITHUB_PROXY_PREFIX, ignoreCase = true)) return trimmed
    return GITHUB_PROXY_PREFIX + trimmed
}

/** 请求候选地址：代理优先、直连兜底（去重）。 */
fun gitHubRequestUrls(url: String): List<String> {
    val direct = url.trim()
    if (direct.isEmpty()) return emptyList()
    if (direct.startsWith(GITHUB_PROXY_PREFIX, ignoreCase = true)) return listOf(direct)
    return listOf(GITHUB_PROXY_PREFIX + direct, direct)
}

/** GitHub API 仓库信息。 */
const val GITHUB_REPO_OWNER = "AgMonk"
const val GITHUB_REPO_NAME = "GF2-exilium-bbs"
const val GITHUB_API_REPO_URL = "https://api.github.com/repos/$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME"

/** GitHub Releases 列表接口。 */
const val RELEASES_URL = "$GITHUB_API_REPO_URL/releases?per_page=30"

/** 更新检查结果缓存时长：6 小时。 */
const val RELEASE_CACHE_TTL_MILLIS = 6 * 60 * 60 * 1000L

/** 冷启动静默检查最小间隔：24 小时。 */
const val RELEASE_STARTUP_CHECK_INTERVAL_MILLIS = 24 * 60 * 60 * 1000L

private sealed interface ReleaseFetch {
    data class Success(val releases: List<GithubRelease>) : ReleaseFetch
    object NotFound : ReleaseFetch
    object Failure : ReleaseFetch
}

private val releaseHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
}

private fun fetchReleases(
    client: OkHttpClient,
    urls: List<String> = gitHubRequestUrls(RELEASES_URL),
): ReleaseFetch {
    var sawNotFound = false
    for (url in urls) {
        val outcome = runCatching {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "GF2ExiliumBBS-Android")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                when {
                    response.code == 404 -> ReleaseFetch.NotFound
                    !response.isSuccessful -> ReleaseFetch.Failure
                    else -> {
                        val body = response.body?.string().orEmpty()
                        val releases = parseReleaseList(body)
                        if (releases == null) ReleaseFetch.Failure else ReleaseFetch.Success(releases)
                    }
                }
            }
        }.getOrElse { ReleaseFetch.Failure }
        when (outcome) {
            is ReleaseFetch.Success -> return outcome
            ReleaseFetch.NotFound -> sawNotFound = true
            ReleaseFetch.Failure -> Unit
        }
    }
    return if (sawNotFound) ReleaseFetch.NotFound else ReleaseFetch.Failure
}

private fun encodeReleases(releases: List<GithubRelease>): String =
    releaseJson.encodeToString(ListSerializer(GithubRelease.serializer()), releases)

private fun decodeCachedStable(): List<GithubRelease>? {
    val json = MMKVPreference.releaseStableCacheJson
    if (json.isBlank()) return emptyList()
    return parseStableReleases(json)
}

private fun decodeCachedDev(): List<GithubRelease>? {
    val json = MMKVPreference.releaseDevCacheJson
    if (json.isBlank()) return emptyList()
    return parseDevReleases(json)
}

/** 版本更新仓库：GitHub 拉取 + 6 小时缓存（MMKV 存筛选后的 JSON）。 */
object ReleaseRepository {

    private fun isCacheFresh(now: Long): Boolean {
        val updatedAt = MMKVPreference.releaseCacheUpdatedAt
        if (updatedAt <= 0L) return false
        val age = now - updatedAt
        return age in 0 until RELEASE_CACHE_TTL_MILLIS
    }

    /** 确保缓存新鲜；返回 true 表示可读缓存，false 表示拉取失败。 */
    private suspend fun ensureCacheFresh(
        force: Boolean,
        now: Long,
        client: OkHttpClient = releaseHttpClient,
        urls: List<String> = gitHubRequestUrls(RELEASES_URL),
    ): Boolean = withContext(Dispatchers.IO) {
        if (!force && isCacheFresh(now)) return@withContext true
        when (val outcome = fetchReleases(client, urls)) {
            is ReleaseFetch.Success -> {
                val stable = filterStableReleases(outcome.releases).take(STABLE_RELEASE_LIMIT)
                val dev = filterDevReleases(outcome.releases).take(DEV_RELEASE_LIMIT)
                MMKVPreference.releaseStableCacheJson = encodeReleases(stable)
                MMKVPreference.releaseDevCacheJson = encodeReleases(dev)
                MMKVPreference.releaseCacheUpdatedAt = now
                true
            }
            ReleaseFetch.NotFound, ReleaseFetch.Failure -> false
        }
    }

    /**
     * 检查最近最多 5 个正式版。
     * 缓存 6 小时；force=true 时跳过缓存读取并重新请求。
     */
    suspend fun checkStable(
        currentVersion: String,
        force: Boolean = false,
        now: Long = System.currentTimeMillis(),
    ): StableReleaseCheck {
        if (!ensureCacheFresh(force, now)) return StableReleaseCheck.Failed
        val releases = decodeCachedStable()
        if (releases == null) {
            MMKVPreference.releaseCacheUpdatedAt = 0L
            if (!ensureCacheFresh(true, now)) return StableReleaseCheck.Failed
            val retried = decodeCachedStable() ?: return StableReleaseCheck.Failed
            return StableReleaseCheck.Releases(currentVersion, retried)
        }
        return StableReleaseCheck.Releases(currentVersion, releases)
    }

    /**
     * 检查最近最多 5 个开发版（预发布 tag：android-dev-yyyyMMdd-HHmmss）。
     * 不做版本号比较，存在即可下载。
     */
    suspend fun checkDev(
        force: Boolean = false,
        now: Long = System.currentTimeMillis(),
    ): DevReleaseCheck {
        if (!ensureCacheFresh(force, now)) return DevReleaseCheck.Failed
        val releases = decodeCachedDev()
        if (releases == null) {
            MMKVPreference.releaseCacheUpdatedAt = 0L
            if (!ensureCacheFresh(true, now)) return DevReleaseCheck.Failed
            val retried = decodeCachedDev() ?: return DevReleaseCheck.Failed
            return if (retried.isEmpty()) DevReleaseCheck.NotFound else DevReleaseCheck.Releases(retried)
        }
        return if (releases.isEmpty()) DevReleaseCheck.NotFound else DevReleaseCheck.Releases(releases)
    }

    /**
     * 冷启动静默检查：开发版直接跳过；失败/已是最新返回 null；
     * 仅当前为正式版且远端确实有新版本时返回最新正式版。
     */
    suspend fun checkOnStartup(currentVersion: String): GithubRelease? {
        if (isDevVersion(currentVersion)) return null
        return when (val result = checkStable(currentVersion)) {
            is StableReleaseCheck.Releases -> if (result.hasUpdate) result.releases.firstOrNull() else null
            StableReleaseCheck.Failed -> null
        }
    }
}