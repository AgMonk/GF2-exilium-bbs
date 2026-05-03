package kot.gin.gf2exiliumbbs.datasource

import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.base.DataSource
import kot.gin.gf2exiliumbbs.datasource.base.LoadResult
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.topic.TopicTopped
import kotlinx.coroutines.CoroutineScope

class ToppedTopicDataSource(scope: CoroutineScope, categoryId: Int) : DataSource<Int, List<TopicTopped>>(scope, categoryId) {
    override suspend fun load(param: Int?): LoadResult<Int, List<TopicTopped>?> {
        val id = param ?: return LoadResult.Error(GF2Exception(-1, "版面ID不能为空"))
        try {
            return LoadResult.Success(id, Repo.anon().topicApi.top(id).awaitSuspend())
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("置顶帖加载失败: ${e.code} , ${e.message}")
            }
            dLog("置顶帖加载失败: ${e.message}")
            return LoadResult.Error(e)
        }
    }
}