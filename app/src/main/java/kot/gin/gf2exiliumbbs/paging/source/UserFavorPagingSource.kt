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
 * 用户收藏主题分页查询数据源
 * @property userId 用户ID
 */
class UserFavorPagingSource(
    val userId: Int
) : PagingSource<Int, TopicInfo>() {

    override fun getRefreshKey(state: PagingState<Int, TopicInfo>) = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TopicInfo> {
        try {
            val page = params.key ?: 1
            val result = mutableListOf<TopicInfo>()

            dLog("查询用户收藏主题, userId: $userId, pageNum: $page")

            val api = Repo.get().topicApi
            val size = 20
            val res = api.listUserFavor(
                userId = userId,
                pageNum = page,
                pageSize = size,
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询用户收藏失败: 响应为空")

            // PageData<T> 通常包含 list 字段（参考 TopicInfoPage）
            res.list?.forEach { result.add(it) }

            dLog("获取到 ${res.list?.size ?: 0} 条收藏记录, total: ${res.total}")

            return LoadResult.Page(
                data = result,
                prevKey = if (page > 1) page - 1 else null,
                nextKey = if (result.size < size) null else page + 1,
            )
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast(e.message ?: "")
            }
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }

}
