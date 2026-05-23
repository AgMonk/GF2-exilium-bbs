package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.TopicHistoryCard
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.viewModel.TopicHistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicHistoryRoute(route: Route.TopicHistory, onNav: (Route) -> Unit) {
    val viewModel: TopicHistoryViewModel = viewModel()
    val histories by viewModel.histories.observeAsState(emptyList())

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("浏览历史") },
                actions = {
                    IconButton(onClick = { viewModel.clearAllHistories() }) {
                        Icon(Icons.Filled.Delete, contentDescription = "清空历史")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (histories.isEmpty()) {
                // 加载中或空列表
                LoadingSop(64.dp)
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(histories) { index, history ->
                        ZebraBox(index) {
                            TopicHistoryCard(
                                history = history,
                                onClickImage = { onNav(Route.ImagePreview(it)) },
                                onClick = { onNav(Route.Topic(history.topicId)) }
                            )
                        }
                    }
                }
            }
        }
    }
}