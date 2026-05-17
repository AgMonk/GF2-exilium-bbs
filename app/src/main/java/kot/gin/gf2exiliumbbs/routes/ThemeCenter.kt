package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.viewModel.ThemeCenterViewModel
import kot.gin.retrofit.response.theme.ThemeDetail
import kotlinx.coroutines.launch

/**
 * 话题中心
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeCenterRoute(route: Route.ThemeCenter, onNav: (Route) -> Unit) {
    val viewModel = viewModel<ThemeCenterViewModel>()
    val pagingItems = viewModel.themeFlow.collectAsLazyPagingItems()

    val state = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("话题中心") },
                actions = {
                    IconButton(onClick = {
                        coroutineScope.launch {
                            state.scrollToItem(0)
                            pagingItems.refresh()
                        }
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                    MessageActionButton(onNav = onNav)
                }
            )
        }
    ) { innerPadding ->
        LoadingLazyColumn(
            modifier = Modifier.padding(innerPadding),
            lazyPagingItems = pagingItems,
            state = state
        ) { theme, index ->
            ThemeCard(
                theme = theme,
                onClick = { theme.id?.let { onNav(Route.Theme(it)) } }
            )
        }
    }
}

/**
 * 话题卡片
 * @param theme 话题详情
 * @param onClick 点击回调
 */
@Composable
fun ThemeCard(theme: ThemeDetail, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 左侧：封面图（正方形）
            if (theme.showPic.isNotEmpty()) {
                AsyncImage(
                    model = theme.showPic,
                    contentDescription = "话题封面",
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.Top),
                    contentScale = ContentScale.Crop
                )
            }

            // 右侧：文本信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 话题名称
                Text(
                    text = theme.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                // 描述
                if (theme.desc.isNotEmpty()) {
                    Text(
                        text = theme.desc,
                        maxLines = 3,
                        fontSize = 14.sp,
                        modifier = Modifier.graphicsLayer { alpha = 0.7f }
                    )
                }

                // 阅读数和讨论数
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "阅读 ${theme.viewNum}",
                        fontSize = 12.sp,
                        modifier = Modifier.graphicsLayer { alpha = 0.6f }
                    )
                    Text(
                        text = "讨论 ${theme.discussNum}",
                        fontSize = 12.sp,
                        modifier = Modifier.graphicsLayer { alpha = 0.6f }
                    )
                }
            }
        }
    }
}