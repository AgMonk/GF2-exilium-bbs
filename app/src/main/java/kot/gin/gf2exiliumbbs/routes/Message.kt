package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
                    MessageTab(MessageType.COMMENT, onNav = onNav)
                }, TabInfo(text = if (likeUnreadNum > 0) "点赞($likeUnreadNum)" else "点赞") {
                    MessageTab(MessageType.LIKE, onNav = onNav)
                }, TabInfo(text = if (followUnreadNum > 0) "关注($followUnreadNum)" else "关注") {
                    MessageTab(MessageType.FOLLOW, onNav = onNav)
                }, TabInfo(text = if (noticeUnreadNum > 0) "通知($noticeUnreadNum)" else "通知") {
                    MessageTab(MessageType.NOTICE, onNav = onNav)
                })
            )
        }
    }
}

@Composable
private fun MessageTab(type: MessageType, onNav: (Route) -> Unit) {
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
            msgItems[it]?.let { msg ->
                MessageCard(msg, onNav = onNav, onRead = { id ->
                    viewModel.read(type, id)
                    msg.read = true
                })
            }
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(text = "加载失败")
                    }
                }
            }

            else -> {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(text = "没有更多了")
                    }
                }
            }
        }

    }
}

@Composable
fun MessageCard(item: MessageInfo, onNav: (Route) -> Unit, onRead: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(2.dp)
            .clickable {
                onRead(item.id)
                // 按照优先级选择跳转目标
                val tid = item.topicId
                val pid = item.commentId
                val uid = item.userId
                when {
                    tid != null && pid != null -> onNav(Route.Comment(tid, pid))
                    tid != null -> onNav(Route.Topic(tid))
                    uid != null -> onNav(Route.UserCenter(uid))
                }
            }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.padding(2.dp)) {
            if (!item.read) Badge(
                modifier = Modifier
                    .size(12.dp)
                    .offset((-4).dp, (4).dp)
            )
            Column {
                Row {
                    AsyncImage(
                        model = item.avatarUrl,
                        contentDescription = "头像",
                        modifier = Modifier
                            .clip(CircleShape)
                            .size(80.dp)
                            .clickable {
                                if (item.userId != null) {
                                    onNav(Route.UserCenter(item.userId!!))
                                    onRead(item.id)
                                } else {
                                    toast("该类型消息不支持跳转用户中心")
                                }
                            })
                    Column {
                        Text(text = item.title)
                        item.content?.let { Text(text = it, modifier = Modifier.graphicsLayer { alpha = 0.7f }) }
                    }

                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row {
                        val tid = item.topicId
                        val pid = item.commentId
                        if (tid != null && pid != null) {
                            Text("[打开主题]", modifier = Modifier.clickable {
                                onNav(Route.Topic(tid))
                                onRead(item.id)
                            })
                            Spacer(Modifier.width(5.dp))
                        }
                    }
                    Text(
                        item.logTime,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = 0.7f })
                }
            }
        }
    }
}