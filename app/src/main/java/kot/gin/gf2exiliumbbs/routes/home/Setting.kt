package kot.gin.gf2exiliumbbs.routes.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.RoomPreferences
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.DropdownMenuSelector
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.GF2AppRelease
import kot.gin.gf2exiliumbbs.enums.ImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.utils.copyText
import kot.gin.gf2exiliumbbs.utils.downloadManager
import kot.gin.gf2exiliumbbs.utils.enqueue
import kot.gin.gf2exiliumbbs.viewModel.CustomEmojiViewModel
import kot.gin.gf2exiliumbbs.viewModel.EmojiViewModel
import kot.gin.gf2exiliumbbs.viewModel.ReleaseViewModel
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.TopicSortType
import kotlinx.coroutines.launch

/**
 * TabPage-设置
 */
@Composable
fun Setting(onNav: (Route) -> Unit) { // tabPager
    TabRowPager(
        tabList = listOf(
            TabInfo("偏好", iconVector = Icons.Filled.RoomPreferences) { Preference(onNav = onNav) },
            TabInfo("更新", iconVector = Icons.Filled.SystemUpdate) { Release(onNav = onNav) },
            TabInfo("表情包", iconVector = Icons.Filled.EmojiEmotions) { Emoji(onNav = onNav) },
            TabInfo("自定义", iconVector = Icons.Filled.EmojiEmotions) { CustomEmoji(onNav = onNav) },
        ),
    )
}

/**
 * 表情包管理
 */
@Composable
private fun Emoji(onNav: (Route) -> Unit) {
    val viewModel: EmojiViewModel = viewModel()
    val emojiGroups by viewModel.emojiGroups.observeAsState(listOf())
    var previewGroup by remember { mutableStateOf<EmojiGroupE?>(null) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(emojiGroups) { group ->
            EmojiGroupItem(group = group, onEnableChange = { enable ->
                viewModel.updateEnable(group.id, enable)
            }, onClick = {
                previewGroup = group
            })
        }
    }

    // 预览弹窗
    if (previewGroup != null) {
        EmojiPreviewDialog(
            group = previewGroup!!, onDismiss = { previewGroup = null })
    }
}

/**
 * 表情包分组Item
 */
@Composable
private fun EmojiGroupItem(
    group: EmojiGroupE, onEnableChange: (Boolean) -> Unit, onClick: () -> Unit
) {
    Card(
        onClick = onClick, modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) { // 封面图
            Box(
                modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    imageLoader = App.INSTANCE.emojiImageLoader,
                    model = group.cover,
                    contentDescription = "表情包封面",
                    modifier = Modifier
                        .size(80.dp)
                        .border(
                            width = 1.dp, color = MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(4.dp)
                        ),
                    loading = {
                        LoadingSop(40.dp)
                    })
            }
            Spacer(Modifier.height(4.dp)) // 复选框
            Row(
                verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                    onEnableChange(!group.enable)
                }) {
                Checkbox(
                    checked = group.enable, onCheckedChange = { onEnableChange(it) })
                Text("启用", fontSize = 12.sp)
            }
        }
    }
}

/**
 * 表情包预览弹窗
 */
@Composable
private fun EmojiPreviewDialog(
    group: EmojiGroupE, onDismiss: () -> Unit
) {
    val viewModel: EmojiViewModel = viewModel()
    val emojiItems by viewModel.getEmojisByGroupId(group.id).observeAsState(listOf())

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(0.9f)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("表情包预览", fontSize = 20.sp, modifier = Modifier.padding(bottom = 8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(emojiItems) { item ->
                        SubcomposeAsyncImage(
                            imageLoader = App.INSTANCE.emojiImageLoader,
                            model = item.url,
                            contentDescription = item.description,
                            loading = { LoadingSop(40.dp) },
                            modifier = Modifier
                                .size(60.dp)
                                .border(
                                    width = 1.dp, color = MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(4.dp)
                                )
                                .clickable {
                                    viewModel.recordEmojiUsage(item.url)
                                })
                    }
                }
                Text("Tips: 点击可记录到‘最近使用’")
            }
        }
    }
}

@Composable
private fun Preference(onNav: (Route) -> Unit) {
    var imageCacheDialogVisible by remember { mutableStateOf(false) }
    var emojiCacheDialogVisible by remember { mutableStateOf(false) }
    var autoReadMessage by remember { mutableStateOf(MMKVPreference.autoReadMessage) }

    Column(modifier = Modifier.fillMaxWidth()) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Text("默认排序方式", fontSize = 22.sp)
            HorizontalDivider(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    val entries = TopicSortType.entries
                    val index = entries.indexOf(MMKVPreference.topicSortType)
                    Text("版面主题: ")
                    DropdownMenuSelector(entries.map {
                        MenuItem(it.description) {
                            MMKVPreference.topicSortType = it
                        }
                    }, index)
                }
                Row {
                    val entries = CommentSortType.entries
                    val index = entries.indexOf(MMKVPreference.commentSortType)
                    Text("回复列表: ")
                    DropdownMenuSelector(entries.map {
                        MenuItem(it.description) {
                            MMKVPreference.commentSortType = it
                        }
                    }, index)
                }
            }

            Spacer(Modifier.height(12.dp))

            Text("图片显示", fontSize = 22.sp)
            HorizontalDivider(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    val entries = ImageStrategy.entries
                    val index = entries.indexOf(MMKVPreference.topicImageStrategy)
                    Text("镇楼图: ")
                    DropdownMenuSelector(entries.map {
                        MenuItem(it.description) {
                            MMKVPreference.topicImageStrategy = it
                        }
                    }, index)
                }
                Row {
                    val entries = ImageStrategy.entries
                    val index = entries.indexOf(MMKVPreference.contentImageStrategy)
                    Text("正文图: ")
                    DropdownMenuSelector(entries.map {
                        MenuItem(it.description) {
                            MMKVPreference.contentImageStrategy = it
                        }
                    }, index)
                }
            }

            Spacer(Modifier.height(12.dp))

            Text("何时显示原图", fontSize = 22.sp)
            HorizontalDivider(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    val entries = ImageStrategy.entries
                    val index = entries.indexOf(MMKVPreference.topicImageThumbnailStrategy)
                    Text("镇楼图: ")
                    DropdownMenuSelector(entries.map {
                        MenuItem(it.description) {
                            MMKVPreference.topicImageThumbnailStrategy = it
                        }
                    }, index)
                }
                Row {
                    val entries = ImageStrategy.entries
                    val index = entries.indexOf(MMKVPreference.contentImageThumbnailStrategy)
                    Text("正文图: ")
                    DropdownMenuSelector(entries.map {
                        MenuItem(it.description) {
                            MMKVPreference.contentImageThumbnailStrategy = it
                        }
                    }, index)
                }
            }

            Spacer(Modifier.height(12.dp))

            Text("缓存设置", fontSize = 22.sp)
            HorizontalDivider(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))) {
                    Text(
                        "图片缓存: ${MMKVPreference.imageCacheSizeMB}MB", modifier = Modifier
                            .padding(4.dp)
                            .clickable {
                                imageCacheDialogVisible = true
                            })
                }
                Box(Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))) {
                    Text(
                        "表情包缓存: ${MMKVPreference.emojiCacheSizeMB}MB", modifier = Modifier
                            .padding(4.dp)
                            .clickable {
                                emojiCacheDialogVisible = true
                            })
                }
            }

            Spacer(Modifier.height(12.dp))

            Text("提醒消息", fontSize = 22.sp)
            HorizontalDivider(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        autoReadMessage = !autoReadMessage
                        MMKVPreference.autoReadMessage = autoReadMessage
                    }
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("自动已读", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "开启后加载消息列表时将自动标记为已读",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Checkbox(
                    checked = autoReadMessage,
                    onCheckedChange = {
                        autoReadMessage = it
                        MMKVPreference.autoReadMessage = it
                    }
                )
            }
        }
    }

    // 图片缓存大小对话框
    if (imageCacheDialogVisible) {
        CacheSizeDialog(
            title = "图片缓存大小",
            currentValue = MMKVPreference.imageCacheSizeMB,
            onDismiss = { imageCacheDialogVisible = false },
            onConfirm = { newSize ->
                MMKVPreference.imageCacheSizeMB = newSize
                App.toast("图片缓存大小已修改，重启后生效")
            })
    }

    // 表情包缓存大小对话框
    if (emojiCacheDialogVisible) {
        CacheSizeDialog(
            title = "表情包缓存大小",
            currentValue = MMKVPreference.emojiCacheSizeMB,
            onDismiss = { emojiCacheDialogVisible = false },
            onConfirm = { newSize ->
                MMKVPreference.emojiCacheSizeMB = newSize
                App.toast("表情包缓存大小已修改，重启后生效")
            })
    }
}

@Composable
private fun CacheSizeDialog(
    title: String, currentValue: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit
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
                    steps = 18, // 50MB steps from 50 to 1000 (1000-50)/50 - 1 = 18 steps
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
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

@Composable
private fun Release(onNav: (Route) -> Unit) {
    val viewModel = viewModel<ReleaseViewModel>()
    val releaseList by viewModel.releaseList.observeAsState(emptyList())
    var dialogVisible by remember { mutableStateOf(false) }
    var selectedRelease by remember { mutableStateOf<GF2AppRelease?>(null) }

    LazyColumn(
        modifier = Modifier.padding(4.dp)
    ) {
        items(releaseList.size) { index ->
            val info = releaseList[index]
            ZebraBox(
                index, modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (info.url.isNotEmpty()) {
                            selectedRelease = info
                            dialogVisible = true
                        } else {
                            App.toast("该版本无APK可下载")
                        }
                    }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(info.tagName)
                    Text(info.body)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(SIMPLE_DATE_TIME_FORMATTER.format(info.createdAt))
                        if (info.preRelease) Text("[预览版]")
                    }
                }
            }
        }
    }

    if (dialogVisible) {
        Dialog(onDismissRequest = { dialogVisible = false }) {
            Card {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(8.dp)) {
                    Text("版本: ${selectedRelease?.tagName}", fontSize = 22.sp)
                    if (selectedRelease?.url?.isNotEmpty() == true) {
                        Box(
                            Modifier
                                .border(
                                    4.dp, MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    dialogVisible = false // 下载APK
                                    App.INSTANCE.downloadManager.enqueue(selectedRelease!!.url, dir = "gf2exiliumbbs/apk")
                                    App.toast("开始下载: ${selectedRelease!!.filename}")
                                }) {
                            Text(selectedRelease!!.filename, fontSize = 18.sp, modifier = Modifier.padding(16.dp))
                        }
                    }
                }

            }
        }
    }
}

// ========== 自定义表情包分组管理 ==========

@Composable
private fun CustomEmoji(onNav: (Route) -> Unit) {
    val viewModel: CustomEmojiViewModel = viewModel()
    val groups by viewModel.groupList.observeAsState(listOf())
    var showCreateDialog by remember { mutableStateOf(false) }
    var manageGroupId by remember { mutableStateOf<Long?>(null) }
    var deleteGroupId by remember { mutableStateOf<Long?>(null) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showCreateDialog = true }, modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "新建")
                    Spacer(Modifier.width(4.dp))
                    Text("新建分组")
                }
                FilledTonalButton(
                    onClick = { viewModel.importGroupFromClipboard() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "导入")
                    Spacer(Modifier.width(4.dp))
                    Text("导入")
                }
            }
        }

        items(groups) { group ->
            CustomEmojiGroupItem(
                group = group,
                onToggleEnable = { viewModel.toggleEnable(group.id, it) },
                onManage = { manageGroupId = group.id },
                onDelete = { deleteGroupId = group.id },
                onShare = {
                    scope.launch {
                        if (group.subscribeUrl != null) {
                            App.INSTANCE.copyText(
                                group.subscribeUrl, toast = "订阅地址已复制到剪贴板"
                            )
                        } else {
                            val json = viewModel.exportGroupToJson(group.id)
                            if (json != null) {
                                App.INSTANCE.copyText(json, toast = "分组信息已复制到剪贴板")
                            } else {
                                App.toast("导出分组信息失败")
                            }
                        }
                    }
                })
        }
    }

    if (showCreateDialog) {
        CreateCustomEmojiGroupDialog(
            viewModel = viewModel,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, prefix, url, isSubscribed ->
                viewModel.createGroup(name, prefix, url, isSubscribed)
                showCreateDialog = false
            })
    }

    if (manageGroupId != null) {
        val manageGroup = groups.find { it.id == manageGroupId }
        if (manageGroup != null) {
            ManageCustomEmojiGroupDialog(
                group = manageGroup, onDismiss = { manageGroupId = null })
        } else {
            manageGroupId = null
        }
    }

    if (deleteGroupId != null) {
        AlertDialog(
            onDismissRequest = { deleteGroupId = null },
            title = { Text("删除分组") },
            text = { Text("确定要删除这个分组吗？分组内的所有表情包也会一并删除，不可恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteGroup(deleteGroupId!!)
                        deleteGroupId = null
                    }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteGroupId = null }) { Text("取消") }
            })
    }
}

@Composable
private fun CustomEmojiGroupItem(
    group: CustomEmojiGroupE, onToggleEnable: (Boolean) -> Unit, onManage: () -> Unit, onDelete: () -> Unit, onShare: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.name.ifEmpty { "订阅分组" }, fontSize = 18.sp)
                    if (!group.isSubscribed) {
                        Text("前缀: ${group.prefix}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (group.isSubscribed && group.subscribeUrl != null) {
                        Text(
                            "订阅: ${group.subscribeUrl.take(50)}...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (group.lastSubscribeUpdateTime != null) {
                        Text(
                            "更新: ${
                                SIMPLE_DATE_TIME_FORMATTER.format(
                                    java.time.ZonedDateTime.ofInstant(
                                        java.time.Instant.ofEpochMilli(
                                            group.lastSubscribeUpdateTime!!
                                        ), java.time.ZoneId.systemDefault()
                                    )
                                )
                            }", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                    onToggleEnable(!group.enable)
                }) {
                    Checkbox(checked = group.enable, onCheckedChange = { onToggleEnable(it) })
                    Text("启用", fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onManage) {
                    Icon(if (group.isSubscribed) Icons.Filled.Visibility else Icons.Filled.Edit, contentDescription = "管理")
                    Spacer(Modifier.width(4.dp))
                    Text(if (group.isSubscribed) "查看" else "管理")
                }
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = "分享")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除分组", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun CreateCustomEmojiGroupDialog(
    viewModel: CustomEmojiViewModel,
    onDismiss: () -> Unit,
    onConfirm: (name: String, prefix: String, subscribeUrl: String?, isSubscribed: Boolean) -> Unit
) {
    var isSubscribeMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var prefix by remember { mutableStateOf("") }
    var subscribeUrl by remember { mutableStateOf("") }
    var prefixError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadPresetList()
    }
    val presetList by viewModel.presetList.observeAsState(emptyList())

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("新建分组", fontSize = 20.sp)
                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = !isSubscribeMode, onClick = { isSubscribeMode = false })
                    Text("手动创建", modifier = Modifier.clickable { isSubscribeMode = false })
                    Spacer(Modifier.width(16.dp))
                    RadioButton(selected = isSubscribeMode, onClick = { isSubscribeMode = true })
                    Text("订阅地址创建", modifier = Modifier.clickable { isSubscribeMode = true })
                }

                Spacer(Modifier.height(12.dp))

                if (isSubscribeMode) {
                    if (presetList.isNotEmpty()) {
                        Text("预设分组", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presetList.forEach { preset ->
                                AssistChip(onClick = { subscribeUrl = preset.url }, label = { Text(preset.name) })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    OutlinedTextField(
                        value = subscribeUrl,
                        onValueChange = { subscribeUrl = it },
                        label = { Text("订阅地址") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("分组名") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = {
                            if (it.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*$")) || it.isEmpty()) {
                                prefix = it
                                prefixError = null
                            } else {
                                prefixError = "仅允许英文、数字和下划线，且以字母开头"
                            }
                        },
                        label = { Text("分组文件名前缀（纯英文）") },
                        isError = prefixError != null,
                        supportingText = prefixError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (isSubscribeMode) {
                                if (subscribeUrl.isBlank()) {
                                    App.toast("请输入订阅地址")
                                    return@Button
                                }
                                onConfirm("", "", subscribeUrl, true)
                            } else {
                                if (name.isBlank() || prefix.isBlank()) {
                                    App.toast("请填写完整信息")
                                    return@Button
                                }
                                onConfirm(name, prefix, null, false)
                            }
                        }) { Text("确认") }
                }
            }
        }
    }
}

@Composable
private fun ManageCustomEmojiGroupDialog(
    group: CustomEmojiGroupE, onDismiss: () -> Unit
) {
    val viewModel: CustomEmojiViewModel = viewModel()
    val emojis by viewModel.getEmojisByGroupId(group.id).observeAsState(listOf())
    val loading by viewModel.uploadLoading.observeAsState(false)
    val updateLoading by viewModel.updateLoading.observeAsState(false)
    var editItemId by remember { mutableStateOf<Long?>(null) }
    var editName by remember { mutableStateOf("") }
    var deleteConfirmItemId by remember { mutableStateOf<Long?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        uris.forEachIndexed { index, uri ->
            val name = "表情${System.currentTimeMillis()}_$index"
            viewModel.uploadAndAddEmoji(group.id, name, uri, group.prefix)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(0.95f)) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("分组管理", fontSize = 20.sp)
                    if (group.isSubscribed != true) {
                        FilledTonalButton(
                            onClick = { imagePickerLauncher.launch("image/*") }, enabled = !loading
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "添加")
                            Spacer(Modifier.width(4.dp))
                            Text("添加表情")
                        }
                    }
                }

                if (loading) {
                    Spacer(Modifier.height(8.dp))
                    Text("正在上传...", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                if (emojis.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp), contentAlignment = Alignment.Center
                    ) {
                        Text("暂无表情", fontSize = 16.sp)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(emojis) { emoji ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)
                            ) { // 图片区域，含删除按钮叠加
                                Box(modifier = Modifier.size(80.dp)) {
                                    SubcomposeAsyncImage(
                                        imageLoader = App.INSTANCE.emojiImageLoader,
                                        model = emoji.imageUrl,
                                        contentDescription = emoji.name,
                                        loading = { LoadingSop(40.dp) },
                                        modifier = Modifier
                                            .size(80.dp)
                                            .align(Alignment.Center)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                    )
                                    if (!group.isSubscribed) { // 红X删除按钮 ↖ 右上角
                                        IconButton(
                                            onClick = { deleteConfirmItemId = emoji.id },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(24.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = "删除",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } // 名称居中显示在图片下方，点击触发改名
                                Text(
                                    emoji.name,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .clickable(enabled = !group.isSubscribed) {
                                            editItemId = emoji.id
                                            editName = emoji.name
                                        })
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                if (group.isSubscribed) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { // 订阅分组显示更新时间
                        Text(
                            "上次更新: ${
                                group.lastSubscribeUpdateTime?.let {
                                    SIMPLE_DATE_TIME_FORMATTER.format(
                                        java.time.ZonedDateTime.ofInstant(
                                            java.time.Instant.ofEpochMilli(it), java.time.ZoneId.systemDefault()
                                        )
                                    )
                                } ?: "从未更新"
                            }", fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterVertically))
                        Spacer(Modifier.width(8.dp))

                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Button(
                            onClick = {
                                group.subscribeUrl?.let { url ->
                                    viewModel.subscribeUpdate(group.id, url, force = true)
                                }
                            }, enabled = !updateLoading
                        ) {
                            if (updateLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp
                                )
                            } else {
                                Text("立即更新")
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = onDismiss) { Text("关闭") }
                    }
                }
            }
        }
    }

    // 重命名对话框
    if (editItemId != null) {
        Dialog(onDismissRequest = { editItemId = null }) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("重命名表情", fontSize = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { editItemId = null }) { Text("取消") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            viewModel.updateEmojiName(editItemId!!, editName)
                            editItemId = null
                        }) { Text("确认") }
                    }
                }
            }
        }
    }

    // 删除确认对话框
    if (deleteConfirmItemId != null) {
        AlertDialog(
            onDismissRequest = { deleteConfirmItemId = null },
            title = { Text("删除表情") },
            text = { Text("确定要删除这个表情吗？删除后不可恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteEmojiItem(deleteConfirmItemId!!)
                        deleteConfirmItemId = null
                    }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmItemId = null }) { Text("取消") }
            })
    }
}