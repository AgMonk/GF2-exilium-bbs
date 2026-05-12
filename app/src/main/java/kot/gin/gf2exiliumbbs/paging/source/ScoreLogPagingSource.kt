package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.task.ScoreLog

/**
 * 积分历史分页查询数据源
 */
class ScoreLogPagingSource : PagingSource<Int, ScoreLog>() {

    override fun getRefreshKey(state: PagingState<Int, ScoreLog>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ScoreLog> {
        val page = params.key ?: 1

        try {
            dLog("查询积分历史, 页码: $page")

            val size = 20
            val result = Repo.get().taskApi.scoreLog(page = page, size).awaitSuspend()
                ?: throw GF2Exception(-1, "查询积分历史失败: 响应为空")

            val scoreLogs = result.list ?: emptyList()

            dLog("积分历史查询成功, 当前页: $page, 数量: ${scoreLogs.size}")

            return LoadResult.Page(
                data = scoreLogs,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (scoreLogs.size < size) null else page + 1
            )
        } catch (e: Exception) {
            dLog("积分历史查询失败: ${e.message}")
            if (e is GF2Exception) {
                toast(e.message ?: "")
            }
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }
}
