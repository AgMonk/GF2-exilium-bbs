package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.RoomPreferences
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.GF2AppRelease
import kot.gin.gf2exiliumbbs.enums.ImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.utils.downloadManager
import kot.gin.gf2exiliumbbs.utils.enqueue
import kot.gin.gf2exiliumbbs.viewModel.EmojiViewModel
import kot.gin.gf2exiliumbbs.viewModel.ReleaseViewModel
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.TopicSortType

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
                    Text("图片缓存: ${MMKVPreference.imageCacheSizeMB}MB", modifier = Modifier
                        .padding(4.dp)
                        .clickable {
                            imageCacheDialogVisible = true
                        })
                }
                Box(Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))) {
                    Text("表情包缓存: ${MMKVPreference.emojiCacheSizeMB}MB", modifier = Modifier
                        .padding(4.dp)
                        .clickable {
                            emojiCacheDialogVisible = true
                        })
                }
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