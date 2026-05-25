package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.ThemeTopicPagingSource
import kot.gin.retrofit.parameter.theme.ThemeDetailForm
import kot.gin.retrofit.response.theme.ThemeDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 话题详情 ViewModel
 */
class ThemeViewModel(
    private val themeId: Int
) : ViewModel() {

    private val _themeDetail = MutableStateFlow<ThemeDetail.S?>(null)
    val themeDetail: StateFlow<ThemeDetail.S?> = _themeDetail.asStateFlow()

    private val pagingConfig = PagingConfig(
        pageSize = 20,
        prefetchDistance = 5,
        enablePlaceholders = false,
        initialLoadSize = 20
    )

    init {
        dLog("ThemeViewModel 初始化, themeId: $themeId")
        loadThemeDetail()
    }

    /**
     * 加载话题详情
     */
    private fun loadThemeDetail() {
        viewModelScope.launch {
            try {
                dLog("查询话题详情, themeId: $themeId")
                val detail = Repo.Companion.get().themeApi.themeDetail(
                    ThemeDetailForm(themeId = themeId)
                ).awaitSuspend()
                _themeDetail.value = detail
                dLog("话题详情加载成功: ${detail?.themeInfo?.name}")
            } catch (e: Exception) {
                dLog("话题详情加载失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    /**
     * 话题下的主题列表 Flow
     */
    val topicFlow = Pager(pagingConfig) {
        ThemeTopicPagingSource(themeId)
    }.flow.cachedIn(viewModelScope)
}
