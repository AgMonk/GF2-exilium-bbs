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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.onClickLink
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.routes.Route.ImagePreview
import kot.gin.gf2exiliumbbs.routes.Route.Topic
import kot.gin.gf2exiliumbbs.utils.HtmlText
import kot.gin.gf2exiliumbbs.utils.copyText
import kot.gin.gf2exiliumbbs.viewModel.UserCenterViewModel
import kot.gin.retrofit.enums.ComplaintUserReason
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.user.UserDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserCenterRoute(route: Route.UserCenter, onNav: (Route) -> Unit) {
    val viewModel = viewModel { UserCenterViewModel(route.userId) }
    val userDetail by viewModel.userDetail.observeAsState()
    val loading by viewModel.loading.observeAsState(false)
    val userTopicFlow = viewModel.userTopic.collectAsLazyPagingItems()
    val userCommentFlow = viewModel.userComment.collectAsLazyPagingItems()
    val userFavorFlow = viewModel.userFavor.collectAsLazyPagingItems()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 举报对话框状态
    var dialogComplaintVisible by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(), topBar = {
            TopAppBar(title = { Text("用户中心") }, actions = {
                // 举报按钮 - 仅在其他人的用户中心显示
                if (userDetail != null && viewModel.account.value?.uid != userDetail?.uid) {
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
                    modifier = Modifier.weight(1f), tabList = listOf(
                        TabInfo(text = "主题") {
                            LoadingLazyColumn(lazyPagingItems = userTopicFlow) { topic, index ->
                                TopicFrame(index, onClick = { onNav(Topic(topic.topicId)) }) {
                                    TopicCard(
                                        info = topic, onClickImage = { onNav(ImagePreview(it)) })
                                }
                            }
                        },
                        TabInfo(text = "回复") {
                            LoadingLazyColumn(lazyPagingItems = userCommentFlow) { comment, index ->
                                CommentFrame(index) {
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
                                            SimpleDateTime(comment.createDateTime)
                                        }
                                    }
                                }
                            }
                        },
                        TabInfo(text = "收藏") {
                            LoadingLazyColumn(lazyPagingItems = userFavorFlow) { topic, index ->
                                TopicFrame(index, onClick = { onNav(Topic(topic.topicId)) }) {
                                    TopicCard(info = topic, onClickImage = { onNav(ImagePreview(it)) })
                                }
                            }
                        },
                    )
                )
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
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.error,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        scope.launch {
                                            try {
                                                Repo.get().userApi.complaint(reason).awaitSuspend()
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
                                    }
                            ) {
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
    var showNicknameMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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

                        Text(
                            text = "Lv.${userDetail.level}", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // 签名 - 点击跳转到个人资料（仅自己的用户中心）
                    Text(text = userDetail.signature.takeIf { it.isNotEmpty() } ?: "这个人很神秘，什么都没有留下",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable(
                            enabled = isCurrentUser, onClick = {
                                if (isCurrentUser) {
                                    onNav(Route.Profile)
                                }
                            }))

                    // IP属地
                    Text(text = "IP属地: ${userDetail.ipLocation.takeIf { it.isNotEmpty() } ?: "未知"}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // 游戏账号信息 - 点击跳转到游戏数据页
                GameAccountInfo(userDetail, onNav = onNav)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 统计数据行：获赞数、粉丝数、关注数
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.fillMaxWidth()
        ) {
            // 关注按钮 - 仅在其他人的用户中心显示
            if (!isCurrentUser) {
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
            }
            StatItem(label = "获赞", value = userDetail.likes)
            StatItem(label = "粉丝", value = userDetail.fans.toString(), clickable = true, onClick = {
                toastDev("粉丝列表")
            })
            StatItem(label = "关注", value = userDetail.follows.toString(), clickable = true, onClick = {
                toastDev("关注列表")
            })
        }
    }
}

/**
 * 统计项组件
 */
@Composable
private fun StatItem(
    label: String, value: String, clickable: Boolean = false, onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(enabled = clickable, onClick = onClick)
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
 * 游戏账号信息组件
 */
@Composable
private fun GameAccountInfo(
    userDetail: UserDetail, onNav: (Route) -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.clickable(onClick = {
            // 点击卡片其他部分跳转到游戏数据页
            onNav(Route.GameData(userDetail.uid))
        }), colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ), border = androidx.compose.foundation.BorderStroke(
            width = 1.dp, color = MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "游戏数据", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = userDetail.gameNickName, // 占位符
                fontSize = 14.sp, fontWeight = FontWeight.Medium
            )
            Text(
                text = "Lv.${userDetail.gameCommanderLevel}", // 占位符
                fontSize = 12.sp, color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "UID:${userDetail.gameUid}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    // 点击UID时复制UID
                    context.copyText(userDetail.uid.toString(), "已复制")
                })
        }
    }
}

/**
 * 获取用户链接
 */
private fun getUserLink(userId: Int): String {
    return "https://gf2-bbs.exiliumgf.com/user?id=$userId"
}