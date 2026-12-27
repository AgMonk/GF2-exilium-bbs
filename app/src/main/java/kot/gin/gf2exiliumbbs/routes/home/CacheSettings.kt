package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.utils.AppCacheManager
import kot.gin.gf2exiliumbbs.utils.AppCacheType
import kot.gin.gf2exiliumbbs.utils.AppCacheUsage
import kot.gin.gf2exiliumbbs.utils.formatCacheSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 设置-缓存：查看各类缓存占用、修改上限、单项清空与全部清空。 */
@Composable
fun CacheSettings(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var usages by remember { mutableStateOf(listOf<AppCacheUsage>()) }
    var loading by remember { mutableStateOf(true) }
    var clearingType by remember { mutableStateOf<AppCacheType?>(null) }
    var clearingAll by remember { mutableStateOf(false) }
    var confirmType by remember { mutableStateOf<AppCacheType?>(null) }
    var confirmClearAll by remember { mutableStateOf(false) }
    var imageCacheDialogVisible by remember { mutableStateOf(false) }
    var emojiCacheDialogVisible by remember { mutableStateOf(false) }

    val busy = clearingType != null || clearingAll
    val totalBytes = usages.sumOf { it.usedBytes }

    fun refresh() {
        if (loading && usages.isNotEmpty()) return
        scope.launch {
            loading = true
            usages = withContext(Dispatchers.IO) { AppCacheManager.snapshot() }
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        usages = withContext(Dispatchers.IO) { AppCacheManager.snapshot() }
        loading = false
    }

    val clearOne: (AppCacheType) -> Unit = { type ->
        confirmType = null
        clearingType = type
        scope.launch {
            try {
                val freed = withContext(Dispatchers.IO) { AppCacheManager.clear(type) }
                usages = withContext(Dispatchers.IO) { AppCacheManager.snapshot() }
                App.toast("已清空${type.title}，释放 ${formatCacheSize(freed)}")
            } catch (e: Exception) {
                App.toast("清空${type.title}失败：${e.message ?: "未知错误"}")
            } finally {
                clearingType = null
            }
        }
    }

    val clearAll: () -> Unit = {
        confirmClearAll = false
        clearingAll = true
        scope.launch {
            try {
                val freed = withContext(Dispatchers.IO) { AppCacheManager.clearAll() }
                usages = withContext(Dispatchers.IO) { AppCacheManager.snapshot() }
                App.toast("已清空全部缓存，释放 ${formatCacheSize(freed)}")
            } catch (e: Exception) {
                App.toast("清空全部缓存失败：${e.message ?: "未知错误"}")
            } finally {
                clearingAll = false
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("全部缓存", fontSize = 20.sp)
                            Text(
                                "共 ${usages.size} 项 · 当前占用 ${formatCacheSize(totalBytes)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (loading) {
                            CircularProgressIndicator(modifier = Modifier.width(22.dp).height(22.dp), strokeWidth = 2.dp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = { refresh() }, enabled = !loading && !busy) {
                            Text("刷新")
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { confirmClearAll = true },
                            enabled = !busy && !loading && totalBytes > 0,
                        ) {
                            Text(if (clearingAll) "清空中…" else "全部清空")
                        }
                    }
                }
            }
        }

        items(usages, key = { it.type.name }) { usage ->
            CacheUsageCard(
                usage = usage,
                clearing = clearingType == usage.type || clearingAll,
                busy = busy,
                onModifyLimit = when (usage.type) {
                    AppCacheType.IMAGE -> { { imageCacheDialogVisible = true } }
                    AppCacheType.EMOJI -> { { emojiCacheDialogVisible = true } }
                    AppCacheType.UPLOAD_TEMP -> null
                },
                onClear = { confirmType = usage.type },
            )
        }

        item {
            Text(
                "缓存上限修改后需重启应用生效；清空缓存立即生效，不影响账号、收藏、草稿和设置。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    val confirmTarget = confirmType
    if (confirmTarget != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmType = null },
            title = { Text("清空${confirmTarget.title}？") },
            text = { Text("将删除${confirmTarget.title}的本地文件，下次使用时需要重新加载。") },
            confirmButton = {
                TextButton(onClick = { clearOne(confirmTarget) }, enabled = !busy) {
                    Text("清空")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmType = null }, enabled = !busy) {
                    Text("取消")
                }
            },
        )
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmClearAll = false },
            title = { Text("清空全部缓存？") },
            text = { Text("将清空图片缓存、表情包缓存和上传临时文件，下次使用时需要重新加载。不影响账号、收藏、草稿和设置。") },
            confirmButton = {
                TextButton(onClick = clearAll, enabled = !busy) {
                    Text("全部清空")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }, enabled = !busy) {
                    Text("取消")
                }
            },
        )
    }

    if (imageCacheDialogVisible) {
        CacheSizeDialog(
            title = "图片缓存大小",
            currentValue = MMKVPreference.imageCacheSizeMB,
            onDismiss = { imageCacheDialogVisible = false },
            onConfirm = { newSize ->
                MMKVPreference.imageCacheSizeMB = newSize
                App.toast("图片缓存大小已修改，重启后生效")
                refresh()
            },
        )
    }

    if (emojiCacheDialogVisible) {
        CacheSizeDialog(
            title = "表情包缓存大小",
            currentValue = MMKVPreference.emojiCacheSizeMB,
            onDismiss = { emojiCacheDialogVisible = false },
            onConfirm = { newSize ->
                MMKVPreference.emojiCacheSizeMB = newSize
                App.toast("表情包缓存大小已修改，重启后生效")
                refresh()
            },
        )
    }
}

@Composable
private fun CacheUsageCard(
    usage: AppCacheUsage,
    clearing: Boolean,
    busy: Boolean,
    onModifyLimit: (() -> Unit)?,
    onClear: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(usage.type.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        usage.type.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatCacheSize(usage.usedBytes), style = MaterialTheme.typography.titleMedium)
                    usage.limitBytes?.let { limit ->
                        Text(
                            "上限 ${limit / (1024L * 1024L)} MB",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            usage.limitBytes?.let { limit ->
                if (limit > 0) {
                    Spacer(Modifier.height(8.dp))
                    CacheUsageProgress(usage.usedBytes, limit)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onModifyLimit != null) {
                    OutlinedButton(onClick = onModifyLimit, enabled = !busy) {
                        Text("修改上限")
                    }
                    Spacer(Modifier.width(8.dp))
                }
                OutlinedButton(
                    onClick = onClear,
                    enabled = !busy && usage.usedBytes > 0,
                ) {
                    Text(if (clearing) "清空中…" else "清空")
                }
            }
        }
    }
}

@Composable
private fun CacheUsageProgress(usedBytes: Long, limitBytes: Long) {
    LinearProgressIndicator(
        progress = { (usedBytes.toFloat() / limitBytes.toFloat()).coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().height(6.dp),
    )
}

@Composable
private fun CacheSizeDialog(
    title: String,
    currentValue: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var sliderValue by remember { mutableFloatStateOf(currentValue.toFloat()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(0.9f)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(title, fontSize = 20.sp)
                HorizontalDivider(Modifier.height(8.dp))

                Text("${sliderValue.toInt()} MB", fontSize = 18.sp, modifier = Modifier.align(Alignment.CenterHorizontally))

                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 50f..1000f,
                    steps = 18,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }
                    TextButton(onClick = {
                        onConfirm(sliderValue.toInt())
                        onDismiss()
                    }) {
                        Text("确定")
                    }
                }
            }
        }
    }
}