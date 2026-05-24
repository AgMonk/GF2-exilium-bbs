package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 回复草稿
 * 用于在发布回复时暂存正文内容
 * @param draftId 主键，格式为 topicId_commentId_commentSubId
 * @param topicId 主题ID
 * @param commentId 评论ID
 * @param commentSubId 子评论ID
 * @param content 草稿正文内容
 * @param createTime 创建时间
 * @param updateTime 更新时间
 */
@Entity
data class ReplyDraft(
    @PrimaryKey
    val draftId: String, // topicId_commentId_commentSubId
    val topicId: Int,
    val commentId: Int,
    val commentSubId: Int,
    val content: String,
    val createTime: Long,
    val updateTime: Long
) {
    companion object {
        fun generateDraftId(topicId: Int, commentId: Int, commentSubId: Int): String {
            return "${topicId}_${commentId}_${commentSubId}"
        }
    }
}