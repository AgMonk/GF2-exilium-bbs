package kot.gin.gf2exiliumbbs.enums

import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.routes.Route
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * 内部链接枚举
 * @property uri 链接路径
 * @property description 描述
 * @property toRoute 转换为路由
 * @property toUrl 转换为链接
 */
enum class InnerUri(val uri: String, val description: String, val toRoute: (id: Int) -> Route) {
    TOPIC_DETAIL("/threadInfo", "主题详情", { Route.Topic(it) }),
    SHARE("/share", "分享主题", { Route.Topic(it) }),
    THEME_DETAIL("/themeInfo", "话题详情", { Route.Theme(it) }),
    USER_CENTER("/user", "用户中心", { Route.UserCenter(it) }),
    GAME_DATA("/m/otherData", "游戏数据", { Route.GameData(it) }),
    GAME_DATA_SELF("/m/own", "游戏数据", { Route.GameData() }),

    ;

    fun toUrl(id: Int): HttpUrl {
        return HttpUrl.Builder()
            .scheme("https")
            .host(HOST)
            .addPathSegment(uri.substring(1))
            .addQueryParameter("id", id.toString())
            .build()
    }

    companion object {
        const val HOST = "gf2-bbs.exiliumgf.com"
        const val HOST_1 = "gf2-bbs.sunborngame.com"
        val URL_PATTERN = "https*://(.+?)/[A-Za-z0-9?=&%/]+".toPattern()

        fun fromUrl(url: String): InnerUri? {
            val httpUrl = url.toHttpUrlOrNull() ?: return null
            return entries.firstOrNull { it.uri == httpUrl.encodedPath }
        }

        /**
         * 从一段文本中找出所有内部链接
         */
        fun findInnerUrls(text: String): List<String> {
            val matcher = URL_PATTERN.matcher(text)
            val urls = mutableListOf<String>()
            while (matcher.find()) {
                val url = matcher.group()
                val host = matcher.group(1)
                if (fromUrl(url) != null && (host == HOST || host == HOST_1)) {
                    urls.add(url)
                    dLog("发现内部链接: $url")
                }
            }
            return urls
        }
    }
}