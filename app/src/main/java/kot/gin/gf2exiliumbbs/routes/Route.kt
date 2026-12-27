package kot.gin.gf2exiliumbbs.routes

import androidx.navigation3.runtime.NavKey
import kot.gin.gf2exiliumbbs.enums.InnerUri
import kot.gin.gf2exiliumbbs.enums.PublishType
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
     * 通过浏览器登录
     * @property enable 登录成功后是否将其设置为当前账号
     * @property username 登录时使用的用户名
     */
    @Serializable
    data class LoginByBrowser(val enable: Boolean = false, val username: String? = null) : Route

    /**
     * 验证码登录（原生页面）
     * @property enable 登录成功后是否将其设置为当前账号
     */
    @Serializable
    data class LoginByCode(val enable: Boolean = false) : Route

    /**
     * 提醒消息
     */
    @Serializable
    data object Message : Route

    /**
     * 应用更新
     */
    @Serializable
    data object AppRelease : Route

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

    /**
     * 发布用路由
     * @property type 发布类型
     * @property categoryId 版面ID，新主题或主题编辑需要
     * @property draftId 草稿ID，新主题或主题编辑需要
     * @property topicId 主题ID，主题编辑或回复发布需要
     * @property commentId 回复ID，回复楼中楼需要
     * @property commentSubId 楼中楼ID，回复楼中楼其他人需要
     */
    @Serializable
    data class Publish(
        val type: PublishType,
        val categoryId: Int? = null,
        val topicId: Int? = null,
        val draftId: Int? = null,
        val commentId: Int? = null,
        val commentSubId: Int? = null,
    ) : Route

    @Serializable
    data class ImagePreview(val url: String) : Route

    /**
     * 主题浏览历史
     */
    @Serializable
    data object TopicHistory : Route

    /**
     * 个人资料
     */
    @Serializable
    data object Profile : Route

    /**
     * 隐私设置
     */
    @Serializable
    data object PrivacySettings : Route


    @Serializable
    data object HeroList : Route

    @Serializable
    data class StrategyCollection(val id: Int) : Route

    companion object {
        /**
         * 从文本中尝试解析内部链接为[Route]对象，取第一个
         */
        fun String.toRoute(): Route? {
            return InnerUri.findInnerUrls(this).firstOrNull()?.let { url ->
                val id = url.toHttpUrlOrNull()?.queryParameter("id")?.toIntOrNull()
                val innerUri = url.let { u -> InnerUri.fromUrl(u) }
                if (innerUri != null && id != null) innerUri.toRoute(id) else null
            }
        }
    }
}