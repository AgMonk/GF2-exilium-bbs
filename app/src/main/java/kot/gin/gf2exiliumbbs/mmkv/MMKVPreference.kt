package kot.gin.gf2exiliumbbs.mmkv

import com.tencent.mmkv.MMKV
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

    /** 启动时检查新版本（默认开启）。 */
    var checkReleaseOnStartup: Boolean
        get() = if (MMKV.defaultMMKV().containsKey("CheckReleaseOnStartup")) {
            MMKV.defaultMMKV().decodeBool("CheckReleaseOnStartup", true)
        } else {
            true
        }
        set(value) {
            MMKV.defaultMMKV().encode("CheckReleaseOnStartup", value)
        }

    /** 上次冷启动静默检查版本更新的时间戳（毫秒）。 */
    var lastReleaseCheckAt: Long by MMKVDelegate("LastReleaseCheckAt", 0L)

    /** 版本更新缓存：最近最多 5 个正式版的 GitHub Release JSON。 */
    var releaseStableCacheJson: String by MMKVDelegate("ReleaseStableCacheJson", "")

    /** 版本更新缓存：最近最多 5 个开发版的 GitHub Release JSON。 */
    var releaseDevCacheJson: String by MMKVDelegate("ReleaseDevCacheJson", "")

    /** 版本更新缓存更新时间戳（毫秒）。 */
    var releaseCacheUpdatedAt: Long by MMKVDelegate("ReleaseCacheUpdatedAt", 0L)
}
