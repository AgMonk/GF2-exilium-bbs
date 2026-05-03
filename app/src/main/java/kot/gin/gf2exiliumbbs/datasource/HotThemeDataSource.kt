package kot.gin.gf2exiliumbbs.datasource

import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.base.DataSource
import kot.gin.gf2exiliumbbs.datasource.base.LoadResult
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.theme.ThemeInfo
import kotlinx.coroutines.CoroutineScope

class HotThemeDataSource(scope: CoroutineScope) : DataSource<Nothing?, List<ThemeInfo>>(scope) {
    override suspend fun load(param: Nothing?): LoadResult<Nothing?, List<ThemeInfo>?> {
        try {
            return LoadResult.Success(null, Repo.anon().themeApi.hotTheme().awaitSuspend()?.themeList)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("获取轮播图失败: ${e.code} , ${e.message}")
            }
            dLog("轮播图加载失败: ${e.message}")
            return LoadResult.Error(e)
        }
    }
}