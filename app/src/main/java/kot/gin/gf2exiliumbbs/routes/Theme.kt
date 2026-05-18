package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.viewModel.ThemeViewModel
import kotlinx.coroutines.launch

/**
 * 话题详情
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeRoute(route: Route.Theme, onNav: (Route) -> Unit) {
    val viewModel = viewModel<ThemeViewModel> { ThemeViewModel(route.themeId) }

    val themeDetail by viewModel.themeDetail.collectAsState()
    val pagingItems = viewModel.topicFlow.collectAsLazyPagingItems()

    val state = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(themeDetail?.themeInfo?.name ?: "话题详情") },
                actions = {
                    MessageActionButton(onNav = onNav)
                    IconButton(onClick = {
                        coroutineScope.launch {
                            state.scrollToItem(0)
                            pagingItems.refresh()
                        }
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            themeDetail?.let { detail ->
                ThemeCard(theme = detail.themeInfo) {}
            }

            LoadingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                lazyPagingItems = pagingItems,
                state = state
            ) { topic, index ->
                ZebraBox(
                    index, modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onNav(Route.Topic(topic.topicId))
                        }, content = { TopicCard(topic, onClickImage = { onNav(Route.ImagePreview(it)) }) }
                )
            }
        }
    }
}

