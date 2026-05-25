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

/**
 * 话题下主题分页查询数据源
 */
class ThemeTopicPagingSource(
    private val themeId: Int
) : PagingSource<ThemeTopicPagingSource.Key, TopicInfo>() {

    override fun getRefreshKey(state: PagingState<Key, TopicInfo>) = null

    override suspend fun load(params: LoadParams<Key>): LoadResult<Key, TopicInfo> {
        try {
            val key = params.key ?: Key()

            dLog("查询话题下主题列表, themeId: $themeId, replyTime: ${key.replyTime}, hotValue: ${key.hotValue}")

            val res = Repo.Companion.get().topicApi.listByTheme(
                themeId = themeId,
                sortType = TopicSortType.DEFAULT,
                replyTime = key.replyTime,
                hotValue = key.hotValue
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询话题下主题列表失败: 响应为空")

            val topicList = res.list

            dLog("获取到 ${topicList.size} 条主题记录")

            return LoadResult.Page(
                data = topicList,
                prevKey = null,
                nextKey = if (topicList.isEmpty()) null else Key(
                    replyTime = res.replyTime,
                    hotValue = res.hotValue
                )
            )
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast(e.message ?: "")
            }
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }

    data class Key(
        val replyTime: Long = 0,
        val hotValue: Long = 0
    )
}
