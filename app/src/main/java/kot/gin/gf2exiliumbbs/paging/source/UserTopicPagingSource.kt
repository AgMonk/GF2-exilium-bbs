package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.topic.TopicInfo

/**
 * 用户发布主题分页查询数据源
 * @property userId 用户ID
 */
class UserTopicPagingSource(
    val userId: Int
) : PagingSource<UserTopicPagingSource.Key, TopicInfo>() {

    override fun getRefreshKey(state: PagingState<Key, TopicInfo>) = null

    override suspend fun load(params: LoadParams<Key>): LoadResult<Key, TopicInfo> {
        try {
            val key = params.key ?: Key()
            val result = mutableListOf<TopicInfo>()

            dLog("查询用户发布主题, userId: $userId, lastTid: ${key.lastTid}, pubTime: ${key.pubTime}")

            val api = Repo.get().topicApi
            val res = api.listByUser(
                userId = userId,
                lastTid = key.lastTid,
                pubTime = key.pubTime,
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询用户主题失败: 响应为空")

            res.list.forEach { result.add(it) }

            dLog("nextPage = ${res.nextPage}, lastTid = ${res.lastTid}, pubTime = ${res.pubTime}")

            return LoadResult.Page(
                data = result,
                prevKey = null,
                nextKey = if (res.nextPage) Key(
                    lastTid = res.lastTid,
                    pubTime = res.pubTime,
                ) else null,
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
        val lastTid: Long = 0,
        val pubTime: Long = 0,
    )
}
