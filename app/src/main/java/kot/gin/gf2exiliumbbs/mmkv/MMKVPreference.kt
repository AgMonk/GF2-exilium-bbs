package kot.gin.gf2exiliumbbs.mmkv

import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.enums.ImageStrategy
import kot.gin.gf2exiliumbbs.utils.isWifiConnected
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.TopicSortType

object MMKVPreference {
    var topicSortType: TopicSortType by MMKVDelegate("TopicSortType", TopicSortType.DEFAULT)
    var commentSortType: CommentSortType by MMKVDelegate("CommentSortType", CommentSortType.DEFAULT)
    var topicImageStrategy: ImageStrategy by MMKVDelegate("topicImageStrategy", ImageStrategy.WIFI)
    var contentImageStrategy: ImageStrategy by MMKVDelegate("contentImageStrategy", ImageStrategy.WIFI)
    val topicImageShow
        get() = when (topicImageStrategy) {
            ImageStrategy.ALWAYS -> true
            ImageStrategy.WIFI -> App.INSTANCE.applicationContext.isWifiConnected()
            ImageStrategy.NEVER -> false
        }

    val contentImageShow
        get() = when (contentImageStrategy) {
            ImageStrategy.ALWAYS -> true
            ImageStrategy.WIFI -> App.INSTANCE.applicationContext.isWifiConnected()
            ImageStrategy.NEVER -> false
        }

    var imageCacheSizeMB: Int by MMKVDelegate("ImageCacheSizeMB", 400)

    var emojiCacheSizeMB: Int by MMKVDelegate("EmojiCacheSizeMB", 100)

    var autoReadMessage: Boolean by MMKVDelegate("AutoReadMessage", false)
}
