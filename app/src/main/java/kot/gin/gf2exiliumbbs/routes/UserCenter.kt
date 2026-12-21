package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.onClickLink
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.routes.Route.ImagePreview
import kot.gin.gf2exiliumbbs.routes.Route.Topic
import kot.gin.gf2exiliumbbs.utils.HtmlText
import kot.gin.gf2exiliumbbs.utils.copyText
import kot.gin.gf2exiliumbbs.viewModel.UserCenterViewModel
import kot.gin.retrofit.enums.ComplaintUserReason
import kot.gin.retrofit.parameter.user.ComplaintUserForm
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.user.BlockUserForm
import kot.gin.retrofit.parameter.user.UserDetailForm
import kot.gin.retrofit.response.user.UserDetail
import kot.gin.retrofit.response.user.UserFollowed
import kotlinx.coroutines.launch

/**
 * 用户中心
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserCenterRoute(route: Route.UserCenter, onNav: (Route) -> Unit) {
    val viewModel = viewModel { UserCenterViewModel(route.userId) }
    val userDetail by viewModel.userDetail.observeAsState()
    val loading by viewModel.loading.observeAsState(false)
    val userTopicFlow = viewModel.userTopic.collectAsLazyPagingItems()
    val userCommentFlow = viewModel.userComment.collectAsLazyPagingItems()
    val userFavorFlow = viewModel.userFavor.collectAsLazyPagingItems()
    val userFansFlow = viewModel.userFans.collectAsLazyPagingItems()
    val userFollowFlow = viewModel.userFollow.collectAsLazyPagingItems()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val account by viewModel.account.observeAsState()
    val isSelf = account?.uid == userDetail?.uid

    // 举报对话框状态
    var dialogComplaintVisible by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(), topBar = {
            TopAppBar(title = { Text("用户中心") }, actions = {
                IconButton(onClick = {
                    onNav(Route.GameData(route.userId))
                }) {
                    Icon(Icons.Filled.Gamepad, contentDescription = "游戏账号")
                }
                // 举报按钮 - 仅在其他人的用户中心显示
                if (userDetail != null && !isSelf) {
                    IconButton(onClick = {
                        dialogComplaintVisible = true
                    }) {
                        Icon(Icons.Filled.Warning, contentDescription = "举报")
                    }
                }
                // 刷新按钮
                IconButton(onClick = {
                    viewModel.loadUserDetail()
                    userTopicFlow.refresh()
                    userCommentFlow.refresh()
                    userFavorFlow.refresh()
                    userFansFlow.refresh()
                    userFollowFlow.refresh()
                }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                }
            })
        }) { innerPadding ->
        if (loading) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                LoadingSop(size = 120.dp)
            }
        } else if (userDetail != null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // 用户信息头部
                userDetail?.let { detail -> UserInfoHeader(userDetail = detail, onNav = onNav) }

                // TabRowPager显示三个标签页
                TabRowPager(
                    modifier = Modifier.weight(1f),
                    tabList = listOfNotNull(
                        TabInfo(text = "主题") {
                            LoadingLazyColumn(lazyPagingItems = userTopicFlow) { topic, index ->
                                ZebraBox(
                                    index, modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onNav(Topic(topic.topicId))
                                        }, content = {
                                        TopicCard(
                                            info = topic, onClickImage = { onNav(ImagePreview(it)) })
                                    }
                                )
                            }
                        },
                        TabInfo(text = "回复") {
                            LoadingLazyColumn(lazyPagingItems = userCommentFlow) { comment, index ->
                                ZebraBox(
                                    index, modifier = Modifier
                                        .fillMaxWidth(),
                                    content = {
                                        Column(
                                            modifier = Modifier.clickable {
                                                onNav(Topic(comment.topicId))
                                            }) {
                                            HtmlText(
                                                comment.content,
                                                onClickImage = { onNav(ImagePreview(it)) },
                                                onClickLink = { url ->
                                                    context.onClickLink(url, onNav = onNav)
                                                })
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                // 标题加粗
                                                Text(comment.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                Spacer(Modifier.width(8.dp))
                                                comment.createDateTime?.also { SimpleDateTime(it) }
                                            }
                                        }
                                    }
                                )
                            }
                        },
                        if (userDetail?.showFavor == true || isSelf) TabInfo(text = "收藏") {
                            LoadingLazyColumn(lazyPagingItems = userFavorFlow) { topic, index ->
                                ZebraBox(
                                    index, modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onNav(Topic(topic.topicId))
                                        }, content = { TopicCard(info = topic, onClickImage = { onNav(ImagePreview(it)) }) }
                                )
                            }
                        } else null,
                        if (userDetail?.showFans == true || isSelf) TabInfo(text = "粉丝") {
                            UserGridList(users = userFansFlow, onNav = onNav)
                        } else null,
                        if (userDetail?.showFollow == true || isSelf) TabInfo(text = "关注") {
                            UserGridList(users = userFollowFlow, onNav = onNav)
                        } else null,
                    ))
            }
        }

        // 举报对话框
        if (dialogComplaintVisible && userDetail != null) {
            Dialog(onDismissRequest = { dialogComplaintVisible = false }) {
                Card {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("请选择举报理由", fontSize = 20.sp)
                        ComplaintUserReason.entries.forEach { reason ->
                            Box(
                                Modifier
                                    .border(
                                        width = 2.dp, color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        scope.launch {
                                            try {
                                                val uid = userDetail?.uid ?: return@launch
                                                Repo.get().userApi.complaint(ComplaintUserForm(uid, reason)).awaitSuspend()
                                                toast("举报已提交")
                                                dialogComplaintVisible = false
                                            } catch (e: Exception) {
                                                if (e is GF2Exception) {
                                                    toast("举报失败: ${e.code}, ${e.message}")
                                                } else {
                                                    dLog("举报失败: ${e.message}")
                                                    e.printStackTrace()
                                                    toast("举报失败")
                                                }
                                            }
                                        }
                                    }) {
                                Text(reason.description, fontSize = 18.sp, modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


/**
 * 用户信息头部区域
 */
@Composable
private fun UserInfoHeader(userDetail: UserDetail, onNav: (Route) -> Unit) {
    val viewModel = viewModel { UserCenterViewModel(userDetail.uid) }
    val account by viewModel.account.observeAsState()
    val isCurrentUser = account != null && account?.uid == userDetail.uid

    val context = LocalContext.current
    var isFollowed by remember { mutableStateOf(userDetail.isFollow) }
    var loadingFollow by remember { mutableStateOf(false) }
    var isBlocked by remember { mutableStateOf(userDetail.isBlock) }
    var loadingBlock by remember { mutableStateOf(false) }
    var isBlacked by remember { mutableStateOf(userDetail.blackStatus == kot.gin.retrofit.enums.BlackType.TRUE) }
    var loadingBlack by remember { mutableStateOf(false) }
    var showNicknameMenu by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showBlackDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val toggleBlock = {
        if (!loadingBlock) scope.launch {
            loadingBlock = true
            try {
                Repo.get().userApi.block(BlockUserForm(userDetail.uid)).awaitSuspend()
                isBlocked = !isBlocked
                showBlockDialog = false
                toast(if (isBlocked) "已屏蔽" else "已取消屏蔽")
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("操作失败: ${e.code}, ${e.message}")
                } else {
                    dLog("屏蔽操作失败: ${e.message}")
                    e.printStackTrace()
                    toast("操作失败")
                }
            } finally {
                loadingBlock = false
            }
        }
    }

    val toggleBlack = {
        if (!loadingBlack) scope.launch {
            loadingBlack = true
            try {
                Repo.get().userApi.black(UserDetailForm(userDetail.uid)).awaitSuspend()
                isBlacked = !isBlacked
                showBlackDialog = false
                toast(if (isBlacked) "已拉黑" else "已取消拉黑")
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("操作失败: ${e.code}, ${e.message}")
                } else {
                    dLog("拉黑操作失败: ${e.message}")
                    e.printStackTrace()
                    toast("操作失败")
                }
            } finally {
                loadingBlack = false
            }
        }
    }


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // 头像 - 点击跳转到个人资料（仅自己的用户中心）
            Box(
                modifier = Modifier.clickable(
                    enabled = isCurrentUser, onClick = {
                        if (isCurrentUser) {
                            onNav(Route.Profile)
                        }
                    })
            ) {
                Avatar(
                    size = 80.dp, avatar = userDetail.avatar, frame = userDetail.avatarFrame
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                // 用户信息列
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 昵称和等级行
                    Row(
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 昵称 - 点击弹出菜单
                        Box {
                            Text(
                                text = userDetail.nickName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    showNicknameMenu = true
                                })

                            // 昵称菜单
                            DropdownMenu(
                                expanded = showNicknameMenu, onDismissRequest = { showNicknameMenu = false }) {
                                DropdownMenuItem(text = { Text("复制链接") }, onClick = {
                                    context.copyText(getUserLink(userDetail.uid), "已复制")
                                    showNicknameMenu = false
                                })
                                DropdownMenuItem(text = { Text("复制昵称") }, onClick = {
                                    context.copyText(userDetail.nickName, "已复制")
                                    showNicknameMenu = false
                                })
                                DropdownMenuItem(text = { Text("复制HTML链接") }, onClick = {
                                    val htmlLink = "<a href=\"${getUserLink(userDetail.uid)}\">${userDetail.nickName}</a>"
                                    context.copyText(htmlLink, "已复制")
                                    showNicknameMenu = false
                                })
                            }
                        }
                    }
                    userDetail.vip.takeIf { it.isNotEmpty() }?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.ic_recommend_24), contentDescription = "个人认证")
                            Text(text = "个人认证: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // 迭代回廊勋章
                    if (userDetail.endlessFloor > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.ic_recommend_24), contentDescription = "迭代回廊")
                            Text(text = "迭代回廊 ${userDetail.endlessFloor}层", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (userDetail.endlessRank > 0) {
                                Text(
                                    text = " (前${userDetail.endlessRank}%)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    // 签名 - 点击跳转到个人资料（仅自己的用户中心）
                    userDetail.signature.takeIf { it.isNotEmpty() }?.let {
                        Text(
                            text = it,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable(
                                enabled = isCurrentUser, onClick = {
                                    if (isCurrentUser) {
                                        onNav(Route.Profile)
                                    }
                                })
                        )
                    }

                    if (userDetail.authLock != 0) {
                        Text(text = "此用户已被封禁", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }

            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 统计数据行：获赞数、粉丝数、关注数
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()
        ) {
            StatItem(label = "属地", value = userDetail.ipLocation)
            StatItem(label = "等级", value = userDetail.level.toString())
            StatItem(label = "获赞", value = userDetail.likes)
            StatItem(label = "粉丝", value = userDetail.fans.toString())
            StatItem(label = "关注", value = userDetail.follows.toString())
        }
        // 关注按钮 - 仅在其他人的用户中心显示
        if (!isCurrentUser) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            loadingFollow = true
                            Repo.get().userApi.follow(userDetail.uid).awaitSuspend()
                            isFollowed = !isFollowed
                            loadingFollow = false
                        }
                    }, colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowed) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primary,
                        contentColor = if (isFollowed) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (loadingFollow) {
                        LoadingSop()
                    } else Text(if (isFollowed) "已关注" else "关注")
                }

                // 屏蔽按钮
                Button(
                    onClick = { if (isBlocked) toggleBlock() else showBlockDialog = true }, colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBlocked) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isBlocked) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    if (loadingBlock) LoadingSop() else Text(if (isBlocked) "已屏蔽" else "屏蔽")
                }

                // 拉黑按钮
                Button(
                    onClick = { if (isBlacked) toggleBlack() else showBlackDialog = true }, colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBlacked) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = if (isBlacked) MaterialTheme.colorScheme.onError
                        else MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    if (loadingBlack) LoadingSop() else Text(if (isBlacked) "已拉黑" else "拉黑")
                }
            }
        }


        // 屏蔽确认对话框
        if (showBlockDialog) {
            Dialog(onDismissRequest = { showBlockDialog = false }) {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("确认屏蔽", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("屏蔽后无法在社区首页各个版区看到对方发布的新帖，确认要屏蔽此用户吗？")
                        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { showBlockDialog = false }) { Text("取消") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(enabled = !loadingBlock, onClick = { toggleBlock() }) { Text("确认") }
                        }
                    }
                }
            }
        }

        // 拉黑确认对话框
        if (showBlackDialog) {
            Dialog(onDismissRequest = { showBlackDialog = false }) {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("确认拉黑", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("拉黑后将解除双方的关注关系，对方无法关注你以及再跟你进行任何互动，之后你无法再看到对方发布的内容以及对方也无法看到你的发布内容。")
                        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { showBlackDialog = false }) { Text("取消") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(enabled = !loadingBlack, onClick = { toggleBlack() }) { Text("确认") }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 统计项组件
 */
@Composable
private fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold
        )
        Text(
            text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 获取用户链接
 */
private fun getUserLink(userId: Int): String {
    return "https://gf2-bbs.exiliumgf.com/user?id=$userId"
}

/**
 * 用户网格列表组件 - 以3列网格显示用户头像和昵称
 */
@Composable
private fun UserGridList(
    users: androidx.paging.compose.LazyPagingItems<UserFollowed>, onNav: (Route) -> Unit
) {
    // 使用 LazyVerticalGrid 替代 LoadingLazyColumn
    val loadState = users.loadState

    when {
        loadState.refresh is androidx.paging.LoadState.Loading && users.itemCount == 0 -> {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                LoadingSop(size = 120.dp)
            }
        }

        loadState.refresh is androidx.paging.LoadState.Error && users.itemCount == 0 -> {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("加载失败")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { users.refresh() }) {
                        Text("重试")
                    }
                }
            }
        }

        else -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                items(
                    count = users.itemCount, key = users.itemKey { it.id }) { index ->
                    val user = users[index]
                    if (user != null) {
                        UserGridCard(user = user, onNav = onNav)
                    }
                }

                // 加载更多指示器
                if (loadState.append is androidx.paging.LoadState.Loading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp), contentAlignment = Alignment.Center
                        ) {
                            LoadingSop(size = 40.dp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 用户网格卡片组件 - 显示用户头像和昵称
 */
@Composable
private fun UserGridCard(
    user: UserFollowed, onNav: (Route) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onNav(Route.UserCenter(user.id)) }
            .padding(8.dp)) {
        Avatar(
            size = 64.dp, avatar = user.avatar
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = user.nickName, fontSize = 14.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}