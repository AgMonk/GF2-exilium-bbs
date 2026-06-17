package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.parameter.search.SearchParam
import kot.gin.retrofit.response.search.TopicSearch

/**
 * 搜索主题分页数据源
 */
class SearchTopicPagingSource(
    private val keyword: String,
    private val categoryId: Int = 0,
    private val sortType: TopicSortType = TopicSortType.DEFAULT,
) : PagingSource<Int, TopicSearch>() {

    override fun getRefreshKey(state: PagingState<Int, TopicSearch>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TopicSearch> {
        val page = params.key ?: 1

        try {
            dLog("搜索主题, 关键词: $keyword, 分类: $categoryId, 排序: $sortType, 页码: $page")

            if (keyword.isBlank()) {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = null,
                    nextKey = null
                )
            }

            // 调用搜索API
            val form = SearchParam.Topic(
                content = keyword,
                categoryId = categoryId,
                sortType = sortType,
                page = page,
                size = 20
            )
            val result = Repo.get().searchApi.searchTopic(form).awaitSuspend()
            val topicList = result?.list ?: emptyList()

            dLog("搜索主题成功, 共${topicList.size}条结果")

            return LoadResult.Page(
                data = topicList,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (topicList.size >= form.pageSize) page + 1 else null
            )
        } catch (e: Exception) {
            dLog("搜索主题失败: ${e.message}")
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }
}