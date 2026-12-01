package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.task.SignInHistoryForm
import kot.gin.retrofit.response.task.SignInHistory

/**
 * 签到领取记录分页查询数据源 (游标分页: 以记录id作为下一页游标)
 */
class SignInHistoryPagingSource : PagingSource<Long, SignInHistory.Item>() {

    override fun getRefreshKey(state: PagingState<Long, SignInHistory.Item>) = null

    override suspend fun load(params: LoadParams<Long>): LoadResult<Long, SignInHistory.Item> {
        try {
            val lastId = params.key ?: 0L

            dLog("查询签到领取记录, lastId: $lastId, pageSize: ${params.loadSize}")

            val res = Repo.get().taskApi.signInHistory(
                SignInHistoryForm(lastId = lastId, pageSize = params.loadSize)
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询签到领取记录失败: 响应为空")

            val list = res.list ?: emptyList()

            dLog("签到领取记录: 本页${list.size}条, nextPage = ${res.nextPage}, nextId = ${res.nextId}")

            return LoadResult.Page(
                data = list,
                prevKey = null,
                nextKey = if (res.nextPage) res.nextId else null,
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
