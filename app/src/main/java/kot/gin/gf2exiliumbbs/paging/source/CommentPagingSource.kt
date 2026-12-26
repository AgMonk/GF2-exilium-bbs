package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.comment.CommentFloorForm
import kot.gin.retrofit.response.comment.CommentInfo

class CommentPagingSource(
    val topicId: Int, val commentId: Int
) : PagingSource<Int, CommentInfo>() {
    override fun getRefreshKey(state: PagingState<Int, CommentInfo>) = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CommentInfo> {
        val result = mutableListOf<CommentInfo>()
        try {
            dLog("查询单个楼层...tid: $topicId, commentId: $commentId")

            val res = Repo.get().commentApi.floorInfo(CommentFloorForm(topicId, commentId)).awaitSuspend()
                ?: throw GF2Exception(-1, "回复列表为空")

            result.add(res)
            result.addAll(res.commentReply)
            res.commentReply = listOf()
            res.replyNum = "0"

            return LoadResult.Page(
                data = result,
                prevKey = null,
                nextKey = null,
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