package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.composable.LoadingCircular
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.viewModel.home.CommunityViewModel
import kot.gin.retrofit.response.index.BannerInfo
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
    }

}

/**
 * 轮播图
 * @param duration 轮播间隔时间(秒)
 */
@Composable
private fun Banner(
    duration: Int = 5,
    onNav: (Route) -> Unit,
) {
    val viewModel: CommunityViewModel = viewModel()
    val context = LocalContext.current
    val banners by viewModel.banners.observeAsState()
    val loading by viewModel.loadingBanners.observeAsState(false)

    if (loading) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            LoadingCircular(64.dp)
        }
    } else if (!banners.isNullOrEmpty()) {
        val pagerState = rememberPagerState(pageCount = { banners!!.size })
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
                val item = banners!![page]
                SubcomposeAsyncImage(
                    model = item.imgAddr,
                    contentDescription = "轮播图片",
                    loading = {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LoadingSop(64.dp)
                        }
                    },
                    modifier = Modifier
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