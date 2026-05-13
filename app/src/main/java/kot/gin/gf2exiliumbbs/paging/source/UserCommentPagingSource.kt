package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.comment.UserCommentForm
import kot.gin.retrofit.response.comment.UserComment

/**
 * 用户发布评论分页查询数据源
 * @property userId 用户ID
 */
class UserCommentPagingSource(
    val userId: Int
) : PagingSource<UserCommentPagingSource.Key, UserComment>() {

    override fun getRefreshKey(state: PagingState<Key, UserComment>) = null

    override suspend fun load(params: LoadParams<Key>): LoadResult<Key, UserComment> {
        try {
            val key = params.key ?: Key()
            val result = mutableListOf<UserComment>()

            dLog("查询用户发布评论, userId: $userId, lastTid: ${key.lastTid}, createTime: ${key.createTime}")

            val api = Repo.get().commentApi
            val res = api.userComments(
                UserCommentForm(
                    userId = userId,
                    lastTid = key.lastTid,
                    createTime = key.createTime,
                )
            ).awaitSuspend() ?: throw GF2Exception(-1, "查询用户评论失败: 响应为空")

            res.list.forEach { result.add(it) }

            dLog("nextPage = ${res.nextPage}, lastTid = ${res.lastTid}, createTime = ${res.createTime}")

            return LoadResult.Page(
                data = result,
                prevKey = null,
                nextKey = if (res.nextPage) Key(
                    lastTid = res.lastTid,
                    createTime = res.createTime,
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
        val lastTid: Int = 0,
        val createTime: Long = 0
    )
}
