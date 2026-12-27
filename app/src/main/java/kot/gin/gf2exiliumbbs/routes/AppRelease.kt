package kot.gin.gf2exiliumbbs.routes

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.release.DEV_RELEASE_LIMIT
import kot.gin.gf2exiliumbbs.release.DEV_RELEASE_TAG_PREFIX
import kot.gin.gf2exiliumbbs.release.DevReleaseCheck
import kot.gin.gf2exiliumbbs.release.GITHUB_PROXY_PREFIX
import kot.gin.gf2exiliumbbs.release.GithubRelease
import kot.gin.gf2exiliumbbs.release.STABLE_RELEASE_LIMIT
import kot.gin.gf2exiliumbbs.release.STABLE_RELEASE_TAG_EXAMPLE
import kot.gin.gf2exiliumbbs.release.StableReleaseCheck
import kot.gin.gf2exiliumbbs.release.formatReleaseTime
import kot.gin.gf2exiliumbbs.release.isDevVersion
import kot.gin.gf2exiliumbbs.release.isNewer
import kot.gin.gf2exiliumbbs.release.toGitHubProxyUrl
import kot.gin.gf2exiliumbbs.utils.downloadManager
import kot.gin.gf2exiliumbbs.utils.enqueue
import kot.gin.gf2exiliumbbs.viewModel.ReleaseViewModel

/** 更新通道：正式版（最近 5 个正式 Release）/ 开发版（最近 5 个预发布 Debug 包）。 */
private enum class ReleaseChannel(val label: String) {
    STABLE("正式版"),
    DEV("开发版"),
}

/** 更新页独立路由（启动检查弹窗「查看」进入）。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppReleaseRoute(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("应用更新") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        AppReleaseContent(modifier = Modifier.padding(padding))
    }
}

/**
 * 更新页正文：可嵌入设置页「更新」分栏，也可用于独立 [AppReleaseRoute]。
 *
 * 行为约定（参考 NGA-Next JPC）：
 * - GitHub Releases 正式版/开发版双通道；
 * - 卡片展示版本、发布时间、下载次数、更新说明；
 * - 下载按钮「代理加速 / 原地址」都交给系统 DownloadManager，不通过浏览器打开 APK；
 * - 不自动下载、不自动安装。
 */
@Composable
fun AppReleaseContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: ReleaseViewModel = viewModel()
    val stableState by viewModel.stableState.collectAsState()
    val devState by viewModel.devState.collectAsState()

    var channel by remember { mutableStateOf(ReleaseChannel.STABLE) }
    var pendingDownload by remember { mutableStateOf<Pair<String, String?>?>(null) }
    var checkOnStartup by remember { mutableStateOf(MMKVPreference.checkReleaseOnStartup) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val pending = pendingDownload
        pendingDownload = null
        if (pending != null) {
            if (granted) {
                startApkDownload(context, pending.first, pending.second)
            } else {
                App.toast("未授予存储权限，无法调用系统下载")
            }
        }
    }

    val downloadApk: (String, String?) -> Unit = { url, assetName ->
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload = url to assetName
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            startApkDownload(context, url, assetName)
        }
    }

    LaunchedEffect(channel) {
        when (channel) {
            ReleaseChannel.STABLE -> viewModel.loadStable()
            ReleaseChannel.DEV -> viewModel.loadDev()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = channel == ReleaseChannel.STABLE,
                onClick = { channel = ReleaseChannel.STABLE },
                label = { Text(ReleaseChannel.STABLE.label) },
            )
            FilterChip(
                selected = channel == ReleaseChannel.DEV,
                onClick = { channel = ReleaseChannel.DEV },
                label = { Text(ReleaseChannel.DEV.label) },
            )
            if (channel == ReleaseChannel.DEV) {
                Text(
                    text = "Debug 预发布",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                    when (channel) {
                        ReleaseChannel.STABLE -> viewModel.loadStable(force = true)
                        ReleaseChannel.DEV -> viewModel.loadDev(force = true)
                    }
                },
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "刷新（忽略缓存）")
            }
        }

        Text(
            text = "检查结果缓存 6 小时；要立刻重查，点右上角刷新。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (channel) {
                ReleaseChannel.STABLE -> when (val result = stableState) {
                    null -> LoadingBlock()
                    is StableReleaseCheck.Releases -> StableReleasesBlock(
                        currentVersion = result.currentVersion,
                        versionCode = App.INSTANCE.versionCode,
                        releases = result.releases,
                        onDownload = downloadApk,
                    )
                    StableReleaseCheck.Failed -> FailedBlock(onRetry = { viewModel.loadStable(force = true) })
                }

                ReleaseChannel.DEV -> when (val result = devState) {
                    null -> LoadingBlock()
                    is DevReleaseCheck.Releases -> DevReleasesBlock(
                        releases = result.releases,
                        onDownload = downloadApk,
                    )
                    DevReleaseCheck.NotFound -> DevMissingBlock()
                    DevReleaseCheck.Failed -> FailedBlock(onRetry = { viewModel.loadDev(force = true) })
                }
            }
        }

        StartupCheckCard(
            checked = checkOnStartup,
            onCheckedChange = {
                checkOnStartup = it
                MMKVPreference.checkReleaseOnStartup = it
            },
        )
    }
}

@Composable
private fun StartupCheckCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "启动时检查新版本", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "冷启动后最多每 24 小时查一次 GitHub 正式版 Release；失败静默，不下载、不安装。当前为开发版时不推送正式版更新提醒；可在「更新」页切换到开发版通道手动下载。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun LoadingBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun StableReleasesBlock(
    currentVersion: String,
    versionCode: Long,
    releases: List<GithubRelease>,
    onDownload: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDev = isDevVersion(currentVersion)
    val latest = releases.firstOrNull()
    val hasUpdate = !isDev && latest?.let { isNewer(it.tagName.orEmpty(), currentVersion) } == true
    val statusText = when {
        isDev -> "当前为开发版，不推送正式版更新提醒；下方可直接查看或下载正式版。"
        hasUpdate -> "发现新版本：${latest?.tagName.orEmpty()}"
        else -> "已是最新正式版"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isDev) "当前版本（开发版）" else "当前版本",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "$currentVersion（versionCode $versionCode）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasUpdate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = "最近正式版（最多 $STABLE_RELEASE_LIMIT 个）",
            style = MaterialTheme.typography.titleSmall,
        )

        if (releases.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "仓库里还没有 Android 正式版 Release（tag 规则：$STABLE_RELEASE_TAG_EXAMPLE）。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            releases.forEach { release ->
                ReleaseCard(
                    release = release,
                    isDev = false,
                    context = context,
                    onDownload = onDownload,
                )
            }
        }

        Text(
            text = "下载调用系统下载服务（默认走 GitHub 加速代理 $GITHUB_PROXY_PREFIX）；完成后在通知栏点击安装。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DevReleasesBlock(
    releases: List<GithubRelease>,
    onDownload: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "最近开发版（最多 $DEV_RELEASE_LIMIT 个）",
            style = MaterialTheme.typography.titleSmall,
        )

        if (releases.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "仓库里还没有符合条件的 Android 开发版 Release。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            releases.forEach { release ->
                ReleaseCard(
                    release = release,
                    isDev = true,
                    context = context,
                    onDownload = onDownload,
                )
            }
        }

        Text(
            text = "下载调用系统下载服务（默认走 GitHub 加速代理 $GITHUB_PROXY_PREFIX）；完成后在通知栏点击安装。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReleaseCard(
    release: GithubRelease,
    isDev: Boolean,
    context: Context,
    onDownload: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val apkUrl = release.apkAssetUrl
    val releaseUrl = release.htmlUrl

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = release.displayTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            if (isDev) {
                Text(
                    text = "开发版 · 预发布（tag：${release.tagName.orEmpty()}）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                release.tagName?.takeIf { it.isNotBlank() }?.let { tag ->
                    Text(
                        text = "tag：$tag",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            formatReleaseTime(release.publishedAt)?.let { time ->
                Text(
                    text = if (isDev) "构建时间：$time" else "发布时间：$time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            release.apkDownloadCount?.let { count ->
                Text(
                    text = "下载次数：$count",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

            Text(text = "更新说明", style = MaterialTheme.typography.titleSmall)
            Text(
                text = release.body?.takeIf { it.isNotBlank() }
                    ?: if (isDev) "（该开发版未附带更新说明）" else "（该版本未附带更新说明）",
                style = MaterialTheme.typography.bodyMedium,
            )

            if (!apkUrl.isNullOrBlank()) {
                DownloadButtonsRow(
                    apkUrl = apkUrl,
                    assetName = release.apkAssetName,
                    onDownload = onDownload,
                )
            } else {
                Text(
                    text = if (isDev) "该开发版未附带 APK，请在浏览器打开 Release 页查看。"
                    else "该版本未附带 APK，请在浏览器打开 Release 页查看。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!releaseUrl.isNullOrBlank()) {
                TextButton(
                    onClick = { openBrowser(context, releaseUrl) },
                    modifier = Modifier.align(Alignment.End),
                ) { Text("在浏览器打开 Release 页") }
            }
        }
    }
}

/** 同一行两个下载按钮：左「代理加速」、右「原地址」，均交给系统下载服务。 */
@Composable
private fun DownloadButtonsRow(
    apkUrl: String,
    assetName: String?,
    onDownload: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = { onDownload(toGitHubProxyUrl(apkUrl), assetName) },
            modifier = Modifier.weight(1f),
        ) { Text("代理加速") }
        OutlinedButton(
            onClick = { onDownload(apkUrl, assetName) },
            modifier = Modifier.weight(1f),
        ) { Text("原地址") }
    }
}

@Composable
private fun DevMissingBlock(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "暂无开发版", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "仓库里还没有发布过开发版（预发布 tag：${DEV_RELEASE_TAG_PREFIX}yyyyMMdd-HHmmss）。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FailedBlock(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "检查更新失败", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "网络异常或 GitHub 暂时不可用，稍后可重试。本应用不会自动下载或安装更新。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onRetry) { Text("重试") }
            }
        }
    }
}

/** 下载 APK：调用系统 DownloadManager，保存到「下载/gf2exiliumbbs/apk」。 */
private fun startApkDownload(context: Context, url: String, assetName: String?) {
    if (url.isBlank()) {
        App.toast("APK 地址为空")
        return
    }
    val filename = assetName?.takeIf { it.isNotBlank() }
        ?: url.substringBefore('?').substringAfterLast('/').takeIf { it.endsWith(".apk", ignoreCase = true) }
        ?: "GF2ExiliumBBS.apk"
    runCatching {
        App.INSTANCE.downloadManager.enqueue(url, dir = "gf2exiliumbbs/apk", filename = filename)
    }.onSuccess {
        App.toast("开始下载: $filename")
    }.onFailure {
        App.toast("创建下载任务失败: ${it.message}")
    }
}

private fun openBrowser(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }.onFailure {
        App.toast("无法打开浏览器: ${it.message}")
    }
}