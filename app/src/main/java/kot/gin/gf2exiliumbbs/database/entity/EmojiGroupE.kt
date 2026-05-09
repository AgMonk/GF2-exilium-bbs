package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.publish.EmojiGroup

/**
 * 缓存表情包分组的数据库实体
 * @param id 分组ID
 * @param cover 封面
 * @param enable 是否启用
 */
@Entity
data class EmojiGroupE(
    @PrimaryKey
    val id: Int,
    val cover: String,
    val enable: Boolean = true,
) {
    constructor(e: EmojiGroup) : this(
        id = e.classifyId,
        cover = e.imgAddr
    )
}
