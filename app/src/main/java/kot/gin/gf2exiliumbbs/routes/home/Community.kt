package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyGroup
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicCategory
import kot.gin.gf2exiliumbbs.datasource.DataSourceBox
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.routes.Route.Companion.toRoute
import kot.gin.gf2exiliumbbs.viewModel.CategoryViewModel
import kot.gin.gf2exiliumbbs.viewModel.home.CommunityViewModel
import kot.gin.retrofit.enums.StrategyModuleType
import kot.gin.retrofit.response.index.BannerInfo
import kot.gin.retrofit.response.user.UserRecommend
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * TabPage-社区
 */
@Composable
fun Community(onNav: (Route) -> Unit) {
    Column {
        Banner(onNav = onNav) // tabPager
        TabRowPager(
            tabList = listOf(
                TabInfo("版面", R.drawable.ic_dashboard_24) { CategoryList(onNav = onNav) },
                TabInfo("话题", R.drawable.ic_grid_3x3_24) { HotTheme(onNav = onNav) },
                TabInfo("攻略", R.drawable.ic_recommend_24) { StrategyGroups(onNav = onNav) },
                TabInfo("推荐", iconVector = Icons.Filled.Person) { UserRecommend(onNav = onNav) },
            ),
        )
    }

}

/**
 * 轮播图
 * @param duration 轮播间隔时间(秒)
 */
@Composable
private fun Banner(duration: Int = 5, onNav: (Route) -> Unit) {
    val viewModel: CommunityViewModel = viewModel()
    val context = LocalContext.current
    val banners by viewModel.bannerLiveData.observeAsState(listOf())

    if (banners.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LoadingSop(64.dp)
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })
    var currentPageKey by remember { mutableIntStateOf(0) } // 自动滚动
    if (duration > 0) {
        val isDragged by pagerState.interactionSource.collectIsDraggedAsState() // 当用户未操作时，才执行自动滚动
        if (isDragged.not()) {
            with(pagerState) {
                LaunchedEffect(key1 = currentPageKey) {
                    launch {
                        delay(timeMillis = duration * 1000L)
                        val nextPage = (currentPage + 1).mod(pageCount)
                        animateScrollToPage(page = nextPage)
                        currentPageKey = nextPage
                    }
                }
            }
        }
    }

    Box {
        HorizontalPager(state = pagerState, pageSpacing = 8.dp) { page ->
            val item = banners[page]
            SubcomposeAsyncImage(
                model = item.imgAddr, contentDescription = "轮播图片", loading = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LoadingSop(64.dp)
                    }
                }, modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val route = item.jumpAddr.toRoute()
                        if (item.jumpType == BannerInfo.JumpType.INNER_LINK && route != null) {
                            onNav(route)
                        } else if (item.jumpType == BannerInfo.JumpType.OUT_LINK) {
                            App.openUrl(item.jumpAddr, context)
                        }
                    })
        }

        if (pagerState.pageCount > 1) { // 页数指示器
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            ) {
                repeat(banners.size) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(if (it == pagerState.currentPage) Color.Blue else Color.Gray)
                            .width(10.dp)
                            .height(10.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
        }
    }
}

/**
 * 版面列表
 */
@Composable
fun CategoryList(onNav: (Route) -> Unit) {
    val viewModel: CategoryViewModel = viewModel { CategoryViewModel() }
    val categories by viewModel.categoryList.observeAsState(listOf())
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(categories.size) { Category(categories[it], onNav = onNav) }
    }
}

@Composable
private fun Category(item: GF2TopicCategory, onNav: (Route) -> Unit) {
    Card(onClick = { onNav(Route.Category(item.id)) }) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = if (item.discoverPage) item.imgC else item.img,
                contentDescription = "版面图标",
                modifier = Modifier.size(50.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(item.name, fontSize = 22.sp)
        }
    }
}

/**
 * 热门话题
 */
@Composable
fun HotTheme(onNav: (Route) -> Unit) {
    val viewModel: CommunityViewModel = viewModel()
    val hotThemes by viewModel.hotThemeLiveData.observeAsState(listOf())

    if (hotThemes.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LoadingSop(64.dp)
        }
        return
    }

    Column(Modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(hotThemes.size) {
                Text("#${hotThemes[it].name}", fontSize = 32.sp, modifier = Modifier.clickable {
                    onNav(Route.Theme(hotThemes[it].id))
                })
            }
        }
        Row(
            horizontalArrangement = Arrangement.Center, modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) { Button(onClick = { onNav(Route.ThemeCenter) }) { Text("话题中心") } }
    }
}


/**
 * 推荐关注
 */
@Composable
fun UserRecommend(modifier: Modifier = Modifier, onNav: (Route) -> Unit) {
    val viewModel: CommunityViewModel = viewModel()

    DataSourceBox(viewModel.userRecommendDataSource) { users ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(users.size) { index ->
                UserRecommendCard(
                    user = users[index], onNav = onNav
                )
            }
        }
    }
}

/**
 * 推荐用户卡片
 */
@Composable
private fun UserRecommendCard(user: UserRecommend, onNav: (Route) -> Unit) {
    var isFollowed by remember { mutableStateOf(user.isFollow) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) { // 头像 - 点击跳转到用户中心
            Box(
                modifier = Modifier.clickable {
                    onNav(Route.UserCenter(user.uid))
                }) {
                Avatar(
                    size = 48.dp, avatar = user.avatar
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 昵称 - 点击跳转到用户中心
            Text(
                text = user.nickName, maxLines = 1, modifier = Modifier.clickable {
                    onNav(Route.UserCenter(user.uid))
                })

            Spacer(modifier = Modifier.height(4.dp))

            // 关注按钮
            Button(
                onClick = {
                    if (!loading) {
                        scope.launch {
                            loading = true
                            try {
                                Repo.get().userApi.follow(user.uid).awaitSuspend()
                                isFollowed = !isFollowed
                                user.isFollow = isFollowed
                                toast(if (isFollowed) "关注成功" else "已取消关注")
                            } catch (e: Exception) {
                                e.printStackTrace()
                                toast("操作失败: ${e.message}")
                            } finally {
                                loading = false
                            }
                        }
                    }
                }, enabled = !loading, colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowed) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.primary,
                    contentColor = if (isFollowed) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onPrimary
                ), modifier = Modifier.fillMaxWidth()
            ) {
                if (loading) {
                    LoadingSop(size = 16.dp)
                } else {
                    Text(
                        text = if (isFollowed) "已关注" else "关注",
                    )
                }
            }
        }
    }
}

/**
 * 攻略分组
 */
@Composable
private fun StrategyGroups(modifier: Modifier = Modifier, onNav: (Route) -> Unit) {
    val viewModel: CommunityViewModel = viewModel()
    val groups by viewModel.strategyGroupList.observeAsState(listOf())

    val state = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state)
            .padding(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        groups.forEach { group ->

            //        }

            //        items(groups.size) { index ->
            //            val group = groups[index]
            StrategyGroupCard(
                group = group, onNav = onNav
            )
        }
    }
}

@Composable
private fun StrategyGroupCard(
    group: GF2StrategyGroup, onNav: (Route) -> Unit
) {
    val viewModel: CommunityViewModel = viewModel()
    val modules by viewModel.strategyModuleList.observeAsState(listOf())
    val list = modules.filter { it.groupId == group.id }
    var selectedIndex by remember { mutableIntStateOf(0) }


    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                group.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp)
            )

            if (list.isNotEmpty()) { // 标签行
                if (list.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        list.forEachIndexed { index, module ->
                            val isSelected = index == selectedIndex
                            Box(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.error
                                        else Color.Transparent
                                    )
                                    .clickable { selectedIndex = index }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Text(
                                    text = module.name, color = if (isSelected) MaterialTheme.colorScheme.onError
                                    else MaterialTheme.colorScheme.onSurface, fontWeight = if (isSelected) FontWeight.Bold
                                    else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                if (list.size > 1) Spacer(modifier = Modifier.height(8.dp))

                // 选中的标签内容
                StrategyModuleContent(
                    groupTitle = group.title,
                    moduleId = list[selectedIndex].id, onNav = onNav
                )
            }
        }
    }
}

@Composable
private fun StrategyModuleContent(
    groupTitle: String, moduleId: Int, onNav: (Route) -> Unit
) {
    val viewModel: CommunityViewModel = viewModel()
    val details by viewModel.strategyDetailList.observeAsState(listOf())
    val context = LocalContext.current

    if (details.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp), contentAlignment = Alignment.Center
        ) {
            Text("暂无数据")
        }
        return
    }


    val list = details.filter { it.moduleId == moduleId }

    val width = if (groupTitle == "角色攻略") 64.dp else 110.dp

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        list.forEach {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier
                    .width(width)
                    .clickable {
                        if (it.contentType == StrategyModuleType.SINGLE) {
                            val route = it.content.toRoute()
                            if (route != null) {
                                onNav(route)
                            } else {
                                App.openUrl(it.content, context)
                            }
                        } else {
                            onNav(Route.StrategyCollection(it.id))
                        }
                    }) {
                AsyncImage(model = it.imgUrl, contentDescription = "主题封面")
                Text(it.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

