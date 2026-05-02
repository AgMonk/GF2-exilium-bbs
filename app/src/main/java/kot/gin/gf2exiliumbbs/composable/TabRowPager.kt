package kot.gin.gf2exiliumbbs.composable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.util.fastForEachIndexed
import kotlinx.coroutines.launch


/**
 * 标签信息
 * @param text 文字
 * @param iconDrawable Drawable形式的图标，图标二选一，本项优先
 * @param iconVector ImageVector形式的图标，图标二选一，本项次优先
 * @param icon 图标
 * @param content 页面内容
 * @constructor
 */
data class TabInfo(
    val text: String? = null,
    @field:DrawableRes val iconDrawable: Int? = null,
    val iconVector: ImageVector? = null,
    val icon: @Composable () -> Unit = { },
    val content: @Composable (page: Int) -> Unit,
)

/**
 * 封装
 */
@Composable
fun TabRowPager(
    modifier: Modifier = Modifier,
    tabList: List<TabInfo>,
    scrollable: Boolean = false,
    tabsAtBottom: Boolean = false,
) {
    var activeIndex by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val tabState = rememberPagerState(pageCount = { tabList.size })

    // 标签列表
    val tabs =
        @Composable { Tabs(tabList, activeIndex) { scope.launch { tabState.scrollToPage(it) } } }
    // 标签行
    val tabRow = @Composable {
        if (scrollable)
            SecondaryScrollableTabRow(selectedTabIndex = activeIndex, tabs = tabs)
        else
            PrimaryTabRow(selectedTabIndex = activeIndex, tabs = tabs)
    }

    Column(modifier = modifier) {
        if (!tabsAtBottom) tabRow()
        HorizontalPager(
            state = tabState,
            verticalAlignment = Alignment.Top,
            flingBehavior = PagerDefaults.flingBehavior(
                state = tabState, snapPositionalThreshold = 0.3f
            ),
            modifier = Modifier.weight(1f)
        ) { page ->
            tabList[page].content(page)
        }

        if (tabsAtBottom) tabRow()
    }

    // 监听页面切换，同步到tabs
    LaunchedEffect(tabState) {
        snapshotFlow { tabState.currentPage }.collect { page ->
            activeIndex = page
        }
    }
}


@Composable
fun Tabs(tabList: List<TabInfo>, activeIndex: Int, onScrollToPage: (page: Int) -> Unit) {
    tabList.fastForEachIndexed { index, tabInfo ->
        Tab(selected = activeIndex == index, onClick = { onScrollToPage(index) }, text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                tabInfo.apply {
                    // Icon
                    iconDrawable?.let { Icon(painterResource(it), contentDescription = null) }
                        ?: iconVector?.let { Icon(it, contentDescription = null) }
                        ?: icon()
                    text?.let { Text(it) }
                }
            }
        })
    }
}