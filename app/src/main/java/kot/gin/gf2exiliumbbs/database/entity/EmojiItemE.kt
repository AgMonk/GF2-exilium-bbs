package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.publish.EmojiItem

/**
 * 缓存表情包的数据库实体
 * @param id 表情包ID
 * @param url 表情包图片URL
 * @param description 描述
 */
@Entity
data class EmojiItemE(
    @PrimaryKey val id: Int,
    val url: String,
    val description: String,
    val groupId: Int,
) {
    constructor(groupId: Int, e: EmojiItem) : this(
        id = e.id,
        url = e.urlPath,
        description = e.urlDesc,
        groupId = groupId
    )
}
