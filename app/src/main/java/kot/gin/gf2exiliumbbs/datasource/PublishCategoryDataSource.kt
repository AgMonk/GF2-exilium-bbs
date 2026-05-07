package kot.gin.gf2exiliumbbs.datasource

import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.base.DataSource
import kot.gin.gf2exiliumbbs.datasource.base.LoadResult
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.index.TopicCategory
import kotlinx.coroutines.CoroutineScope

/**
 * 查询可发布主题的版面
 */
class PublishCategoryDataSource(scope: CoroutineScope) : DataSource<Nothing?, List<TopicCategory>>(scope) {
    override suspend fun load(param: Nothing?): LoadResult<Nothing?, List<TopicCategory>?> {
        try {
            return LoadResult.Success(null, Repo.anon().publishApi.publishCategory().awaitSuspend()?.list)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("获取可发布主题的版面: ${e.code} , ${e.message}")
            }
            dLog("可发布主题的版面加载失败: ${e.message}")
            return LoadResult.Error(e)
        }
    }
}