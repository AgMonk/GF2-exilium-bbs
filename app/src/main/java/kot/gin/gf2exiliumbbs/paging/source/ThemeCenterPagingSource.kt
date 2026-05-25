package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.base.PageParam
import kot.gin.retrofit.response.theme.ThemeDetail

/**
 * 话题中心分页查询数据源
 */
class ThemeCenterPagingSource : PagingSource<Int, ThemeDetail>() {
    override fun getRefreshKey(state: PagingState<Int, ThemeDetail>) = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ThemeDetail> {
        try {
            // params.key：当前页码，首次加载为 null 时使用第1页
            val currentPage = params.key ?: 1
            val pageSize = params.loadSize.coerceAtMost(50) // 限制最大每页数量

            dLog("查询话题列表, page: $currentPage, size: $pageSize")

            val res = Repo.Companion.get().themeApi.themeList(
                PageParam(pageNum = currentPage, pageSize = pageSize)
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询话题列表失败: 响应为空")

            val themeList = res.themeList

            dLog("获取到 ${themeList.size} 条话题记录")

            return LoadResult.Page(
                data = themeList,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (themeList.isEmpty()) null else currentPage + 1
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
