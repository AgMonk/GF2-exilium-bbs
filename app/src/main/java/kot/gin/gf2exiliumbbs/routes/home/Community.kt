package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.composable.TodoComp
import kot.gin.gf2exiliumbbs.datasource.DataSourceBox
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.viewModel.home.CommunityViewModel
import kot.gin.retrofit.response.index.BannerInfo
import kot.gin.retrofit.response.index.TopicCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * TabPage-社区
 */
@Composable
fun Community(onNav: (Route) -> Unit) {
    Column {
        Banner(onNav = onNav)
        // tabPager
        TabRowPager(
            tabList = listOf(
                TabInfo("版面", R.drawable.ic_dashboard_24) { CategoryList(onNav = onNav) },
                TabInfo("话题", R.drawable.ic_grid_3x3_24) { HotTheme(onNav = onNav) },
                TabInfo("推荐", iconVector = Icons.Filled.Person) { UserRecommend(onNav = onNav) },
                TabInfo("攻略", R.drawable.ic_recommend_24) { StrategyList(onNav = onNav) },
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

    DataSourceBox(viewModel.bannerDataSource) { banners ->
        val pagerState = rememberPagerState(pageCount = { banners.size })
        var currentPageKey by remember { mutableIntStateOf(0) }
        // 自动滚动
        if (duration > 0) {
            val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
            // 当用户未操作时，才执行自动滚动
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
                            if (item.jumpType == BannerInfo.JumpType.INNER_LINK) {
                                val route = Route.parseFromUrl(item.jumpAddr)
                                if (route != null) {
                                    onNav(route)
                                } else {
                                    App.openUrl(item.jumpAddr, context)
                                }
                            }
                            if (item.jumpType == BannerInfo.JumpType.OUT_LINK) {
                                // 打开浏览器
                                App.openUrl(item.jumpAddr, context)
                            }
                        })
            }

            if (pagerState.pageCount > 1) {
                // 页数指示器
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                ) {
                    repeat(banners!!.size) {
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


}

/**
 * 版面列表
 */
@Composable
fun CategoryList(modifier: Modifier = Modifier, onNav: (Route) -> Unit) {
    val viewModel: CommunityViewModel = viewModel()
    DataSourceBox(viewModel.categoryDataSource) { list ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(list.size) { Category(list[it], onNav = onNav) }
        }
    }
}

@Composable
private fun Category(item: TopicCategory, onNav: (Route) -> Unit) {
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
    DataSourceBox(viewModel.hotThemeDataSource) { list ->
        Column(Modifier.fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(list.size) {
                    Text("#${list[it].name}", fontSize = 32.sp, modifier = Modifier.clickable {
                        onNav(Route.Theme(list[it].id))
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
}


/**
 * 推荐关注
 */
@Composable
fun UserRecommend(modifier: Modifier = Modifier, onNav: (Route) -> Unit) {
    TodoComp("推荐关注")
}

/**
 * 攻略列表
 */
@Composable
fun StrategyList(modifier: Modifier = Modifier, onNav: (Route) -> Unit) {
    TodoComp("攻略列表")
}

