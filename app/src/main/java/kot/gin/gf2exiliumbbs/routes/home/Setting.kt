package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RoomPreferences
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.DropdownMenuSelector
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.enums.ImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.utils.downloadManager
import kot.gin.gf2exiliumbbs.utils.enqueue
import kot.gin.gf2exiliumbbs.viewModel.ReleaseViewModel
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.gitee.response.RepoRelease

/**
 * TabPage-设置
 */
@Composable
fun Setting(onNav: (Route) -> Unit) {
    // tabPager
    TabRowPager(
        tabList = listOf(
            TabInfo("偏好", iconVector = Icons.Filled.RoomPreferences) { Preference(onNav = onNav) },
            TabInfo("更新", iconVector = Icons.Filled.SystemUpdate) { Release(onNav = onNav) },
        ),
    )
}


@Composable
private fun Preference(onNav: (Route) -> Unit) {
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

        }
    }
}

@Composable
private fun Release(onNav: (Route) -> Unit) {
    val viewModel = viewModel<ReleaseViewModel>()
    val pagingItems = viewModel.releaseFlow.collectAsLazyPagingItems()
    var dialogVisible by remember { mutableStateOf(false) }
    var selectedRelease by remember { mutableStateOf<RepoRelease?>(null) }

    LoadingLazyColumn(
        modifier = Modifier.padding(4.dp), lazyPagingItems = pagingItems
    ) { info, index ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (info.assets.any { it.name.endsWith("apk") }) {
                        selectedRelease = info
                        dialogVisible = true
                    } else {
                        App.toast("该版本无附件可下载")
                    }
                }
                .background(
                    color = if (index % 2 == 0) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer
                )) {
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

    if (dialogVisible) {
        Dialog(onDismissRequest = { dialogVisible = false }) {
            Card {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(8.dp)) {
                    Text("版本: ${selectedRelease?.tagName}", fontSize = 22.sp)
                    selectedRelease?.assets?.filter { it.name.endsWith("apk") }?.forEach { ass ->
                        Box(
                            Modifier
                                .border(
                                    4.dp,
                                    MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    dialogVisible = false
                                    // 下载该附件
                                    App.INSTANCE.downloadManager.enqueue(ass.url, dir = "gf2exiliumbbs/apk")
                                    App.toast("开始下载: ${ass.name}")
                                }) {
                            Text(ass.name, fontSize = 18.sp, modifier = Modifier.padding(16.dp))
                        }
                    }
                }

            }
        }
    }
}