package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 收藏图片
 * @param imageUrl 图片地址
 * @param usageCount 总使用次数
 * @param lastUsedTime 最后一次使用时间（时间戳）
 */
@Entity
data class FavoriteImage(
    @PrimaryKey
    val imageUrl: String,
    val usageCount: Int = 0,
    val lastUsedTime: Long = 0L
)
