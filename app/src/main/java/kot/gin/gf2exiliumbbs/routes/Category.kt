package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.DropdownMenuButton
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.RefreshActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.routes.Route.Topic
import kot.gin.gf2exiliumbbs.ui.theme.green
import kot.gin.gf2exiliumbbs.viewModel.CategoryViewModel
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.response.topic.TopicInfo
import kot.gin.retrofit.response.topic.TopicTopped
import kotlinx.coroutines.launch
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryRoute(route: Route.Category, onNav: (Route) -> Unit) {
    val viewModel = viewModel<CategoryViewModel> { CategoryViewModel(route.categoryId) }
    val categories by viewModel.categoryDataSource.also { it.firstQuery() }.data.observeAsState(listOf())
    val sortType by viewModel.sortType.observeAsState()
    val flow by viewModel.topicFlow.observeAsState()
    val pagingItems = flow?.collectAsLazyPagingItems()
    // 界面数据
    val state = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val sortMenu = TopicSortType.entries.map {
        MenuItem(it.description, trailingIcon = {
            if (sortType == it) Icon(Icons.Filled.Check, contentDescription = "当前选中的排序方式")
        }) { viewModel.sortType.postValue(it) }
    }

    fun openTopic(topicId: Int) = onNav(Topic(topicId))
    Scaffold(
        modifier = Modifier.fillMaxSize(), topBar = {
            TopAppBar(
                title = { Text(categories.firstOrNull { it.id == route.categoryId }?.name ?: "版面名称") },
                //  右侧菜单按钮
                actions = {
                    // 排序选择按钮
                    DropdownMenuButton(
                        icon = { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "排序按钮") },
                        list = sortMenu
                    )
                    OpenLinkActionButton(onNav = onNav)
                    MessageActionButton(onNav = onNav)
                    SearchActionButton(onNav = onNav)
                    RefreshActionButton {
                        coroutineScope.launch {
                            state.scrollToItem(0)
                        }
                        pagingItems?.refresh()
                    }
                })
        }) { innerPadding ->
        LazyColumn(state = state, modifier = Modifier.padding(innerPadding)) {
            // 常规贴
            items(pagingItems?.itemCount ?: 0, key = { it }) {
                pagingItems?.get(it)?.let { info ->
                    val (topic, topped) = info
                    if (topic != null) TopicFrame(it, onClick = { openTopic(topic.topicId) }) {
                        TopicCard(topic)
                    }
                    if (topped != null) TopicFrame(it, onClick = { openTopic(topped.topicId) }) {
                        ToppedCard(topped)
                    }

                }
            }

            when (pagingItems?.loadState?.append) {
                is LoadState.Loading -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            LoadingSop(64.dp)
                        }
                    }
                }

                is LoadState.Error -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pagingItems.retry()
                                }, horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "加载失败, 点击重试")
                        }
                    }
                }

                else -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text(text = "没有更多了")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicFrame(
    index: Int, onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (index % 2 == 0) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer
            )
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onClick() },
        content = content,
    )
}

@Composable
private fun TopicCard(info: TopicInfo) {
    val pictures = info.picList ?: listOf()

    Column {
        // 标题，赞回数
        Row {
            Text(info.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("回:${info.commentNum}")
            Spacer(Modifier.width(2.dp))
            Text("赞:${info.likeNum}", color = if (info.isLike) green else Color.Unspecified)
        }
        // 正文摘要
        if (info.content.isNotEmpty()) Text(
            info.content, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.graphicsLayer { alpha = 0.6f })

        //  镇楼图
        if (pictures.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pictures.subList(0, pictures.size.coerceAtMost(3)).forEach { url ->
                    SubcomposeAsyncImage(
                        model = url, contentDescription = "镇楼图", loading = {
                            LoadingSop(64.dp)
                        }, modifier = Modifier
                            .size(100.dp)
                            .clickable { toastDev("打开图片预览") })
                }
            }
        }

        // 底部信息
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    AsyncImage(
                        model = info.userAvatar, contentDescription = "头像", modifier = Modifier
                            .clip(CircleShape)
                            .size(32.dp)
                    )
                    info.avatarFrame.takeIf { it.isNotEmpty() }?.let {
                        AsyncImage(
                            model = it, contentDescription = "头像框", modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Text("${info.userNickName} Lv${info.userLevel}")
            }
            SimpleDateTime(info.createDateTime)
        }
    }
}

@Composable
private fun ToppedCard(item: TopicTopped) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.border(
                width = 2.dp, color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(4.dp)
            )
        ) {
            Text(item.type, Modifier.padding(2.dp))
        }
        Spacer(Modifier.width(4.dp))
        Column {
            // 标题
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 22.sp, maxLines = 2)
            // 时间
            Text(
                item.createDateTime.withZoneSameInstant(ZoneId.systemDefault())
                    .format(SIMPLE_DATE_TIME_FORMATTER), modifier = Modifier.graphicsLayer { alpha = 0.7f })
        }
    }

}