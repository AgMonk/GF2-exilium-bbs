package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.onClickLink
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.utils.CommentOps
import kot.gin.gf2exiliumbbs.utils.HtmlText
import kot.gin.gf2exiliumbbs.utils.adjustCountText
import kot.gin.gf2exiliumbbs.utils.countTextGreaterThan
import kot.gin.retrofit.enums.ComplaintReason
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.comment.CommentInfo
import kot.gin.retrofit.utils.DateTimeUtils
import kotlinx.coroutines.launch

/**
 * 回复卡片, 在主题详情页和单回复楼中楼中使用
 * @param info 回复信息
 * @param topicId 主题ID
 * @param sub 是否为子回复
 * @param parentCommentId 父回复ID
 * @param onDeleted 回复删除回调
 * @param onNav 导航回调
 * @param canDelete 是否可以删除该回复
 */
@Composable
fun CommentCard(
    info: CommentInfo,
    topicId: Int,
    parentCommentId: Int,
    sub: Boolean = false,
    canDelete: Boolean = false,
    onDeleted: () -> Unit,
    onNav: (Route) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLike by remember { mutableStateOf(info.isLike) }
    var likeNum by remember { mutableStateOf(info.likeNum) }
    var isDislike by remember { mutableStateOf(info.isDislike) }
    var dislikeNum by remember { mutableStateOf(info.dislikeNum) }
    var dialogDeleteVisible by remember { mutableStateOf(false) }
    var dialogComplaintVisible by remember { mutableStateOf(false) }
    var showFullCreateTime by remember { mutableStateOf(false) }

    Column(Modifier.padding(4.dp)) {
        Row {
            // 头像，IP，等级
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                onNav(Route.UserCenter(info.userId))
            }) {
                Avatar(size = 64.dp, avatar = info.userAvatar, frame = info.avatarFrame)
                Text(info.ipLocation)
                Text("Lv.${info.userLevel}", Modifier.padding(2.dp))
                if (info.isAuthor) Text("[楼主]", color = MaterialTheme.colorScheme.error)
            }
            Column(modifier = Modifier.padding(4.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    // 昵称
                    Text(info.userNickName, fontSize = 22.sp, modifier = Modifier.clickable {
                        onNav(Route.UserCenter(info.userId))
                    })
                    // 迭代回廊勋章
                    if (info.endlessFloor > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "🏛️${info.endlessFloor}",
                            fontSize = 12.sp
                        )
                    }

                    // 回复目标
                    if (info.replyToUid != null) {
                        Text("To: ${info.replyTo}", modifier = Modifier.clickable {
                            onNav(Route.UserCenter(info.replyToUid!!))
                        })
                    }
                }
                // 创建时间
                info.createDateTime?.also {
                    Row(Modifier.clickable { showFullCreateTime = !showFullCreateTime }) {
                        if (showFullCreateTime) {
                            Text(DateTimeUtils.DEFAULT_DATE_TIME_FORMATTER.format(it))
                        } else {
                            SimpleDateTime(it)
                        }
                    }
                }
                //                Text(info.content)
                HtmlText(info.content, onClickImage = { onNav(Route.ImagePreview(it)) }, onClickLink = { url ->
                    context.onClickLink(url, onNav)
                })


                // 楼中楼
                if (info.commentReply.isNotEmpty()) Column(
                    Modifier
                        .padding(8.dp)
                        .border(
                            width = 2.dp, color = MaterialTheme.colorScheme.inversePrimary, shape = RoundedCornerShape(4.dp)
                        )
                        .clickable { onNav(Route.Comment(topicId, info.commentId)) }) {
                    info.commentReply.subList(0, 2.coerceAtMost(info.commentReply.size)).forEachIndexed { index, it ->
                        ZebraBox(index) {
                            Row(modifier = Modifier.padding(4.dp)) {
                                Avatar(size = 16.dp, avatar = it.userAvatar, frame = it.avatarFrame)
                                Text(": ")
                                //                            Text(it.content)
                                HtmlText(it.content, onClickLink = { url ->
                                    context.onClickLink(url, onNav)
                                }, onClickImage = {})
                            }
                        }
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // 最新回复时间
                        info.commentReply.filter { it.createDateTime != null }
                            .maxByOrNull { it.createDateTime!! }?.createDateTime?.also {
                            SimpleDateTime(it)
                        }
                        if (countTextGreaterThan(info.replyNum, 2)) Text("共计 ${info.replyNum} 个回复")
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            // 楼层号
            if (!sub) Text(
                "${info.floorNum}楼", modifier = Modifier.clickable { onNav(Route.Comment(topicId, info.commentId)) })
            else Box {}
            // 统计信息
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (canDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除", modifier = Modifier.clickable {
                        dialogDeleteVisible = true
                    })
                }

                Icon(Icons.Filled.Warning, contentDescription = "举报", modifier = Modifier.clickable {
                    dialogComplaintVisible = true
                })

                // 回复楼中楼
                Row(Modifier.clickable {
                    onNav(
                        Route.Publish(
                            PublishType.COMMENT_SUB, topicId = topicId, commentId = parentCommentId, commentSubId = info.commentId
                        )
                    )
                }) {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "回复数")
                    if (countTextGreaterThan(info.replyNum, 0)) {
                        Spacer(Modifier.width(2.dp))
                        Text(info.replyNum)
                    }
                }
                Row(Modifier.clickable {
                    scope.launch {
                        try {
                            CommentOps.like(topicId, info.commentId)
                            if (isLike) {
                                likeNum = adjustCountText(likeNum, -1)
                                info.likeNum = adjustCountText(info.likeNum, -1)
                                toast("取消成功")
                            } else {
                                likeNum = adjustCountText(likeNum, 1)
                                info.likeNum = adjustCountText(info.likeNum, 1)
                                toast("点赞成功")
                            }
                            isLike = !isLike
                            info.isLike = !info.isLike

                            // 赞踩联动
                            if (isLike && isDislike) {
                                isDislike = false
                                dislikeNum = adjustCountText(dislikeNum, -1)
                                info.dislikeNum = adjustCountText(info.dislikeNum, -1)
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
                }
                Row(Modifier.clickable {
                    scope.launch {
                        try {
                            CommentOps.dislike(topicId, info.commentId)
                            if (isDislike) {
                                dislikeNum = adjustCountText(dislikeNum, -1)
                                info.dislikeNum = adjustCountText(info.dislikeNum, -1)
                                toast("取消成功")
                            } else {
                                dislikeNum = adjustCountText(dislikeNum, 1)
                                info.dislikeNum = adjustCountText(info.dislikeNum, 1)
                                toast("点踩成功")
                            }
                            isDislike = !isDislike
                            info.isDislike = !info.isDislike
                            // 赞踩联动
                            if (isLike && isDislike) {
                                isLike = false
                                likeNum = adjustCountText(likeNum, -1)
                                info.likeNum = adjustCountText(info.likeNum, -1)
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
    }

    when {
        dialogDeleteVisible -> {
            Dialog(onDismissRequest = { dialogDeleteVisible = false }) {
                Card {
                    Column(Modifier.padding(8.dp)) {
                        Text("确认删除回复？", fontSize = 18.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { dialogDeleteVisible = false }) { Text("取消") }
                            Button(onClick = {
                                scope.launch {
                                    try {
                                        CommentOps.delete(topicId, parentCommentId)
                                        toast("删除成功")
                                        dialogDeleteVisible = false
                                        onDeleted()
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
                                        width = 2.dp, color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        scope.launch {
                                            try {
                                                CommentOps.complaint(topicId, parentCommentId, r)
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