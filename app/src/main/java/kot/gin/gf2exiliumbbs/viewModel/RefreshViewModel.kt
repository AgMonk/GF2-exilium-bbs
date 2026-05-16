package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.enums.PublishType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RefreshViewModel : ViewModel() {
    private val _refreshTrigger = MutableStateFlow<PublishType?>(null)
    val refreshTrigger: StateFlow<PublishType?> = _refreshTrigger.asStateFlow()

    init {
        dLog("RefreshViewModel 初始化: ${hashCode()}")
    }

    fun triggerRefresh(type: PublishType) {
        val timestamp = System.currentTimeMillis()
        dLog("触发刷新操作 - 时间戳: $timestamp, ViewModel: ${hashCode()}")
        _refreshTrigger.value = type
    }

    fun clearRefreshTrigger() {
        dLog("清空刷新触发器 - ViewModel: ${hashCode()}")
        _refreshTrigger.value = null
    }
}