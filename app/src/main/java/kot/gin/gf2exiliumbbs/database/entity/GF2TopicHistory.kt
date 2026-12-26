package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.topic.TopicDetail
import java.time.ZonedDateTime

/**
 * 主题浏览历史实体
 */
@Entity(tableName = "GF2TopicHistory")
data class GF2TopicHistory(
    @PrimaryKey
    val topicId: Int,
    val title: String = "",
    val commentNum: String = "",
    val likeNum: String = "",
    val userAvatar: String = "",
    val userAvatarFrame: String = "",  // 头像框
    val userNickName: String = "",
    val userLevel: Int = 0,
    val createTime: String,
    val lastViewTime: ZonedDateTime = ZonedDateTime.now(), // 最后浏览时间
    val picList: List<String> = emptyList() // 图片列表
) {
    /**
     * 次构造方法：从TopicDetail创建历史记录
     */
    constructor(topicDetail: TopicDetail) : this(
        topicId = topicDetail.topicId,
        title = topicDetail.title,
        commentNum = topicDetail.commentNum,
        likeNum = topicDetail.likeNum,
        userAvatar = topicDetail.userAvatar,
        userAvatarFrame = topicDetail.avatarFrame,
        userNickName = topicDetail.userNickName,
        userLevel = topicDetail.userLevel,
        createTime = topicDetail.createTime,
        lastViewTime = ZonedDateTime.now(),
        picList = topicDetail.picList ?: emptyList()
    )
}