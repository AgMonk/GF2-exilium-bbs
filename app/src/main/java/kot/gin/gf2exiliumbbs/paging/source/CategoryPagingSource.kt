package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.topic.TopicInfo
import kot.gin.retrofit.response.topic.TopicTopped

/**
 * 版面主题分页查询数据源
 * @property categoryId 版面ID
 * @property sortType 排序类型
 */
class CategoryPagingSource(
    val categoryId: Int,
    val sortType: TopicSortType
) : PagingSource<CategoryPagingSource.Key, CategoryPagingSource.TopicWrapper>() {
    override fun getRefreshKey(state: PagingState<Key, TopicWrapper>) = null

    override suspend fun load(params: LoadParams<Key>): LoadResult<Key, TopicWrapper> {
        try {
            val key = params.key ?: Key()
            val result = mutableListOf<TopicWrapper>()
            val isFollow = categoryId == 100
            val api = Repo.get().topicApi

            // 查询置顶主题(不是关注查询
            if (!isFollow && params.key == null) {
                dLog("查询置顶主题, 版面: $categoryId")
                api.top(categoryId).awaitSuspend()
                    ?.forEach { result.add(TopicWrapper(topped = it)) }
            }

            if (isFollow) {
                dLog("查询关注主题")
                // 查询关注主题
                val res = api.listByFollow(key.lastTid, key.pubTime).awaitSuspend()
                    ?: throw GF2Exception(-1, "查询关注主题失败: 响应为空")
                res.list.forEach { result.add(TopicWrapper(it)) }
                return LoadResult.Page(
                    data = result,
                    prevKey = null,
                    nextKey = Key(
                        lastTid = res.lastTid,
                        pubTime = res.pubTime,
                    ),
                )
            } else {
                dLog("查询版面主题, 版面: $categoryId")
                // 查询其他版面主题
                val res = api.listByCategory(
                    categoryId = categoryId,
                    sortType = sortType,
                    lastTid = key.lastTid,
                    pubTime = key.pubTime,
                    replyTime = key.replyTime,
                    hotValue = key.hotValue,
                ).awaitSuspend() ?: throw GF2Exception(-1, "查询版面主题失败: 响应为空($categoryId)")
                res.list.forEach { result.add(TopicWrapper(it)) }

                return LoadResult.Page(
                    data = result,
                    prevKey = null,
                    nextKey = Key(
                        lastTid = res.lastTid,
                        pubTime = res.pubTime,
                        replyTime = res.replyTime,
                        hotValue = res.hotValue
                    )
                )
            }
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast(e.message ?: "")
            }
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }

    /**
     * 主题包装类
     * @property topped 置顶帖
     * @property topic 常规贴
     */
    data class TopicWrapper(
        val topic: TopicInfo? = null,
        val topped: TopicTopped? = null,
    )

    data class Key(
        val lastTid: Long = 0,
        val pubTime: Long = 0,
        val replyTime: Long = 0,
        val hotValue: Long = 0,
    )
}