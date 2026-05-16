package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.game.GameDataPrivacy

/**
 * 游戏数据隐私设置分页数据源
 * 注意：游戏数据隐私不分页，这里使用 PagingSource 仅为了统一数据加载状态管理
 */
class GameDataPrivacyPagingSource : PagingSource<Int, GameDataPrivacy>() {

    override fun getRefreshKey(state: PagingState<Int, GameDataPrivacy>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, GameDataPrivacy> {
        val page = params.key ?: 1

        try {
            dLog("查询游戏数据隐私设置, 页码: $page")

            // 游戏数据隐私不分页，只在第一页加载全部数据
            if (page > 1) {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = null,
                    nextKey = null
                )
            }

            val result = Repo.get().gameDataApi.gameInfo().awaitSuspend()
            val userInfo = result?.userInfo ?: throw Exception("游戏数据用户信息为空")
            val privacyList = userInfo.privacyList

            dLog("游戏数据隐私设置查询成功，共${privacyList.size}项")

            return LoadResult.Page(
                data = privacyList,
                prevKey = null,
                nextKey = null
            )
        } catch (e: Exception) {
            dLog("游戏数据隐私设置查询失败: ${e.message}")
            e.printStackTrace()
            return LoadResult.Error(e)
        }
    }
}
