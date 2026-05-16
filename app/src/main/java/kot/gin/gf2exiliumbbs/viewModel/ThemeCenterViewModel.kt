package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.paging.source.ThemeCenterPagingSource

/**
 * 话题中心 ViewModel
 */
class ThemeCenterViewModel : ViewModel() {
    private val pagingConfig = PagingConfig(
        pageSize = 20, // 每页加载20条数据
        prefetchDistance = 5, // 滑动到倒数第5条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 20 // 首次加载数量
    )

    init {
        dLog("ThemeCenterViewModel 初始化")
    }

    /**
     * 话题列表 Flow
     */
    val themeFlow = Pager(pagingConfig) { ThemeCenterPagingSource() }.flow.cachedIn(viewModelScope)
}
