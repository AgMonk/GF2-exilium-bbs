package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 翀游社账号
 * @param uid 用户ID
 * @param username 用户名
 * @param password 密码（已加密）
 * @param token 令牌
 * @param enable 是否为当前账号
 * @param autoSignIn 自动开关：签到
 * @param autoDailyTask 自动开关： 日常任务
 * @param autoExchange 自动开关：道具兑换
 * @constructor
 */
@Entity
data class GF2Account(
    @PrimaryKey
    val uid: Int,
    val token: String,
    val username: String = "",
    val password: String = "",
    val enable: Boolean = false,
    val autoSignIn: Boolean = false,
    val autoDailyTask: Boolean = false,
    val autoExchange: Boolean = false,
)
