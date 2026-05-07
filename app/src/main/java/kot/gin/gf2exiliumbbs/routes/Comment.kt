package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.RefreshActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.viewModel.CommentViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentRoute(route: Route.Comment, onNav: (Route) -> Unit) {
    val viewModel = viewModel { CommentViewModel(route.topicId, route.commentId) }
    val pagingItems = viewModel.commentFlow.collectAsLazyPagingItems()

    // 界面数据
    val state = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text("楼中楼") },
            //  右侧菜单按钮
            actions = {
                OpenLinkActionButton(onNav = onNav)
                SearchActionButton(onNav = onNav)
                MessageActionButton(onNav = onNav)
                RefreshActionButton {
                    coroutineScope.launch {
                        state.scrollToItem(0)
                    }
                    pagingItems.refresh()
                }
            })
    }) { innerPadding ->
        LoadingLazyColumn(
            modifier = Modifier.padding(innerPadding), lazyPagingItems = pagingItems, state = state
        ) { info, index ->
            CommentFrame(index, {
                CommentCard(
                    info = info,
                    topicId = route.topicId,
                    sub = true,
                    parentCommentId = route.commentId,
                    onNav = onNav
                )
            })
        }
    }
}