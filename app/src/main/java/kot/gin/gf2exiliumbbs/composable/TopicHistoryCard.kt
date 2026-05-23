package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicHistory
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference

@Composable
fun TopicHistoryCard(history: GF2TopicHistory, onClickImage: (String) -> Unit, onClick: () -> Unit) {
    Column(
        Modifier
            .padding(4.dp)
            .clickable { onClick() }
    ) {
        // 标题，赞回数
        Row {
            Text(history.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            Text("回:${history.commentNum}")
            Spacer(Modifier.width(2.dp))
            Text("赞:${history.likeNum}")
        }

        // 镇楼图
        if (history.picList.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                history.picList.subList(0, history.picList.size.coerceAtMost(3)).forEach { url ->
                    ThumbnailImage(
                        url,
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { onClickImage(url) },
                        loading = { LoadingSop(100.dp) },
                        useThumbnail = MMKVPreference.topicImageUseThumbnail
                    )
                }
            }
        }

        // 底部信息
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(avatar = history.userAvatar, frame = history.userAvatarFrame)
                Text("${history.userNickName} Lv${history.userLevel}")
            }
            Text(history.createTime)
        }
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Text("最后浏览: ")
            SimpleDateTime(history.lastViewTime)
        }
    }
}