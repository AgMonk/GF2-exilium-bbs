package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.ui.theme.red
import kot.gin.gf2exiliumbbs.utils.CommentOps
import kot.gin.gf2exiliumbbs.utils.HtmlText
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.comment.CommentInfo
import kot.gin.retrofit.utils.DateTimeUtils
import kotlinx.coroutines.launch

/**
 * 回复卡片, 在主题详情页和单回复楼中楼中使用
 * @param info 回复信息
 * @param topicId 主题ID
 * @param sub 是否为子回复
 */
@Composable
fun CommentCard(
    info: CommentInfo,
    topicId: Int,
    parentCommentId: Int,
    sub: Boolean = false,
    onNav: (Route) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLike by remember { mutableStateOf(info.isLike) }
    var likeNum by remember { mutableIntStateOf(info.likeNum) }
    var isDislike by remember { mutableStateOf(info.isDislike) }
    var dislikeNum by remember { mutableIntStateOf(info.dislikeNum) }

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
                Text(DateTimeUtils.DEFAULT_DATE_TIME_FORMATTER.format(info.createDateTime))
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
                    if (info.replyNum > 2) Text(
                        "点击查看全部 ${info.replyNum} 个回复",
                        modifier = Modifier.padding(3.dp)
                    )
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
                    scope.launch {
                        try {
                            CommentOps.like(topicId, parentCommentId)
                            if (isLike) {
                                likeNum--
                                info.likeNum--
                            } else {
                                likeNum++
                                info.likeNum++
                            }
                            isLike = !isLike
                            info.isLike = !info.isLike
                            toast("点赞成功")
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
                    Text(likeNum.toString())
                }
                Row(Modifier.clickable {
                    scope.launch {
                        try {
                            CommentOps.dislike(topicId, parentCommentId)
                            if (isDislike) {
                                dislikeNum--
                                info.dislikeNum--
                            } else {
                                dislikeNum++
                                info.dislikeNum++
                            }
                            isDislike = !isDislike
                            info.isDislike = !info.isDislike
                            toast("点踩成功")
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
                    Text(dislikeNum.toString())
                }
            }
        }
    }
}