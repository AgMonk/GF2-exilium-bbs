package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.paging.source.SearchThemePagingSource
import kot.gin.gf2exiliumbbs.paging.source.SearchTopicPagingSource
import kot.gin.gf2exiliumbbs.paging.source.SearchUserPagingSource
import kot.gin.retrofit.enums.TopicSortType

/**
 * 搜索ViewModel
 * 负责管理搜索主题和搜索用户的功能
 */
class SearchViewModel : ViewModel() {

    private val config = PagingConfig(pageSize = 20, enablePlaceholders = false)

    /**
     * 当前搜索关键词
     */
    val keyword = MutableLiveData("")

    /**
     * 当前选中的分类ID，0表示综合
     */
    private val _categoryId = MutableLiveData(0)
    val categoryId: LiveData<Int> = _categoryId

    /**
     * 当前排序方式
     */
    private val _sortType = MutableLiveData(MMKVPreference.topicSortType)
    val sortType: LiveData<TopicSortType> = _sortType

    fun setCategoryId(id: Int) {
        _categoryId.value = id
    }

    fun setSortType(type: TopicSortType) {
        _sortType.value = type
    }

    /**
     * 合并 keyword、categoryId、sortType 三个状态，
     * 任一变化时重新创建搜索流
     */
    private val topicSearchTrigger = MediatorLiveData<TopicSearchConfig>().apply {
        addSource(keyword) { value = TopicSearchConfig(it, _categoryId.value ?: 0, _sortType.value ?: TopicSortType.DEFAULT) }
        addSource(_categoryId) { value = TopicSearchConfig(keyword.value ?: "", it, _sortType.value ?: TopicSortType.DEFAULT) }
        addSource(_sortType) { value = TopicSearchConfig(keyword.value ?: "", _categoryId.value ?: 0, it) }
    }

    val searchTopicFlow = topicSearchTrigger.map { config ->
        Pager(
            config = this@SearchViewModel.config,
            pagingSourceFactory = { SearchTopicPagingSource(config.keyword, config.categoryId, config.sortType) }
        ).flow.cachedIn(viewModelScope)
    }

    val searchUserFlow = keyword.map {
        Pager(
            config = config,
            pagingSourceFactory = { SearchUserPagingSource(it) }
        ).flow.cachedIn(viewModelScope)
    }

    val searchThemeFlow = keyword.map {
        Pager(
            config = config,
            pagingSourceFactory = { SearchThemePagingSource(it) }
        ).flow.cachedIn(viewModelScope)
    }

    init {
        dLog("SearchViewModel 初始化")
    }

    private data class TopicSearchConfig(
        val keyword: String,
        val categoryId: Int,
        val sortType: TopicSortType,
    )
}