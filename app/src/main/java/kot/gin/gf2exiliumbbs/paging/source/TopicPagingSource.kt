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
) : PagingSource<TopicPagingSource.Key, TopicPagingSource.Wrapper>() {
    override fun getRefreshKey(state: PagingState<Key, Wrapper>) = null

    override suspend fun load(params: LoadParams<Key>): LoadResult<Key, Wrapper> {
        val key = params.key ?: Key()
        val result = mutableListOf<Wrapper>()

        val repo = Repo.get()

        try {
            if (key.lastId == 0) {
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
            dLog("查询回复列表... topicId: $topicId, sort: $sortType, lastId: ${key.lastId}, hotValue: ${key.hotValue}")

            val res = repo.commentApi.list(
                CommentListForm(
                    topicId = topicId,
                    sort = sortType,
                    lastId = key.lastId,
                    hotValue = key.hotValue,
                    onlyAuthor = onlyAuthor,
                )
            ).awaitSuspend() ?: throw GF2Exception(-1, "回复列表为空")
            res.list.forEach { result.add(Wrapper(it)) }
            dLog("nextPage = ${res.nextPage}, key = $key")
            return LoadResult.Page(
                data = result,
                prevKey = null,
                nextKey = if (res.nextPage) Key(
                    lastId = res.lastId,
                    hotValue = res.hotValue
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
        val lastId: Int = 0,
        val hotValue: Int = 0,
    )

    data class Wrapper(
        val comment: CommentInfo? = null,
        val detail: TopicDetail? = null,
    )
}