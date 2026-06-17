package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 自定义表情包分组
 * @param id 分组ID（自增）
 * @param name 分组名
 * @param prefix 分组文件名前缀（纯英文）
 * @param enable 是否启用
 * @param subscribeUrl 订阅地址（可选，订阅分组时不为空）
 * @param lastSubscribeUpdateTime 上次订阅更新时间（毫秒时间戳）
 * @param isSubscribed 是否通过订阅地址创建
 */
@Entity
data class CustomEmojiGroupE(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val prefix: String,
    val enable: Boolean = true,
    val subscribeUrl: String? = null,
    val lastSubscribeUpdateTime: Long? = null,
    val isSubscribed: Boolean = false,
)