package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.composable.TodoComp
import kot.gin.gf2exiliumbbs.viewModel.MessageViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageRoute(onNav: (Route) -> Unit) {
    val viewModel: MessageViewModel = viewModel()
    val unreadCount by viewModel.unreadCount.observeAsState()
    val loadingUnreadCount by viewModel.loadingUnreadCount.observeAsState(false)
    val commentUnreadNum = unreadCount?.commentUnreadNum ?: 0
    val followUnreadNum = unreadCount?.followUnreadNum ?: 0
    val likeUnreadNum = unreadCount?.likeUnreadNum ?: 0
    val noticeUnreadNum = unreadCount?.noticeUnreadNum ?: 0
    val scope = rememberCoroutineScope()

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        CenterAlignedTopAppBar(
            title = { Text(text = "提醒消息") },
            //  右侧菜单按钮
            actions = {
                IconButton(onClick = { toastDev("全部已读") }) {
                    Icon(imageVector = Icons.Filled.RemoveRedEye, contentDescription = "全部已读")
                }
                IconButton(onClick = {
                    scope.launch {
                        viewModel.findUnreadCount()
                        toast("刷新成功")
                    }
                }) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "刷新")
                }

            },
        )

    }) { innerPadding ->
        if (loadingUnreadCount) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                LoadingSop(120.dp)
            }
        } else {
            TabRowPager(
                Modifier.padding(innerPadding), listOf(
                    TabInfo(text = if (commentUnreadNum > 0) "回复($commentUnreadNum)" else "回复") {
                        TodoComp("回复提醒")
                    },
                    TabInfo(text = if (followUnreadNum > 0) "关注($followUnreadNum)" else "关注") {
                        TodoComp("关注提醒")
                    },
                    TabInfo(text = if (likeUnreadNum > 0) "点赞($likeUnreadNum)" else "点赞") {
                        TodoComp("点赞提醒")
                    },
                    TabInfo(text = if (noticeUnreadNum > 0) "通知($noticeUnreadNum)" else "通知") {
                        TodoComp("通知提醒")
                    }
                )
            )
        }
    }
}