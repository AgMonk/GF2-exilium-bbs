package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.comment.CommentListForm
import kot.gin.retrofit.response.comment.CommentInfo
import kot.gin.retrofit.response.topic.TopicDetail

class TopicPagingSource(
    val topicId: Int,
    val sortType: CommentSortType,
    val onlyAuthor: Boolean = false,
) : PagingSource<Int, TopicPagingSource.Wrapper>() {
    override fun getRefreshKey(state: PagingState<Int, Wrapper>) = 0

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Wrapper> {
        val lastId = params.key ?: 0
        val result = mutableListOf<Wrapper>()

        val repo = Repo.get()

        try {
            if (lastId == 0) {
                dLog("查询主楼详情...")
                result.add(
                    Wrapper(
                        detail = repo.topicApi.detail(topicId).awaitSuspend() ?: throw GF2Exception(
                            -1,
                            "主楼详情为空"
                        )
                    )
                )
            }
            dLog("查询回复列表...")

            val res = repo.commentApi.list(
                CommentListForm(
                    topicId = topicId,
                    sort = sortType,
                    lastId = lastId,
                    onlyAuthor = onlyAuthor,
                )
            ).awaitSuspend() ?: throw GF2Exception(-1, "回复列表为空")
            res.list.forEach { result.add(Wrapper(it)) }
            return LoadResult.Page(
                data = result,
                prevKey = null,
                nextKey = if (res.nextPage) res.lastId else null,
            )
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast(e.message ?: "")
            }
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }


    data class Wrapper(
        val comment: CommentInfo? = null,
        val detail: TopicDetail? = null,
    )
}