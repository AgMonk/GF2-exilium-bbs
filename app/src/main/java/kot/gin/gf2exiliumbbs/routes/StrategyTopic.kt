package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.ThumbnailImage
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.viewModel.StrategyViewModel
import kot.gin.retrofit.response.strategy.TopicStrategy
import kotlinx.coroutines.launch

/**
 * 攻略主题列表页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyTopicRoute(route: Route.StrategyTopic, onNav: (Route) -> Unit) {
    // ViewModel
    val viewModel = viewModel<StrategyViewModel> { StrategyViewModel(route.classifyId) }
    val pagingItems = viewModel.topicFlow.collectAsLazyPagingItems()

    // 界面状态
    val state = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(route.title.ifEmpty { "攻略主题" }) },
                actions = {
                    // 刷新按钮
                    IconButton(onClick = {
                        coroutineScope.launch { state.scrollToItem(0) }
                        pagingItems.refresh()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        LoadingLazyColumn(
            modifier = Modifier.padding(innerPadding),
            lazyPagingItems = pagingItems,
            state = state
        ) { topic, index ->
            ZebraBox(
                index = index,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNav(Route.Topic(topic.topicId)) },
                content = {
                    StrategyTopicCard(topic = topic)
                }
            )
        }
    }
}

/**
 * 攻略主题卡片组件
 * @param topic 攻略主题信息
 */
@Composable
fun StrategyTopicCard(topic: TopicStrategy) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp)) {
        androidx.compose.foundation.layout.Row {
            // 封面图片（左侧，占1/3宽度）
            if (topic.cover.isNotEmpty()) {
                ThumbnailImage(
                    url = topic.cover,
                    modifier = Modifier
                        .width(120.dp)
                        .padding(4.dp),
                    loading = { LoadingSop(120.dp) },
                    useThumbnail = MMKVPreference.topicImageUseThumbnail
                )
            }

            // 右侧内容区域
            Column(modifier = Modifier.weight(1f)) {
                // 标题
                Text(
                    text = topic.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium
                )

                // 描述
                if (topic.desc.isNotEmpty()) {
                    Text(
                        text = topic.desc,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}