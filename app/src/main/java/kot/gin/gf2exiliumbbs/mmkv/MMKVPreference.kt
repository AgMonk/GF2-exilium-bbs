package kot.gin.gf2exiliumbbs.mmkv

import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.enums.ImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.commentSortType
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.contentImageShow
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.contentImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.contentImageThumbnailStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicImageShow
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicImageStrategy
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicImageThumbnailStrategy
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
 * @property topicImageThumbnailStrategy 镇楼图缩略图策略
 * @property contentImageThumbnailStrategy 正文图缩略图策略
 */
object MMKVPreference {
    var topicSortType: TopicSortType by MMKVDelegate("TopicSortType", TopicSortType.DEFAULT)
    var commentSortType: CommentSortType by MMKVDelegate("CommentSortType", CommentSortType.DEFAULT)
    var topicImageStrategy: ImageStrategy by MMKVDelegate("topicImageStrategy", ImageStrategy.WIFI)
    var contentImageStrategy: ImageStrategy by MMKVDelegate("contentImageStrategy", ImageStrategy.WIFI)
    var topicImageThumbnailStrategy: ImageStrategy by MMKVDelegate("topicImageThumbnailStrategy", ImageStrategy.WIFI)
    var contentImageThumbnailStrategy: ImageStrategy by MMKVDelegate("contentImageThumbnailStrategy", ImageStrategy.WIFI)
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

    /**
     * 镇楼图是否使用缩略图
     * ALWAYS: 总是使用缩略图
     * WIFI: WiFi下使用原图（返回false），移动网络下使用缩略图（返回true）
     * NEVER: 总是使用原图（返回false）
     */
    val topicImageUseThumbnail
        get() = when (topicImageThumbnailStrategy) {
            ImageStrategy.ALWAYS -> true
            ImageStrategy.WIFI -> !App.INSTANCE.applicationContext.isWifiConnected()
            ImageStrategy.NEVER -> false
        }

    /**
     * 正文图是否使用缩略图
     * ALWAYS: 总是使用缩略图
     * WIFI: WiFi下使用原图（返回false），移动网络下使用缩略图（返回true）
     * NEVER: 总是使用原图（返回false）
     */
    val contentImageUseThumbnail
        get() = when (contentImageThumbnailStrategy) {
            ImageStrategy.ALWAYS -> true
            ImageStrategy.WIFI -> !App.INSTANCE.applicationContext.isWifiConnected()
            ImageStrategy.NEVER -> false
        }

    /**
     * 图片缓存大小（MB）
     */
    var imageCacheSizeMB: Int by MMKVDelegate("ImageCacheSizeMB", 400)

    /**
     * 表情包缓存大小（MB）
     */
    var emojiCacheSizeMB: Int by MMKVDelegate("EmojiCacheSizeMB", 100)

    /** 提醒消息：自动已读 */
    var autoReadMessage: Boolean by MMKVDelegate("AutoReadMessage", false)
}