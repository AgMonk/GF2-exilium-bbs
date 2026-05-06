package kot.gin.gf2exiliumbbs.mmkv

import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.commentSortType
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference.topicSortType
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.enums.TopicSortType

/**
 * 使用MMKV管理的偏好设置
 * @property topicSortType 版面主题默认的排序方式
 * @property commentSortType 主题内回复默认的排序方式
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


}