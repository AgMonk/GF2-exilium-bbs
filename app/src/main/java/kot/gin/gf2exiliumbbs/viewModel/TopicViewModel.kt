package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicHistory
import kot.gin.gf2exiliumbbs.enums.InnerUri
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.TopicPagingSource
import kot.gin.gf2exiliumbbs.utils.copyText
import kot.gin.retrofit.enums.CommentSortType
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.topic.TopicDetail
import kotlinx.coroutines.launch

class TopicViewModel(val topicId: Int, val onlyAuthor: Boolean = false) : ViewModel() {
    val account = App.INSTANCE.database.accountDao().findEnableLiveData()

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

    fun share(id: Int) {
        viewModelScope.launch {
            try {
                val res = Repo.get().topicApi.share(id).awaitSuspend() ?: throw GF2Exception(-1, "响应为空")
                App.INSTANCE.copyText("【${res.title}】 by ${res.author}: ${InnerUri.TOPIC_DETAIL.toUrl(id)}", "已复制")
            } catch (e: Exception) {
                toast("分享失败: ${e.message}")
            }
        }
    }

    /**
     * 记录主题浏览历史
     */
    fun recordTopicViewHistory(topicDetail: TopicDetail) {
        viewModelScope.launch {
            try {
                val history = GF2TopicHistory(topicDetail)

                val dao = App.INSTANCE.database.gf2TopicHistoryDao()
                dao.insertOrUpdate(history)
                dLog("已记录主题浏览历史: ${topicDetail.topicId}")
            } catch (e: Exception) {
                dLog("记录主题浏览历史失败: ${e.message}")
            }
        }
    }
}