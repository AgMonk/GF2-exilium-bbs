package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 翀游社账号
 * @param uid 用户ID
 * @param username 用户名
 * @param password 密码（已加密）
 * @param source 账号类型 (phone | mail)
 * @param token 令牌
 * @param enable 是否为当前账号
 * @constructor
 */
@Entity
data class GF2Account(
    @PrimaryKey
    val uid: Int,
    val token: String,
    val username: String = "",
    val password: String = "",
    val source: String = "",
    val nickName: String = "",
    val avatar: String = "",
    val avatarFrame: String = "",
    val enable: Boolean = false,
)
