package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.datasource.CategoryDataSource
import kot.gin.gf2exiliumbbs.datasource.ToppedTopicDataSource
import kot.gin.gf2exiliumbbs.paging.source.TopicListPagingSource
import kot.gin.retrofit.enums.TopicSortType

class CategoryViewModel(val categoryId: Int) : ViewModel() {
    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 2, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )
    val toppedTopicDataSource = ToppedTopicDataSource(viewModelScope, categoryId)
    val categoryDataSource = CategoryDataSource(viewModelScope)

    // todo 从配置选项中加载默认值
    val sortType = MutableLiveData(TopicSortType.DEFAULT)
    val categoryPagingSource = sortType.map { type ->
        TopicListPagingSource(categoryId, type)
    }
    val categoryFlow = categoryPagingSource.map {
        Pager(pagingConfig) { it }.flow.cachedIn(viewModelScope)
    }
}