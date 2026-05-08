package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 缩略图缓存
 * @param originalUrl 原始图片地址
 * @param thumbnailUrl 缩略图地址
 * @param expired 过期时间
 */
@Entity
data class ThumbnailCache(
    @PrimaryKey
    val originalUrl: String,
    val thumbnailUrl: String,
    val expired: Long,
)
