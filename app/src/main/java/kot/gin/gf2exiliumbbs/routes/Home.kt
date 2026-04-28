package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import kot.gin.gf2exiliumbbs.R
import kotlinx.coroutines.launch


/**
 * 页面状态
 * @param name 页面名称（底部导航按钮名称）
 * @param icon 底部导航栏icon
 * @param content 页面正文内容
 * @constructor
 */
data class PageState(
    val name: String,
    val icon: @Composable () -> Unit,
    val content: @Composable () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoute(onNav: (Route) -> Unit) {
    val states = listOf(
        PageState(
            "日常",
            { Icon(Icons.Rounded.DateRange, contentDescription = null) },
            { Text("日常") }),
        PageState(
            "社区",
            { Icon(Icons.Rounded.Home, contentDescription = null) },
            { Text("社区") }),
        PageState(
            "设置",
            { Icon(Icons.Rounded.Settings, contentDescription = null) },
            { Text("设置") }),
    )
    // 选中的index
    var selectedIndex by remember { mutableIntStateOf(1) }
    // 分页器状态
    val pagerState = rememberPagerState(pageCount = { states.size }, initialPage = 1)
    val coroutineScope = rememberCoroutineScope()
    // 监控当前页的变化，切换页面时同步修改  selectedIndex 的值，无论是通过手势操作还是点击按钮均会触发
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            selectedIndex = page
        }
    }
    // 界面
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(R.string.app_name)) },
                // todo 右侧菜单按钮
                actions = {
                    //todo 打开链接按钮
                    //todo 提醒消息
                    IconButton(onClick = { onNav(Route.Search) }) {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = "搜索")
                    }
                },
                // todo 左侧菜单按钮
                navigationIcon = {
                    IconButton(onClick = {
                        //todo 打开侧边栏
                    }) {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = "用户按钮")
                    }
                }
            )
        },
        // 底部导航栏
        bottomBar = {
            NavigationBar {
                states.forEachIndexed { index, state ->
                    NavigationBarItem(
                        // 按钮名称
                        label = { Text(state.name) },
                        // 按钮是否已选中，根据按钮序号与 selectedIndex 是否一致来决定
                        selected = selectedIndex == index,
                        // 点击按钮时的操作，通过 pagerState 切换页面
                        onClick = { coroutineScope.launch { pagerState.scrollToPage(index) } },
                        // 按钮的icon
                        icon = state.icon,
                    )
                }
            }
        }
    ) { innerPadding ->
        // 横向分页器
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxHeight(),
            verticalAlignment = Alignment.Top
        ) {
            // 根据当前页数，展示对应页的正文内容
                page ->
            states[page].content()
        }
    }
}