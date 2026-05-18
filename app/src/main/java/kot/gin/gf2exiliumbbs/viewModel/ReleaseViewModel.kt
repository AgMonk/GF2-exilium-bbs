package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.database.entity.GF2AppRelease
import kot.gin.gf2exiliumbbs.network.interceptor.GF2LogInterceptor
import kot.gin.retrofit.gitee.repository.GiteeApiRepository
import kotlinx.coroutines.launch

class ReleaseViewModel : ViewModel() {
    // 直接持有全表LiveData
    val releaseList: LiveData<List<GF2AppRelease>> = App.INSTANCE.database.gf2AppReleaseDao().listLiveData()

    init {
        dLog("ReleaseViewModel 初始化")
    }

    /**
     * 刷新数据（从网络获取并更新数据库）
     */
    fun refresh() {
        viewModelScope.launch {
            try {
                dLog("开始刷新版本发布信息...")
                fetchFromNetworkAndUpdateDatabase()
            } catch (e: Exception) {
                dLog("刷新版本发布信息失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    /**
     * 从网络获取数据并更新数据库
     */
    private suspend fun fetchFromNetworkAndUpdateDatabase() {
        try {
            val releases = fetchReleases()
            if (releases.isNullOrEmpty()) {
                dLog("未获取到版本列表...")
                return
            }

            // 转换为实体
            val entities = releases.map { GF2AppRelease(it) }
            val dao = App.INSTANCE.database.gf2AppReleaseDao()

            // 清空全表
            dao.clearAll()
            dLog("已清空数据库")

            // 插入新数据
            dao.insertOrUpdateAll(entities)
            dLog("已插入 ${entities.size} 个版本信息到数据库")
        } catch (e: Exception) {
            dLog("获取版本信息失败: ${e.message}")
            e.printStackTrace()
        }
    }

    companion object {
        /**
         * 从网络获取版本列表（静态方法）
         */
        suspend fun fetchReleases(): List<kot.gin.retrofit.gitee.response.RepoRelease>? {
            return GiteeApiRepository(logInterceptor = GF2LogInterceptor()).releaseApi.list(
                "AgMonk",
                "GF2-exilium-bbs",
                page = 1,
                size = 10,
            ).awaitSuspends()
        }
    }
}