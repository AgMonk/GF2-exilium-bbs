package kot.gin.gf2exiliumbbs.mmkv

import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.enums.ImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.commentSortType
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.contentImageShow
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.contentImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicImageShow
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicSortType
import kot.gin.gf2exiliumbbs.utils.isWifiConnected
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.TopicSortType

/**
 * 使用MMKV管理的偏好设置
 * @property topicSortType 版面主题默认的排序方式
 * @property commentSortType 主题内回复默认的排序方式
 * @property topicImageStrategy 镇楼图显示策略
 * @property topicImageShow 镇楼图是否显示
 * @property contentImageStrategy 正文图显示策略
 * @property contentImageShow 正文图是否显示
 */
object MMKVPreference {
    var topicSortType: TopicSortType by MMKVDelegate(
        key = "TopicSortType",
        defaultValue = TopicSortType.DEFAULT,
        encode = { e -> e.name },
        decode = { a -> TopicSortType.entries.firstOrNull { it.name == a.toString() } }
    )

    var commentSortType: CommentSortType by MMKVDelegate(
        key = "CommentSortType",
        defaultValue = CommentSortType.DEFAULT,
        encode = { e -> e.name },
        decode = { a -> CommentSortType.entries.firstOrNull { it.name == a.toString() } }
    )

    var topicImageStrategy: ImageStrategy by MMKVDelegate(
        key = "topicImageStrategy",
        defaultValue = ImageStrategy.WIFI,
        encode = { e -> e.name },
        decode = { a -> ImageStrategy.entries.firstOrNull { it.name == a.toString() } }
    )

    val topicImageShow
        get() = when (topicImageStrategy) {
            ImageStrategy.ALWAYS -> true
            ImageStrategy.WIFI -> App.INSTANCE.applicationContext.isWifiConnected()
            ImageStrategy.NEVER -> false
        }
    var contentImageStrategy: ImageStrategy by MMKVDelegate(
        key = "contentImageStrategy",
        defaultValue = ImageStrategy.WIFI,
        encode = { e -> e.name },
        decode = { a -> ImageStrategy.entries.firstOrNull { it.name == a.toString() } }
    )

    val contentImageShow
        get() = when (contentImageStrategy) {
            ImageStrategy.ALWAYS -> true
            ImageStrategy.WIFI -> App.INSTANCE.applicationContext.isWifiConnected()
            ImageStrategy.NEVER -> false
        }

}