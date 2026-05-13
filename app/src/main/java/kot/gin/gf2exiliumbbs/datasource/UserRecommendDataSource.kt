package kot.gin.gf2exiliumbbs.datasource

import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.base.DataSource
import kot.gin.gf2exiliumbbs.datasource.base.LoadResult
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.user.UserRecommend
import kotlinx.coroutines.CoroutineScope

class UserRecommendDataSource(scope: CoroutineScope) : DataSource<Nothing?, List<UserRecommend>>(scope) {
    override suspend fun load(param: Nothing?): LoadResult<Nothing?, List<UserRecommend>?> {
        try {
            return LoadResult.Success(null, Repo.get().userApi.recommend().awaitSuspend())
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("获取推荐用户失败: ${e.code} , ${e.message}")
            }
            dLog("推荐用户加载失败: ${e.message}")
            return LoadResult.Error(e)
        }
    }
}
