package kot.gin.gf2exiliumbbs.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 导航用路由接口
 */
sealed interface Route : NavKey {
    /**
     * 主页
     */
    @Serializable
    data object Home : Route

    /**
     * 搜索
     */
    @Serializable
    data object Search : Route

    /**
     * 个人中心
     */
    @Serializable
    data class UserCenter(val userId: Int) : Route {
    }

    /**
     * 账号管理
     */
    @Serializable
    data object Account : Route

    /**
     * 登录
     * @property enable 登录成功后是否将其设置为当前账号
     * @property username 登录时使用的用户名
     */
    @Serializable
    data class Login(val enable: Boolean = false, val username: String? = null) : Route

    /**
     * 提醒消息
     */
    @Serializable
    data object Message : Route
}