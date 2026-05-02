package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.viewModel.MessageViewModel
import kot.gin.retrofit.enums.MessageType
import kot.gin.retrofit.response.message.MessageInfo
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
                Modifier.padding(innerPadding),
                listOf(TabInfo(text = if (commentUnreadNum > 0) "回复($commentUnreadNum)" else "回复") {
                    MessageTab(MessageType.COMMENT)
                }, TabInfo(text = if (followUnreadNum > 0) "关注($followUnreadNum)" else "关注") {
                    MessageTab(MessageType.FOLLOW)
                }, TabInfo(text = if (likeUnreadNum > 0) "点赞($likeUnreadNum)" else "点赞") {
                    MessageTab(MessageType.LIKE)
                }, TabInfo(text = if (noticeUnreadNum > 0) "通知($noticeUnreadNum)" else "通知") {
                    MessageTab(MessageType.NOTICE)
                })
            )
        }
    }
}

@Composable
private fun MessageTab(type: MessageType) {
    val viewModel: MessageViewModel = viewModel()

    val msgItems = viewModel.getPagingFlow(type).collectAsLazyPagingItems()

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(1.dp),
        contentPadding = PaddingValues(1.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        items(msgItems.itemCount, key = { it }) {
            msgItems[it]?.let { msg -> MessageCard(msg) }
        }

        when (msgItems.loadState.append) {
            is LoadState.Loading -> {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        LoadingSop(64.dp)
                    }
                }
            }

            is LoadState.Error -> {
                item {
                    Text(text = "加载失败")
                }
            }

            else -> {
                if (msgItems.itemCount == 0) {
                    item {
                        Text(text = "没有更多了")
                    }
                }
            }
        }

    }
}

@Composable
fun MessageCard(item: MessageInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.padding(2.dp)) {
            if (!item.read) Badge(
                modifier = Modifier
                    .size(12.dp)
                    .offset((-4).dp, (4).dp)
            )
            Row {
                AsyncImage(
                    model = item.avatarUrl, contentDescription = "头像", modifier = Modifier
                        .clip(CircleShape)
                        .size(80.dp)
                )
                Column {
                    Text(text = item.title)
                    item.content?.let { Text(text = it, modifier = Modifier.graphicsLayer { alpha = 0.7f }) }
                    Text(
                        item.logTime, textAlign = TextAlign.End, modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = 0.7f })
                }
            }
        }
    }
}