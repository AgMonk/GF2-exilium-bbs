package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.paging.source.SearchTopicPagingSource
import kot.gin.gf2exiliumbbs.paging.source.SearchUserPagingSource

/**
 * 搜索ViewModel
 * 负责管理搜索主题和搜索用户的功能
 */
class SearchViewModel : ViewModel() {
    private val TAG = SearchViewModel::class.simpleName

    private val config = PagingConfig(pageSize = 20, enablePlaceholders = false)

    /**
     * 当前搜索关键词
     */
    val keyword = MutableLiveData("")

    val searchTopicFlow = keyword.map {
        Pager(
            config = config,
            pagingSourceFactory = { SearchTopicPagingSource(it) }
        ).flow.cachedIn(viewModelScope)
    }

    val searchUserFlow = keyword.map {
        Pager(
            config = config,
            pagingSourceFactory = { SearchUserPagingSource(it) }
        ).flow.cachedIn(viewModelScope)
    }

    init {
        dLog("SearchViewModel 初始化", TAG)
    }
}
