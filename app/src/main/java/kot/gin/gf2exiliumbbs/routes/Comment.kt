package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.composable.CommentCard
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.RefreshActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.viewModel.CommentViewModel
import kot.gin.gf2exiliumbbs.viewModel.RefreshViewModel
import kot.gin.retrofit.response.comment.CommentInfo
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentRoute(route: Route.Comment, onNav: (Route) -> Unit) {
    val viewModel = viewModel { CommentViewModel(route.topicId, route.commentId) }
    val pagingItems = viewModel.commentFlow.collectAsLazyPagingItems()
    val canDelete by viewModel.canDelete.observeAsState(false)

    // 界面数据
    val state = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val coroutineScope = rememberCoroutineScope()
    var deletedComments by remember { mutableStateOf(listOf<CommentInfo>()) }

    val refreshViewModel: RefreshViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    // 监听刷新事件
    val publishType by refreshViewModel.refreshTrigger.collectAsState()
    LaunchedEffect(publishType) {
        if (publishType == PublishType.COMMENT_SUB) {
            dLog("收到刷新事件，类型: $publishType", "TopicRoute")
            coroutineScope.launch { state.scrollToItem(0) }
            pagingItems.refresh()
            dLog("刷新操作已执行", "TopicRoute")
            // 清空刷新触发器，防止从其他页面返回时再次刷新
            refreshViewModel.clearRefreshTrigger()
        }
    }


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
            if (!deletedComments.contains(info)) {
                ZebraBox(
                    index, modifier = Modifier
                        .fillMaxWidth(), content = {
                        CommentCard(
                            info = info,
                            topicId = route.topicId,
                            parentCommentId = pagingItems[0]?.commentId ?: 0,
                            sub = true,
                            canDelete = canDelete,
                            onDeleted = {
                                deletedComments += info
                            },
                            onNav = onNav
                        )
                    }
                )
            }
        }
    }
}