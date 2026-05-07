package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.interceptor.GF2LogInterceptor
import kot.gin.retrofit.gitee.repository.GiteeApiRepository
import kot.gin.retrofit.gitee.response.RepoRelease

class ReleasePagingSource : PagingSource<Int, RepoRelease>() {
    override fun getRefreshKey(state: PagingState<Int, RepoRelease>) = null
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, RepoRelease> {
        val page = params.key ?: 1
        try {
            dLog("查询发行版列表...")
            val res = fetch(1).awaitSuspends() ?: throw RuntimeException("响应为空")
            return LoadResult.Page(
                data = res,
                prevKey = null,
                nextKey = if (res.size < 10) null else page + 1,
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }

    companion object {
        fun fetch(page: Int) = GiteeApiRepository(logInterceptor = GF2LogInterceptor()).releaseApi.list(
            "AgMonk",
//            "GF2GameCommunity",
            "GF2-exilium-bbs",
            page = page,
            size = 10,
        )
    }

}