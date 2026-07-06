package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2PublishCategory
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicCategory
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.CategoryPagingSource
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.response.index.TopicCategory
import kotlinx.coroutines.flow.Flow

class CategoryViewModel(
    val categoryId: Int = 0,

    ) : ViewModel() {
    // 版面分类列表数据（用于显示所有版面分类）
    val categoryList: LiveData<List<GF2TopicCategory>> = App.INSTANCE.database.gf2TopicCategoryDao().listLiveData()

    // 可发布版面分类列表数据
    val publishCategoryList: LiveData<List<GF2PublishCategory>> = App.INSTANCE.database.gf2PublishCategoryDao().listLiveData()

    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 4, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )
    val sortType = MutableLiveData<TopicSortType>()
    val categorySubId = MutableLiveData(1)

    init {
        dLog("ViewModel 初始化")
        sortType.postValue(MMKVPreference.topicSortType)
    }

    val categoryFlow = MediatorLiveData<Flow<PagingData<CategoryPagingSource.Wrapper>>>().apply {
        fun rebuild() {
            val type = sortType.value ?: MMKVPreference.topicSortType
            val subId = categorySubId.value
            dLog("重建Pager: categoryId=$categoryId, sortType=$type, categorySubId=$subId")
            value = Pager(pagingConfig) { CategoryPagingSource(categoryId, type, subId) }.flow.cachedIn(viewModelScope)
        }
        addSource(sortType) { rebuild() }
        addSource(categorySubId) { rebuild() }
    }

    /**
     * 从网络获取版面分类列表
     */
    companion object {
        suspend fun fetchCategories(): List<TopicCategory>? {
            return Repo.get().indexApi.categoryList().awaitSuspend()?.list
        }

        /**
         * 从网络获取可发布版面列表
         */
        suspend fun fetchPublishCategories(): List<TopicCategory>? {
            return Repo.Companion.get().publishApi.publishCategory().awaitSuspend()?.list
        }

        /**
         * 从网络获取并更新版面数据库
         */
        suspend fun fetchFromNetworkAndUpdateDatabase() {
            try {
                val categories = fetchCategories()
                if (categories.isNullOrEmpty()) {
                    dLog("未获取到版面列表...")
                    return
                }

                // 转换为实体
                val entities = categories.map { GF2TopicCategory(it) }
                val dao = App.INSTANCE.database.gf2TopicCategoryDao()

                // 清空全表
                dao.clearAll()
                dLog("已清空版面数据库")

                // 插入新数据
                dao.insertOrUpdateAll(entities)
                dLog("已插入 ${entities.size} 个版面分类到数据库")
            } catch (e: Exception) {
                toast("刷新版面失败: ${e.message}")
            }
        }

        /**
         * 从网络获取并更新可发布版面数据库
         */
        suspend fun fetchPublishCategoriesFromNetworkAndUpdateDatabase() {
            try {
                val categories = fetchPublishCategories()
                if (categories.isNullOrEmpty()) {
                    dLog("未获取到可发布版面列表...")
                    return
                }

                // 转换为实体
                val entities = categories.map { GF2PublishCategory(it) }
                val dao = App.INSTANCE.database.gf2PublishCategoryDao()

                // 清空全表
                dao.clearAll()
                dLog("已清空可发布版面数据库")

                // 插入新数据
                dao.insertOrUpdateAll(entities)
                dLog("已插入 ${entities.size} 个可发布版面到数据库")
            } catch (e: Exception) {
                toast("刷新可发布版面失败: ${e.message}")
            }
        }
    }
}