package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.CommentPagingSource
import kotlinx.coroutines.launch

class CommentViewModel(val topicId: Int, val commentId: Int) : ViewModel() {
    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 4, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )
    val canDelete = MutableLiveData(false)

    init {
        dLog("ViewModel 初始化")
        viewModelScope.launch {
            val detail = Repo.get().topicApi.detail(topicId).awaitSuspend()
            val account = App.INSTANCE.database.accountDao().findEnable()
            canDelete.postValue(detail?.userId == account?.uid)
        }
    }

    val commentFlow = Pager(pagingConfig) { CommentPagingSource(topicId, commentId) }.flow.cachedIn(viewModelScope)
}