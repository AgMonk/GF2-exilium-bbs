package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.DropdownMenuButton
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.ThemeRow
import kot.gin.gf2exiliumbbs.composable.ThumbnailImage
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.routes.Route.Topic
import kot.gin.gf2exiliumbbs.viewModel.CategoryViewModel
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.response.topic.TopicInfo
import kot.gin.retrofit.response.topic.TopicTopped
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryRoute(route: Route.Category, onNav: (Route) -> Unit) {
    // 主要数据
    val viewModel = viewModel<CategoryViewModel> { CategoryViewModel(route.categoryId) }
    val categories by viewModel.categoryList.observeAsState(listOf())
    val publishCategories by viewModel.publishCategoryList.observeAsState(listOf())
    val flow by viewModel.categoryFlow.observeAsState()
    val pagingItems = flow?.collectAsLazyPagingItems()

    // 界面数据
    val state = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val coroutineScope = rememberCoroutineScope()
    val isFollow = route.categoryId == 100
    val isOfficial = route.categoryId == 5

    // 子分类 Tab 状态
    var subCategoryIndex by remember { mutableIntStateOf(0) }
    val subCategoryTabs = listOf("活动", "新闻", "公告")
    val subCategoryIds = listOf<Int?>(1, 2, 3)


    // 当前排序方式、排序菜单
    val sortType by viewModel.sortType.observeAsState()
    val sortMenu = TopicSortType.entries.map {
        MenuItem(it.description, trailingIcon = {
            if (sortType == it) Icon(Icons.Filled.Check, contentDescription = "当前选中的排序方式")
        }) { viewModel.sortType.postValue(it) }
    }

    val actionMenus = listOfNotNull(
        MenuItem("打开链接", leadingIcon = { Icon(imageVector = Icons.Filled.Link, contentDescription = "打开链接") }) {
            App.openInnerUrl { onNav(it) }
        },
        MenuItem("搜索", leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "搜索") }) {
            onNav(Route.Search)
        },
        MenuItem(
            "主题历史",
            leadingIcon = { Icon(imageVector = Icons.Filled.AccessTimeFilled, contentDescription = "主题历史") }) {
            onNav(Route.TopicHistory)
        },
        MenuItem("刷新", leadingIcon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = "刷新") }) {
            coroutineScope.launch { state.scrollToItem(0) }
            pagingItems?.refresh()
        },
        if (publishCategories.any { it.id == route.categoryId }) MenuItem(
            "发布新帖", leadingIcon = { Icon(imageVector = Icons.Filled.Add, contentDescription = "发布新帖") }) {
            onNav(Route.Publish(PublishType.TOPIC_NEW, categoryId = route.categoryId))
        } else null,
    )

    fun openTopic(topicId: Int) = onNav(Topic(topicId))
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(categories.firstOrNull { it.id == route.categoryId }?.name ?: "版面名称") },
                //  右侧菜单按钮
                actions = {
                    // 排序选择按钮
                    MessageActionButton(onNav = onNav)
                    if (!isFollow) DropdownMenuButton(sortMenu) {
                        Icon(
                            Icons.AutoMirrored.Filled.Sort, contentDescription = "排序按钮"
                        )
                    }
                    DropdownMenuButton(actionMenus) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "操作菜单")
                    }
                })
        },
    ) { innerPadding ->

        Column(modifier = Modifier.padding(innerPadding)) {
            // 官方版面显示子分类 Tab 切换
            if (isOfficial) {
                SecondaryTabRow(selectedTabIndex = subCategoryIndex) {
                    subCategoryTabs.forEachIndexed { index, label ->
                        Tab(
                            selected = subCategoryIndex == index,
                            onClick = {
                                subCategoryIndex = index
                                viewModel.categorySubId.postValue(subCategoryIds[index])
                                coroutineScope.launch { state.scrollToItem(0) }
                                pagingItems?.refresh()
                            },
                            text = { Text(label) }
                        )
                    }
                }
            }

            LoadingLazyColumn(
                modifier = Modifier.fillMaxSize(), lazyPagingItems = pagingItems, state = state
            ) { info, index ->
                val (topic, topped) = info
                if (topic != null) {
                    ZebraBox(
                        index, modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                openTopic(topic.topicId)
                            }, content = { TopicCard(topic, onClickImage = { onNav(Route.ImagePreview(it)) }) }
                    )
                }
                if (topped != null) {
                    ZebraBox(
                        index, modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                openTopic(topped.topicId)
                            }, content = { ToppedCard(topped) }
                    )
                }
            }
        }
    }
}

@Composable
fun TopicCard(info: TopicInfo, onClickImage: (String) -> Unit) {
    val pictures = info.picList ?: listOf()

    Column(Modifier.padding(4.dp)) {
        // 标题，赞回数
        Row {
            Text(info.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            Text("回:${info.commentNum}")
            Spacer(Modifier.width(2.dp))
            Text("赞:${info.likeNum}", color = if (info.isLike) MaterialTheme.colorScheme.inversePrimary else Color.Unspecified)
        }
        // 正文摘要
        if (info.content.isNotEmpty()) Text(
            info.content, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.graphicsLayer { alpha = 0.6f })

        //  镇楼图
        if (pictures.isNotEmpty() && MMKVPreference.topicImageShow) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pictures.subList(0, pictures.size.coerceAtMost(3)).forEach { url ->
                    ThumbnailImage(
                        url,
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { onClickImage(url) },
                        loading = { LoadingSop(100.dp) },
                        useThumbnail = MMKVPreference.topicImageUseThumbnail
                    )


                    //                    SubcomposeAsyncImage(
                    //                        model = url, contentDescription = "镇楼图", loading = {
                    //                            LoadingSop(64.dp)
                    //                        }, modifier = Modifier
                    //                            .size(100.dp)
                    //                            .clickable { onClickImage(url) })
                }
            }
        }

        // 参与的话题
        ThemeRow(info.themeInfo) {}

        // 底部信息
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(avatar = info.userAvatar, frame = info.avatarFrame)
                Text("${info.userNickName} Lv${info.userLevel}")
                if (info.userTitle.isNotEmpty()) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "[${info.userTitle}]",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                }
                if (info.endlessFloor > 0) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "🏛️${info.endlessFloor}",
                        fontSize = 12.sp
                    )
                }
            }
            info.createDateTime?.also { SimpleDateTime(it) }
        }

        // 活动时间展示
        if (info.beginDateTime != null && info.endDateTime != null) {
            val begin = info.beginDateTime
            val end = info.endDateTime
            if (begin != null && end != null) {
                val now = ZonedDateTime.now()
                val isActive = !now.isBefore(begin) && !now.isAfter(end)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Text(
                        text = "活动时间：${begin.monthValue.toString().padStart(2, '0')}-${
                            begin.dayOfMonth.toString().padStart(2, '0')
                        } ~ ${end.monthValue.toString().padStart(2, '0')}-${end.dayOfMonth.toString().padStart(2, '0')}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isActive) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "进行中",
                            fontSize = 12.sp,
                            color = Color(0xFF4CAF50) // 绿色
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToppedCard(item: TopicTopped) {
    Row(
        modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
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
                item.createDateTime.format(SIMPLE_DATE_TIME_FORMATTER), modifier = Modifier.graphicsLayer { alpha = 0.7f })
        }
    }

}