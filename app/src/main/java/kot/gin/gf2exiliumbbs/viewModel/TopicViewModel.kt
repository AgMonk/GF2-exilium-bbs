package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.paging.source.TopicPagingSource
import kot.gin.retrofit.enums.CommentSortType

class TopicViewModel(val topicId: Int, val onlyAuthor: Boolean = false) : ViewModel() {

    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 4, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )
    val sortType = MutableLiveData<CommentSortType>()

    init {
        dLog("ViewModel 初始化")
        sortType.postValue(MMKVPreference.commentSortType)
    }

    val topicFlow = sortType.map { type ->
        Pager(pagingConfig) { TopicPagingSource(topicId, type, onlyAuthor) }.flow.cachedIn(viewModelScope)
    }
}