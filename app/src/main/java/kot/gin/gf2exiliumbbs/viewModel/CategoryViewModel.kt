package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.datasource.CategoryDataSource
import kot.gin.gf2exiliumbbs.datasource.PublishCategoryDataSource
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.paging.source.CategoryPagingSource
import kot.gin.retrofit.enums.TopicSortType

class CategoryViewModel(val categoryId: Int) : ViewModel() {
    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 4, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )
    val categoryDataSource = CategoryDataSource(viewModelScope)
    val publishCategoryDataSource = PublishCategoryDataSource(viewModelScope)
    val sortType = MutableLiveData<TopicSortType>()

    init {
        dLog("ViewModel 初始化")
        sortType.postValue(MMKVPreference.topicSortType)
    }

    val categoryFlow = sortType.map { type ->
        Pager(pagingConfig) { CategoryPagingSource(categoryId, type) }.flow.cachedIn(viewModelScope)
    }
}