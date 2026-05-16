package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.config.PrivacyProperty

/**
 * 用户隐私设置分页数据源
 * 注意：隐私设置数据不分页，这里使用 PagingSource 仅为了统一数据加载状态管理
 */
class UserPrivacyPagingSource : PagingSource<Int, PrivacyProperty>() {

    override fun getRefreshKey(state: PagingState<Int, PrivacyProperty>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PrivacyProperty> {
        val page = params.key ?: 1

        try {
            dLog("查询用户隐私设置, 页码: $page")

            // 隐私设置不分页，只在第一页加载全部数据
            if (page > 1) {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = null,
                    nextKey = null
                )
            }

            val result = Repo.get().configApi.privacy().awaitSuspend()
            val privacyList = result?.privacy ?: emptyList()

            dLog("用户隐私设置查询成功，共${privacyList.size}项")

            return LoadResult.Page(
                data = privacyList,
                prevKey = null,
                nextKey = null
            )
        } catch (e: Exception) {
            dLog("用户隐私设置查询失败: ${e.message}")
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }
}
