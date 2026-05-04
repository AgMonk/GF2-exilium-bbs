package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.topic.TopicInfo

class TopicListPagingSource(
    val categoryId: Int,
    val sortType: TopicSortType
) : PagingSource<TopicListPagingSource.Key, TopicInfo>() {
    override fun getRefreshKey(state: PagingState<Key, TopicInfo>) = null
    suspend fun api() = Repo.get().topicApi

    override suspend fun load(params: LoadParams<Key>): LoadResult<Key, TopicInfo> {
        return try {
            // params.key：当前页码，首次加载为 null
            val key = params.key ?: Key()
            // 发起网络请求
            val res = api().listByCategory(
                categoryId = categoryId,
                sortType = sortType,
                lastTid = key.lastTid,
                pubTime = key.pubTime,
                replyTime = key.replyTime,
                hotValue = key.hotValue,
            ).awaitSuspend()
            if (res == null) {
                dLog("categoryId = $categoryId, 响应为空")
                LoadResult.Error(GF2Exception(-1, "响应为空"))
            } else {
                dLog("categoryId = $categoryId, total: ${res.total}", "TopicListPagingSource")
                // 返回加载结果
                LoadResult.Page(
                    data = res.list, // 当前页数据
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
            e.printStackTrace()
            LoadResult.Error(e)
        }
    }


    data class Key(
        val lastTid: Long = 0,
        val pubTime: Long = 0,
        val replyTime: Long = 0,
        val hotValue: Long = 0,
    )
}