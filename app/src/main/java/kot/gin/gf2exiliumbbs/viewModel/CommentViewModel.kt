package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.paging.source.CommentPagingSource

class CommentViewModel(val topicId: Int, val commentId: Int) : ViewModel() {
    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 4, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )

    init {
        dLog("ViewModel 初始化")
    }

    val commentFlow = Pager(pagingConfig) { CommentPagingSource(topicId, commentId) }.flow.cachedIn(viewModelScope)
}