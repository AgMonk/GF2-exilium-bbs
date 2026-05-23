package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.strategy.TopicStrategy

/**
 * 攻略主题分页查询数据源
 * @property classifyId 攻略子组ID
 */
class StrategyPagingSource(
    val classifyId: Int
) : PagingSource<Int, TopicStrategy>() {
    override fun getRefreshKey(state: PagingState<Int, TopicStrategy>) = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TopicStrategy> {
        try {
            val page = params.key ?: 1
            val size = 10
            dLog("查询攻略主题列表, classifyId: $classifyId, page: $page")

            val result = Repo.get().strategyApi.strategy(
                classifyId = classifyId,
                page = page,
                size = size
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询攻略主题失败: 响应为空")
            val total = result.total
            val totalPage = total / size + if (total % size > 0) 1 else 0

            return LoadResult.Page(
                data = result.list ?: emptyList(),
                prevKey = null,
                nextKey = if (page < totalPage) page + 1 else null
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