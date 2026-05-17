package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.user.UserFollowed

/**
 * 用户关注列表分页查询数据源
 * @property userId 用户ID
 */
class UserFollowPagingSource(
    val userId: Int
) : PagingSource<Int, UserFollowed>() {

    override fun getRefreshKey(state: PagingState<Int, UserFollowed>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, UserFollowed> {
        try {
            val page = params.key ?: 1
            val result = mutableListOf<UserFollowed>()

            dLog("查询用户关注列表, userId: $userId, pageNum: $page")

            val api = Repo.get().userApi
            val size = 10
            val res = api.follows(
                uid = userId,
                page = page,
                size = size,
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询用户关注失败: 响应为空")

            res.list?.forEach { result.add(it) }
            val total = res.total

            dLog("查询用户关注成功, 获得${result.size}条结果, 共计 $total 条结果")

            return LoadResult.Page(
                data = result,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page * size < total) page + 1 else null,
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
