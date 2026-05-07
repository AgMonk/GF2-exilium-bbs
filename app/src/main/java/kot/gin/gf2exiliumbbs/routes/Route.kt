package kot.gin.gf2exiliumbbs.routes

import androidx.navigation3.runtime.NavKey
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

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

    /**
     * 主题
     */
    @Serializable
    data class Topic(val topicId: Int, val onlyAuthor: Boolean = false) : Route

    /**
     * 单个回复
     */
    @Serializable
    data class Comment(val topicId: Int, val commentId: Int) : Route

    @Serializable
    data class Category(val categoryId: Int) : Route

    @Serializable
    data class Theme(val themeId: Int) : Route

    @Serializable
    data object ThemeCenter : Route

    @Serializable
    data class GameData(val userId: Int? = null) : Route
    companion object {
        const val TAG = "GF2-ROUTE"
        const val HOST = "gf2-bbs.exiliumgf.com"
        fun parseFromUrl(url: String): Route? {
            val httpUrl = url.toHttpUrlOrNull()
            if (httpUrl == null) {
                dLog("不合法的url: $url", TAG)
                return null;
            }
            if (HOST != httpUrl.host) {
                dLog("非官方站点: ${httpUrl.host}", TAG)
                return null;
            }
            val lastPath = httpUrl.pathSegments.lastOrNull()
            val id = httpUrl.queryParameter("id")?.toIntOrNull()
            if (id == null) {
                dLog("id参数获取失败: $url")
                return null
            }
            if (lastPath == null) {
                dLog("lastPath获取失败: $url")
                return null
            }

            return when (lastPath) {
                "threadInfo" -> {
                    toastDev("跳转到帖子详情: $id")
                    null
                }

                "themeInfo" -> {
                    toastDev("跳转到话题详情: $id")
                    null
                }

                "user" -> UserCenter(id)

                "otherData" -> {
                    toastDev("跳转到游戏数据: $id")
                    null
                }

                else -> {
                    toastDev("不支持的页面: $url")
                    null
                }
            }
        }
    }
}