package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.DropdownMenuButton
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.ui.theme.blue
import kot.gin.gf2exiliumbbs.ui.theme.red
import kot.gin.gf2exiliumbbs.utils.HtmlText
import kot.gin.gf2exiliumbbs.viewModel.RefreshViewModel
import kot.gin.gf2exiliumbbs.viewModel.TopicViewModel
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.response.comment.CommentInfo
import kot.gin.retrofit.response.topic.TopicDetail
import kot.gin.retrofit.utils.DateTimeUtils.Companion.DEFAULT_DATE_TIME_FORMATTER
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
    val refreshViewModel: RefreshViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    // 监听刷新事件
    val publishType by refreshViewModel.refreshTrigger.collectAsState()
    LaunchedEffect(publishType) {
        if (publishType == PublishType.COMMENT_NEW || publishType == PublishType.COMMENT_SUB) {
            dLog("收到刷新事件，类型: $publishType", "TopicRoute")
            coroutineScope.launch { state.scrollToItem(0) }
            pagingItems?.refresh()
            dLog("刷新操作已执行", "TopicRoute")
        }
    }

    // 主楼信息
    val detail = if (pagingItems != null && pagingItems.itemCount > 0) pagingItems[0]?.detail else null

    // 操作菜单
    val actionMenus = listOfNotNull(
        MenuItem("打开链接", leadingIcon = { Icon(imageVector = Icons.Filled.Link, contentDescription = "打开链接") }) {
            App.openInnerUrl { onNav(it) }
        },
        MenuItem("搜索", leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "搜索") }) {
            onNav(Route.Search)
        },
        MenuItem("刷新", leadingIcon = { Icon(imageVector = Icons.Filled.Refresh, contentDescription = "刷新") }) {
            coroutineScope.launch { state.scrollToItem(0) }
            pagingItems?.refresh()
        },
        if (!route.onlyAuthor) MenuItem(
            "只看楼主", leadingIcon = { Icon(imageVector = Icons.Filled.Person, contentDescription = "只看楼主") }) {
            onNav(Route.Topic(route.topicId, true))
        } else null,
        MenuItem("分享", leadingIcon = { Icon(imageVector = Icons.Filled.Share, contentDescription = "分享") }) {
            detail?.let { viewModel.share(detail.topicId) }
        },
        MenuItem("收藏", leadingIcon = { Icon(imageVector = Icons.Filled.StarBorder, contentDescription = "收藏") }) {
            App.toastDev("收藏")
        },
        MenuItem("发布回复", leadingIcon = { Icon(imageVector = Icons.Filled.Add, contentDescription = "发布回复") }) {
            onNav(Route.Publish(PublishType.COMMENT_NEW, topicId = route.topicId))
        },
    )


    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text(detail?.title ?: "主题名称") },
            //  右侧菜单按钮
            actions = {
                MessageActionButton(onNav = onNav)
                // 排序选择按钮
                DropdownMenuButton(
                    list = sortMenu, icon = { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "排序按钮") })
                DropdownMenuButton(actionMenus) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "操作菜单")
                }
            })
    }) { innerPadding ->
        LoadingLazyColumn(
            modifier = Modifier.padding(innerPadding), lazyPagingItems = pagingItems, state = state
        ) { info, index ->
            val (comment, detail) = info
            if (detail != null) CommentFrame(index, {
                DetailCard(detail, onNav = onNav)
            })
            if (comment != null) CommentFrame(index, {
                CommentCard(comment, route.topicId, parentCommentId = comment.commentId, onNav = onNav)
            })
        }
    }
}

/**
 * 回复卡片
 * @param info 回复信息
 * @param topicId 主题ID
 * @param sub 是否为子回复
 */
@Composable
fun CommentCard(
    info: CommentInfo,
    topicId: Int,
    sub: Boolean = false,
    parentCommentId: Int? = null,
    onNav: (Route) -> Unit
) {
    Column {
        Row {
            // 头像，IP，等级
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                onNav(Route.UserCenter(info.userId))
            }) {
                Avatar(size = 64.dp, avatar = info.userAvatar, frame = info.avatarFrame)
                Text(info.ipLocation)
                Text("Lv.${info.userLevel}", Modifier.padding(2.dp))
                if (info.isAuthor) Text("[楼主]", color = red)
            }
            Column(modifier = Modifier.padding(4.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    // 昵称
                    Text(info.userNickName, fontSize = 22.sp, modifier = Modifier.clickable {
                        onNav(Route.UserCenter(info.userId))
                    })

                    // 回复目标
                    if (info.replyToUid != null) {
                        Text("To: ${info.replyTo}", modifier = Modifier.clickable {
                            onNav(Route.UserCenter(info.replyToUid!!))
                        })
                    }
                }
                // 创建时间
                Text(DEFAULT_DATE_TIME_FORMATTER.format(info.createDateTime))
//                Text(info.content)
                HtmlText(info.content)


                // 楼中楼
                if (info.replyNum > 0) Column(
                    Modifier
                        .padding(8.dp)
                        .border(
                            width = 2.dp, color = MaterialTheme.colorScheme.onError, shape = RoundedCornerShape(4.dp)
                        )
                        .clickable { onNav(Route.Comment(topicId, info.commentId)) }) {
                    info.commentReply.subList(0, 2.coerceAtMost(info.commentReply.size)).forEachIndexed { index, it ->
                        Row(
                            modifier = Modifier
                                .padding(3.dp)
                                .background(
                                    color = if (index % 2 == 0) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.tertiaryContainer
                                )

                        ) {
                            Avatar(size = 16.dp, avatar = it.userAvatar, frame = it.avatarFrame)
                            Text(": ")
//                            Text(it.content)
                            HtmlText(it.content)
                        }
                    }
                    if (info.replyNum > 2) Text("点击查看全部 ${info.replyNum} 个回复", modifier = Modifier.padding(3.dp))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            // 楼层号
            if (!sub) Text(
                "${info.floorNum}楼", modifier = Modifier.clickable { onNav(Route.Comment(topicId, info.commentId)) })
            else Box {}
            // 统计信息
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // 回复楼中楼
                Row(Modifier.clickable {
                    onNav(
                        Route.Publish(
                            PublishType.COMMENT_SUB,
                            topicId = topicId,
                            commentId = parentCommentId,
                            commentSubId = info.commentId
                        )
                    )
                }) {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "回复数")
                    if (info.replyNum > 0) {
                        Spacer(Modifier.width(2.dp))
                        Text(info.replyNum.toString())
                    }
                }
                Row(Modifier.clickable {
                    toastDev("点赞")
                }) {
                    if (info.isLike) {
                        Icon(painterResource(R.drawable.ic_thumb_up_24), contentDescription = "已赞")
                    } else {
                        Icon(painterResource(R.drawable.ic_thumb_up_off_alt_24), contentDescription = "未赞")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(info.likeNum.toString())
                }
                Row(Modifier.clickable {
                    toastDev("点踩")
                }) {
                    if (info.isDislike) {
                        Icon(painterResource(R.drawable.ic_thumb_down_24), contentDescription = "已踩")
                    } else {
                        Icon(painterResource(R.drawable.ic_thumb_down_off_alt_24), contentDescription = "未踩")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(info.dislikeNum.toString())
                }
            }
        }
    }
}

@Composable
private fun DetailCard(info: TopicDetail, onNav: (Route) -> Unit) {
    Column {
        Row {
            // 头像，IP，等级
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                onNav(Route.UserCenter(info.userId))
            }) {
                Avatar(size = 64.dp, avatar = info.userAvatar, frame = info.avatarFrame)
                Text(info.ipLocation)
                Text("Lv.${info.userLevel}", Modifier.padding(2.dp))
            }
            Column(modifier = Modifier.padding(4.dp)) {
                // 昵称
                Text(info.userNickName, fontSize = 22.sp, modifier = Modifier.clickable {
                    onNav(Route.UserCenter(info.userId))
                })
                // 创建时间
                Text(info.createDate.toString())
                // 修改时间
                if (info.updateDate != null) {
                    Text("修改: ${info.updateDate.toString()}")
                }
//                Text(info.content)
                HtmlText(info.content)
            }
        }
        // 参与的话题
        if (info.themeInfo.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                info.themeInfo.forEach {
                    Text("#${it.name}", color = blue, modifier = Modifier.clickable { onNav(Route.Theme(it.id)) })
                }
            }
        }
        // 创作声明
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Text(info.declare.description)
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            // 所属版面
            Text(info.categoryName, modifier = Modifier.clickable { onNav(Route.Category(info.categoryId)) })

            // 统计信息
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Row {
                    Icon(Icons.Filled.RemoveRedEye, contentDescription = "浏览量")
                    Spacer(Modifier.width(2.dp))
                    Text(info.viewNum)
                }
                Row {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "回复数")
                    Spacer(Modifier.width(2.dp))
                    Text(info.commentNum.toString())
                }
                Row(Modifier.clickable {
                    toastDev("收藏主题")
                }) {
                    if (info.isFavor) {
                        Icon(Icons.Filled.Star, contentDescription = "已收藏")
                    } else {
                        Icon(Icons.Filled.StarBorder, contentDescription = "未收藏")
//                        Icon(imageVector = Icons.AutoMirrored.Filled.StarHalf, contentDescription = "正在收藏")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(info.commentNum.toString())
                }
                Row(Modifier.clickable {
                    toastDev("点赞")
                }) {
                    if (info.isLike) {
                        Icon(painterResource(R.drawable.ic_thumb_up_24), contentDescription = "已赞")
                    } else {
                        Icon(painterResource(R.drawable.ic_thumb_up_off_alt_24), contentDescription = "未赞")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(info.likeNum.toString())
                }
                Row(Modifier.clickable {
                    toastDev("点踩")
                }) {
                    if (info.isBad) {
                        Icon(painterResource(R.drawable.ic_thumb_down_24), contentDescription = "已踩")
                    } else {
                        Icon(painterResource(R.drawable.ic_thumb_down_off_alt_24), contentDescription = "未踩")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(info.badNum.toString())
                }
            }
        }
    }
}


@Composable
fun CommentFrame(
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