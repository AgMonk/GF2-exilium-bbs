package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.search.SearchParam
import kot.gin.retrofit.response.search.UserInfoSearch

/**
 * 搜索用户分页数据源
 */
class SearchUserPagingSource(
    private val keyword: String
) : PagingSource<Int, UserInfoSearch>() {

    override fun getRefreshKey(state: PagingState<Int, UserInfoSearch>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, UserInfoSearch> {
        val page = params.key ?: 1

        try {
            dLog("搜索用户, 关键词: $keyword, 页码: $page")

            if (keyword.isBlank()) {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = null,
                    nextKey = null
                )
            }

            // 调用搜索API
            val form = SearchParam.user(content = keyword, page = page, size = 20)
            val result = Repo.get().searchApi.searchUser(form).awaitSuspend()
            val userList = result?.list ?: emptyList()

            dLog("搜索用户成功, 共${userList.size}条结果")

            return LoadResult.Page(
                data = userList,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (userList.size >= form.pageSize) page + 1 else null
            )
        } catch (e: Exception) {
            dLog("搜索用户失败: ${e.message}")
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }
}
