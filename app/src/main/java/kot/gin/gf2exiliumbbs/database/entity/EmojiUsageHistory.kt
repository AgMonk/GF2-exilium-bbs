package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 表情包使用历史
 * @param imageUrl 表情包图片地址
 * @param usageCount 总使用次数
 * @param lastUsedTime 最后一次使用时间（时间戳）
 */
@Entity
data class EmojiUsageHistory(
    @PrimaryKey
    val imageUrl: String,
    val usageCount: Int = 0,
    val lastUsedTime: Long = 0L
)