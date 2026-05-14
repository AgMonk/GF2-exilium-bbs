package kot.gin.gf2exiliumbbs.datasource

import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.base.DataSource
import kot.gin.gf2exiliumbbs.datasource.base.LoadResult
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.strategy.StrategyGroup
import kotlinx.coroutines.CoroutineScope

class StrategyGroupDataSource(scope: CoroutineScope) : DataSource<Nothing?, List<StrategyGroup>>(scope) {
    override suspend fun load(param: Nothing?): LoadResult<Nothing?, List<StrategyGroup>?> {
        try {
            return LoadResult.Success(null, Repo.anon().strategyApi.strategyList().awaitSuspend())
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("获取攻略分组失败: ${e.code} , ${e.message}")
            }
            dLog("获取攻略分组失败: ${e.message}")
            return LoadResult.Error(e)
        }
    }
}
