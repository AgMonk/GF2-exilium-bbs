package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.composable.DropdownMenuButton
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.RefreshActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.composable.TodoComp
import kot.gin.gf2exiliumbbs.viewModel.TopicViewModel
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.response.comment.CommentInfo
import kot.gin.retrofit.response.topic.TopicDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicRoute(route: Route.Topic, onNav: (Route) -> Unit) {
    val viewModel = viewModel { TopicViewModel(route.topicId, route.onlyAuthor) }
    val flow by viewModel.topicFlow.observeAsState()
    val pagingItems = flow?.collectAsLazyPagingItems()

    // 界面数据
    val state = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 当前排序方式、排序菜单
    val sortType by viewModel.sortType.observeAsState()
    val sortMenu = CommentSortType.entries.map {
        MenuItem(it.description, trailingIcon = {
            if (sortType == it) Icon(Icons.Filled.Check, contentDescription = "当前选中的排序方式")
        }) { viewModel.sortType.postValue(it) }
    }

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text("主题名称") },
            //  右侧菜单按钮
            actions = {
                // 排序选择按钮
                DropdownMenuButton(
                    icon = { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "排序按钮") }, list = sortMenu
                )
                OpenLinkActionButton(onNav = onNav)
                MessageActionButton(onNav = onNav)
                SearchActionButton(onNav = onNav)
                RefreshActionButton {
                    coroutineScope.launch {
                        state.scrollToItem(0)
                    }
                    pagingItems?.refresh()
                }
            })
    }) { innerPadding ->
        LoadingLazyColumn(
            modifier = Modifier.padding(innerPadding),
            lazyPagingItems = pagingItems,
            state = state
        ) { info, index ->
            val (comment, detail) = info
            if (detail != null) CommentFrame(index, {
                DetailCard(detail)
            })
            if (comment != null) CommentFrame(index, {
                CommentCard(comment)
            })
        }
    }
}

@Composable
private fun CommentCard(info: CommentInfo) {
    TodoComp("回复楼层")
}

@Composable
private fun DetailCard(info: TopicDetail) {
    TodoComp("主楼")
}


@Composable
private fun CommentFrame(
    index: Int, content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (index % 2 == 0) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer
            )
            .fillMaxWidth()
            .padding(4.dp),
        content = content,
    )
}