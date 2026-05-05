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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.RefreshActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.TodoComp
import kot.gin.gf2exiliumbbs.datasource.ErrorBox
import kot.gin.gf2exiliumbbs.datasource.LoadingBox
import kot.gin.gf2exiliumbbs.datasource.base.LoadStatus
import kot.gin.gf2exiliumbbs.ui.theme.green
import kot.gin.gf2exiliumbbs.viewModel.CategoryViewModel
import kot.gin.retrofit.response.topic.TopicInfo
import kotlinx.coroutines.launch
import java.time.ZoneId

@Composable
fun CategoryRoute(route: Route.Category, onNav: (Route) -> Unit) {
    if (route.categoryId == 100) {
        FollowedTopics(onNav = onNav)
    } else {
        CategoryTopics(route.categoryId, onNav = onNav)
    }
}

@Composable
private fun FollowedTopics(onNav: (Route) -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TodoComp("关注主题")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryTopics(categoryId: Int, onNav: (Route) -> Unit) {
    val viewModel = viewModel { CategoryViewModel(categoryId) }
    val categories by viewModel.categoryDataSource.also { it.firstQuery() }.data.observeAsState(listOf())

    // 置顶帖数据
    val ttDs = viewModel.toppedTopicDataSource.also { it.firstQuery() }
    val toppedTopics by ttDs.data.observeAsState(listOf())
    val ttStatus by ttDs.status.observeAsState(LoadStatus.PREPARED)
    val dsModifier = Modifier
        .fillMaxWidth()
        .padding(4.dp)
        .height(120.dp)

    // 常规贴数据
    val flow by viewModel.categoryFlow.observeAsState()
    val pagingItems = flow?.collectAsLazyPagingItems()
    val state = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    fun openTopic(topicId: Int) = onNav(Route.Topic(topicId))

    Scaffold(
        modifier = Modifier.fillMaxSize(), topBar = {
            TopAppBar(
                title = { Text(categories.firstOrNull { it.id == categoryId }?.name ?: "版面名称") },
                //  右侧菜单按钮
                actions = {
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
            if (ttStatus == LoadStatus.LOADING) {
                item { LoadingBox(dsModifier, ttDs) }
            }
            if (ttStatus == LoadStatus.ERROR) {
                item { ErrorBox(dsModifier, ttDs) }
            }
            if (ttStatus == LoadStatus.SUCCESS) {
                // 置顶贴
                itemsIndexed(toppedTopics) { index, it ->
                    TopicFrame(index, onClick = { openTopic(it.topicId) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openTopic(it.topicId) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.border(
                                    width = 2.dp, color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(4.dp)
                                )
                            ) {
                                Text(it.type, Modifier.padding(2.dp))
                            }
                            Spacer(Modifier.width(4.dp))
                            Column {
                                // 标题
                                Text(it.title, fontWeight = FontWeight.Bold, fontSize = 22.sp, maxLines = 2)
                                // 时间
                                Text(
                                    it.createDateTime.withZoneSameInstant(ZoneId.systemDefault())
                                        .format(SIMPLE_DATE_TIME_FORMATTER), modifier = Modifier.graphicsLayer { alpha = 0.7f })
                            }
                        }
                    }
                }
            }
            item {
                HorizontalDivider(Modifier, 3.dp, DividerDefaults.color)
            }
            // 常规贴
            if (pagingItems != null) {
                items(pagingItems.itemCount, key = { it }) {
                    pagingItems[it]?.let { info ->
                        TopicFrame(it + toppedTopics.size, onClick = { openTopic(info.topicId) }) {
                            TopicCard(info)
                        }

                    }
                }

                when (pagingItems.loadState.append) {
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
}

@Composable
fun TopicFrame(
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
