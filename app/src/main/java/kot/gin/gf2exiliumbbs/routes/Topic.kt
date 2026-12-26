package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.onClickLink
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.CommentCard
import kot.gin.gf2exiliumbbs.composable.DropdownMenuButton
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.MenuItem
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.ThemeRow
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.utils.HtmlText
import kot.gin.gf2exiliumbbs.utils.TopicOps
import kot.gin.gf2exiliumbbs.utils.adjustCountText
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kot.gin.gf2exiliumbbs.viewModel.RefreshViewModel
import kot.gin.gf2exiliumbbs.viewModel.TopicViewModel
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.ComplaintReason
import kot.gin.retrofit.enums.ShowType
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.topic.TopicLikesForm
import kot.gin.retrofit.response.comment.CommentInfo
import kot.gin.retrofit.response.topic.TopicDetail
import kot.gin.retrofit.response.topic.TopicLikeUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicRoute(route: Route.Topic, onNav: (Route) -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val viewModel = viewModel { TopicViewModel(route.topicId, route.onlyAuthor) }
    val account by viewModel.account.observeAsState()
    // 当前排序方式、排序菜单
    val sortType by viewModel.sortType.observeAsState()
    // 数据源
    val flow by viewModel.topicFlow.observeAsState()
    val pagingItems = flow?.collectAsLazyPagingItems()

    // 界面数据
    val state = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    var deletedComments by remember { mutableStateOf(listOf<CommentInfo>()) }

    val sortMenu = CommentSortType.entries.map {
        MenuItem(it.description, trailingIcon = {
            if (sortType == it) Icon(Icons.Filled.Check, contentDescription = "当前选中的排序方式")
        }) { viewModel.sortType.postValue(it) }
    }
    // 监听刷新事件
    val refreshViewModel: RefreshViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    val publishType by refreshViewModel.refreshTrigger.collectAsState()
    LaunchedEffect(publishType) {
        if (publishType == PublishType.COMMENT_NEW || publishType == PublishType.COMMENT_SUB) {
            dLog("收到刷新事件，类型: $publishType", "TopicRoute")
            coroutineScope.launch { state.scrollToItem(0) }
            pagingItems?.refresh()
            dLog("刷新操作已执行", "TopicRoute") // 清空刷新触发器，防止从其他页面返回时再次刷新
            refreshViewModel.clearRefreshTrigger()
        }
    }

    // 记录上一次的滚动位置
    var previousOffset by remember { mutableIntStateOf(0) }
    var floatActionButtonVisible by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemScrollOffset }.collect { currentOffset ->
            val range = 30
            if (currentOffset > previousOffset + range) { // 上划（向下滚动）
                floatActionButtonVisible = false
            } else if (currentOffset < previousOffset - range) { // 下滑（向上滚动）
                floatActionButtonVisible = true
            }
            previousOffset = currentOffset
        }
    }

    // 主楼信息
    val topicDetail = if (pagingItems != null && pagingItems.itemCount > 0) pagingItems[0]?.detail else null
    val selfAuthor = account?.uid == topicDetail?.userId
    // 是否已收藏
    var isFavor by remember(topicDetail) { mutableStateOf(topicDetail?.isFavor ?: false) }
    var favorNum by remember(topicDetail) { mutableStateOf(topicDetail?.favorNum ?: "") }

    // 当主楼信息加载成功后，记录浏览历史
    LaunchedEffect(topicDetail) {
        if (topicDetail != null) {
            viewModel.recordTopicViewHistory(topicDetail)
        }
    }

    val toggleFavor = {
        coroutineScope.launch {
            try {
                TopicOps.favor(route.topicId)
                favorNum = adjustCountText(favorNum, if (isFavor) -1 else 1)
                isFavor = !isFavor
                toast(if (isFavor) "已收藏" else "已取消收藏")
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("操作失败: ${e.code} , ${e.message}")
                } else {
                    dLog("操作失败: ${e.message}")
                    e.printStackTrace()
                }
            }
        }
    }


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
            topicDetail?.let { viewModel.share(topicDetail.topicId) }
        },
        if (isFavor)
            MenuItem("已收藏", leadingIcon = { Icon(imageVector = Icons.Filled.Star, contentDescription = "已收藏") }) {
                toggleFavor()
            } else MenuItem(
            "未收藏",
            leadingIcon = { Icon(imageVector = Icons.Filled.StarBorder, contentDescription = "未收藏") }) {
            toggleFavor()
        },
        MenuItem(
            "主题历史", leadingIcon = { Icon(imageVector = Icons.Filled.AccessTimeFilled, contentDescription = "主题历史") }) {
            onNav(Route.TopicHistory)
        },
        MenuItem("发布回复", leadingIcon = { Icon(imageVector = Icons.Filled.Add, contentDescription = "发布回复") }) {
            onNav(Route.Publish(PublishType.COMMENT_NEW, topicId = route.topicId))
        },
    )


    Scaffold(modifier = Modifier.fillMaxSize(), floatingActionButton = {
        if (floatActionButtonVisible) IconButton(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            onClick = {
                onNav(Route.Publish(PublishType.COMMENT_NEW, topicId = route.topicId))
            }) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = "发布新帖")
        }
    }, topBar = {
        TopAppBar(
            title = { Text(topicDetail?.title ?: "主题名称") }, //  右侧菜单按钮
            actions = {
                MessageActionButton(onNav = onNav) // 排序选择按钮
                DropdownMenuButton(
                    list = sortMenu, icon = { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "排序按钮") })
                DropdownMenuButton(actionMenus) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "操作菜单")
                }
            },
        )
    }) { innerPadding ->
        LoadingLazyColumn(
            modifier = Modifier.padding(innerPadding), lazyPagingItems = pagingItems, state = state
        ) { info, index ->
            val (comment, detail) = info
            if (detail != null) {
                ZebraBox(
                    index,
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        DetailCard(
                            info = detail,
                            isFavor = isFavor,
                            favorNum = favorNum,
                            onNav = onNav,
                            toggleFavor = toggleFavor,
                            onRefresh = { pagingItems?.refresh() }
                        )
                    })
            }

            if (comment != null && !deletedComments.contains(comment)) {
                ZebraBox(
                    index, modifier = Modifier.fillMaxWidth(), content = {
                        CommentCard(
                            comment,
                            route.topicId,
                            parentCommentId = comment.commentId,
                            canDelete = selfAuthor || (comment.userId == account?.uid),
                            onDeleted = {
                                deletedComments += comment
                            },
                            onNav = onNav
                        )
                    })
            }
        }
    }
}

/**
 * AI生成内容标签文案 (has_ai: 0=无,1=声明,2=疑似,3=判定)
 */
@Composable
private fun AiTagText(text: String) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text,
            color = MaterialTheme.colorScheme.tertiary,
            fontSize = 12.sp,
            modifier = Modifier.graphicsLayer { alpha = 0.7f }
        )
    }
}

@Composable
private fun DetailCard(
    info: TopicDetail,
    onNav: (Route) -> Unit,
    isFavor: Boolean,
    toggleFavor: () -> Job,
    favorNum: String,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLike by remember { mutableStateOf(info.isLike) }
    var likeNum by remember { mutableStateOf(info.likeNum) }
    var isDislike by remember { mutableStateOf(info.isBad) }
    var dislikeNum by remember { mutableStateOf(info.badNum) }
    val accountViewModel: AccountViewModel = viewModel()
    val account by accountViewModel.account.observeAsState()
    var dialogDeleteVisible by remember { mutableStateOf(false) }
    var dialogComplaintVisible by remember { mutableStateOf(false) }
    var showVoteDialog by remember { mutableStateOf(false) }
    var selectedVoteId by remember { mutableStateOf<Int?>(null) }
    var selectedVoteOptions by remember { mutableStateOf<Map<Int, List<Int>>>(emptyMap()) }
    var voteSortOrder by remember { mutableStateOf(VoteSortOrder.ORIGINAL) }

    // 最近赞过的用户列表
    var likeUsers by remember { mutableStateOf<List<TopicLikeUser>>(emptyList()) }
    // 点赞数可能是“x.x万”文本，仅当可解析为纯数字时才本地增减，否则保持服务端文本
    fun adjustLikeNum(delta: Int) {
        likeNum = adjustCountText(likeNum, delta)
    }
    LaunchedEffect(info.topicId) {
        if (info.likeNum.isNotBlank() && info.likeNum != "0") {
            try {
                likeUsers = Repo.get().topicApi.likes(
                    TopicLikesForm(topicId = info.topicId, pageNum = 1, pageSize = 15)
                ).awaitSuspend()?.list ?: emptyList()
            } catch (e: Exception) {
                dLog("查询点赞用户列表失败: ${e.message}")
            }
        }
    }

    Column {
        Row { // 头像，IP，等级
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                onNav(Route.UserCenter(info.userId))
            }) {
                Avatar(size = 64.dp, avatar = info.userAvatar, frame = info.avatarFrame)
                Text(info.ipLocation)
                Text("Lv.${info.userLevel}", Modifier.padding(2.dp))
            }
            Column(modifier = Modifier.padding(4.dp)) { // 昵称
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(info.userNickName, fontSize = 22.sp, modifier = Modifier.clickable {
                        onNav(Route.UserCenter(info.userId))
                    })
                    if (info.userTitle.isNotEmpty()) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "[${info.userTitle}]",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )
                    }
                    // 迭代回廊勋章
                    if (info.endlessFloor > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "🏛️${info.endlessFloor}",
                            fontSize = 12.sp
                        )
                    }

                    if (info.showType != ShowType.NORMAL) {
                        Text("[${info.showType.description}]", color = MaterialTheme.colorScheme.error)
                    }
                }
                // 创建时间
                Text(info.createDate.toString()) // 修改时间
                if (info.updateDate != null) {
                    Text("修改: ${info.updateDate.toString()}")
                }
                //                Text(info.content)
                HtmlText(info.content, onClickImage = { onNav(Route.ImagePreview(it)) }, onClickLink = { url ->
                    context.onClickLink(url, onNav)
                })
            }
        } // 参与的话题
        ThemeRow(info.themeInfo, onNav)

        // 创作声明
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Text(info.declare.description, modifier = Modifier.graphicsLayer { alpha = 0.4f })
        }
        // AI生成内容标签 (0=无,1=声明,2=疑似,3=判定)
        when (info.hasAi) {
            1 -> AiTagText("🤖 包含AI生成内容")
            2 -> AiTagText("🤖 疑似包含AI生成内容")
            3 -> AiTagText("🤖 判定为AI生成内容")
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) { // 所属版面
            Text(info.categoryName, modifier = Modifier.clickable { onNav(Route.Category(info.categoryId)) })

            // 统计信息
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { // 删除按钮（仅自己发布的主题显示）
                if (account?.uid == info.userId) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除", modifier = Modifier.clickable {
                        dialogDeleteVisible = true
                    })
                    // 编辑按钮（仅自己发布的主题显示）
                    Icon(Icons.Filled.Edit, contentDescription = "编辑", modifier = Modifier.clickable {
                        onNav(Route.Publish(PublishType.TOPIC_UPDATE, categoryId = info.categoryId, topicId = info.topicId))
                    })
                } // 举报按钮
                Icon(Icons.Filled.Warning, contentDescription = "举报", modifier = Modifier.clickable {
                    dialogComplaintVisible = true
                })
                Row {
                    Icon(Icons.Filled.RemoveRedEye, contentDescription = "浏览量")
                    Spacer(Modifier.width(2.dp))
                    Text(info.viewNum)
                }
                Row {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "回复数")
                    Spacer(Modifier.width(2.dp))
                    Text(info.commentNum)
                } // 收藏按钮
                Row(Modifier.clickable { toggleFavor() }) {
                    if (isFavor) {
                        Icon(Icons.Filled.Star, contentDescription = "已收藏")
                    } else {
                        Icon(Icons.Filled.StarBorder, contentDescription = "未收藏")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(favorNum)
                } // 点赞按钮
                Row(Modifier.clickable {
                    scope.launch {
                        try {
                            TopicOps.like(info.topicId)
                            if (isLike) {
                                adjustLikeNum(-1)
                                toast("取消成功")
                            } else {
                                adjustLikeNum(1)
                                toast("点赞成功")
                            }
                            isLike = !isLike // 赞踩联动
                            if (isLike && isDislike) {
                                isDislike = false
                                dislikeNum = adjustCountText(dislikeNum, -1)
                            }
                        } catch (e: Exception) {
                            if (e is GF2Exception) {
                                toast("操作失败: ${e.code} , ${e.message}")
                            } else {
                                dLog("操作失败: ${e.message}")
                                e.printStackTrace()
                            }
                        }
                    }
                }) {
                    if (isLike) {
                        Icon(painterResource(R.drawable.ic_thumb_up_24), contentDescription = "已赞")
                    } else {
                        Icon(painterResource(R.drawable.ic_thumb_up_off_alt_24), contentDescription = "未赞")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(likeNum)
                } // 点踩按钮
                Row(Modifier.clickable {
                    scope.launch {
                        try {
                            TopicOps.dislike(info.topicId)
                            if (isDislike) {
                                dislikeNum = adjustCountText(dislikeNum, -1)
                                toast("取消成功")
                            } else {
                                dislikeNum = adjustCountText(dislikeNum, 1)
                                toast("点踩成功")
                            }
                            isDislike = !isDislike // 赞踩联动
                            if (isLike && isDislike) {
                                isLike = false
                                adjustLikeNum(-1)
                            }
                        } catch (e: Exception) {
                            if (e is GF2Exception) {
                                toast("操作失败: ${e.code} , ${e.message}")
                            } else {
                                dLog("操作失败: ${e.message}")
                                e.printStackTrace()
                            }
                        }
                    }
                }) {
                    if (isDislike) {
                        Icon(painterResource(R.drawable.ic_thumb_down_24), contentDescription = "已踩")
                    } else {
                        Icon(painterResource(R.drawable.ic_thumb_down_off_alt_24), contentDescription = "未踩")
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(dislikeNum)
                }

            }
        }

        // 最近赞过的人
        if (likeUsers.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    "最近赞过的人",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .horizontalScroll(rememberScrollState())
                ) {
                    likeUsers.forEach { user ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(48.dp)
                                .clickable { onNav(Route.UserCenter(user.id)) }
                        ) {
                            Avatar(size = 36.dp, avatar = user.avatar)
                            Text(
                                user.nickName,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // 投票信息
        if (info.voteInfo.isNotEmpty()) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text("投票", fontSize = 18.sp)
                info.voteInfo.forEach { vote ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clickable {
                                selectedVoteId = vote.voteId
                                showVoteDialog = true
                            }) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(vote.title, fontSize = 16.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    "截止: ${vote.expireAt}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "总票: ${vote.totalVotes}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 投票弹窗
    if (showVoteDialog && selectedVoteId != null) {
        val vote = info.voteInfo.find { it.voteId == selectedVoteId }
        if (vote != null) {
            Dialog(onDismissRequest = { showVoteDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(vote.title, fontSize = 18.sp)
                        Text(
                            "最多可选 ${vote.maxSelect} 项",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // 投票结果排序
                        if (vote.hasVoted) {
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("排序: ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(4.dp))
                                val sortEntries = listOf(
                                    "原排序" to VoteSortOrder.ORIGINAL,
                                    "升序" to VoteSortOrder.ASC,
                                    "降序" to VoteSortOrder.DESC,
                                )
                                sortEntries.forEach { (label, order) ->
                                    Text(
                                        text = if (voteSortOrder == order) "● $label" else "○ $label",
                                        fontSize = 12.sp,
                                        color = if (voteSortOrder == order) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .clickable { voteSortOrder = order }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        val sortedOptions = when (voteSortOrder) {
                            VoteSortOrder.ASC -> vote.options.sortedBy { it.count }
                            VoteSortOrder.DESC -> vote.options.sortedByDescending { it.count }
                            VoteSortOrder.ORIGINAL -> vote.options
                        }
                        sortedOptions.forEach { option ->
                            val isSelected = selectedVoteOptions[vote.voteId]?.contains(option.id) ?: false
                            fun onSelect() {
                                if (vote.hasVoted) return
                                if (vote.maxSelect == 1) {
                                    selectedVoteOptions = selectedVoteOptions.toMutableMap().apply {
                                        put(vote.voteId, listOf(option.id))
                                    }
                                } else {
                                    val currentSelected =
                                        selectedVoteOptions[vote.voteId].orEmpty().toMutableList()
                                    if (!isSelected) {
                                        if (currentSelected.size < vote.maxSelect) {
                                            currentSelected.add(option.id)
                                        }
                                    } else {
                                        currentSelected.remove(option.id)
                                    }
                                    selectedVoteOptions = selectedVoteOptions.toMutableMap().apply {
                                        put(vote.voteId, currentSelected)
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                    .fillMaxWidth()
                                    .background(
                                        if (option.isChecked) MaterialTheme.colorScheme.inversePrimary
                                        else MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                            ) {
                                Row(modifier = Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (!vote.hasVoted) {
                                        if (vote.maxSelect == 1) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { onSelect() },
                                                enabled = vote.maxSelect > 0
                                            )
                                        } else {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { onSelect() },
                                                enabled = vote.maxSelect > 0
                                            )
                                        }
                                    }
                                    Text(
                                        option.name,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = !vote.hasVoted, onClick = { onSelect() })
                                    )
                                    if (vote.hasVoted) {
                                        Text("${option.count}票 (${option.percent}%)", fontSize = 14.sp)
                                    }
                                }
                            }
                        }

                        if (!vote.hasVoted) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        try {
                                            val selected = selectedVoteOptions[vote.voteId].orEmpty()
                                            if (selected.isEmpty()) {
                                                toast("请选择至少一个选项")
                                                return@launch
                                            }
                                            TopicOps.voteSubmit(info.topicId, vote.voteId, selected)
                                            toast("投票成功")
                                            showVoteDialog = false
                                            onRefresh()
                                        } catch (e: Exception) {
                                            if (e is GF2Exception) {
                                                toast("投票失败: ${e.code}, ${e.message}")
                                            } else {
                                                App.dLog("投票失败: ${e.message}")
                                                e.printStackTrace()
                                                toast("投票失败")
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                enabled = selectedVoteOptions[vote.voteId].orEmpty().isNotEmpty()
                            ) {
                                Text("确认投票")
                            }
                        }
                    }
                }
            }
        }
    }

    // 删除确认对话框
    when {
        dialogDeleteVisible -> {
            Dialog(onDismissRequest = { dialogDeleteVisible = false }) {
                Card {
                    Column(Modifier.padding(8.dp)) {
                        Text("确认删除主题？", fontSize = 18.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { dialogDeleteVisible = false }) { Text("取消") }
                            Button(onClick = {
                                scope.launch {
                                    try {
                                        TopicOps.delete(info.topicId)
                                        toast("删除成功")
                                        dialogDeleteVisible = false
                                        onNav(Route.Category(info.categoryId))
                                    } catch (e: Exception) {
                                        if (e is GF2Exception) {
                                            toast("操作失败: ${e.code} , ${e.message}")
                                        } else {
                                            dLog("操作失败: ${e.message}")
                                            e.printStackTrace()
                                        }
                                    }
                                }
                            }) { Text("确认") }
                        }
                    }
                }
            }
        }

        dialogComplaintVisible -> {
            Dialog(onDismissRequest = { dialogComplaintVisible = false }) {
                Card {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("请选择举报理由", fontSize = 20.sp)
                        ComplaintReason.entries.forEach { r ->
                            Box(
                                Modifier
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.error,
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        scope.launch {
                                            try {
                                                TopicOps.complaint(info.topicId, r)
                                                toast("举报已提交")
                                                dialogComplaintVisible = false
                                            } catch (e: Exception) {
                                                if (e is GF2Exception) {
                                                    toast("操作失败: ${e.code} , ${e.message}")
                                                } else {
                                                    dLog("操作失败: ${e.message}")
                                                    e.printStackTrace()
                                                }
                                            }
                                        }
                                    }) {
                                Text(r.description, fontSize = 18.sp, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 投票结果排序方式
 */
enum class VoteSortOrder {
    ORIGINAL,
    ASC,
    DESC,
}