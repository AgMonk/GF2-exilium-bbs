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

    @Serializable
    data object Configuration : Route
}