package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.release.DevReleaseCheck
import kot.gin.gf2exiliumbbs.release.ReleaseRepository
import kot.gin.gf2exiliumbbs.release.StableReleaseCheck
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 版本更新页 ViewModel（GitHub Releases）。
 *
 * null = 加载中；StableReleaseCheck/DevReleaseCheck 非空即对应通道终态。
 */
class ReleaseViewModel : ViewModel() {

    private val _stableState = MutableStateFlow<StableReleaseCheck?>(null)
    val stableState: StateFlow<StableReleaseCheck?> = _stableState.asStateFlow()

    private val _devState = MutableStateFlow<DevReleaseCheck?>(null)
    val devState: StateFlow<DevReleaseCheck?> = _devState.asStateFlow()

    private var stableJob: Job? = null
    private var devJob: Job? = null

    /** 加载正式版列表；force=true 时忽略 6 小时缓存重新请求。 */
    fun loadStable(force: Boolean = false) {
        if (!force && _stableState.value != null) return
        stableJob?.cancel()
        _stableState.value = null
        stableJob = viewModelScope.launch {
            _stableState.value = ReleaseRepository.checkStable(App.INSTANCE.versionName, force)
        }
    }

    /** 加载开发版列表；force=true 时忽略 6 小时缓存重新请求。 */
    fun loadDev(force: Boolean = false) {
        if (!force && _devState.value != null) return
        devJob?.cancel()
        _devState.value = null
        devJob = viewModelScope.launch {
            _devState.value = ReleaseRepository.checkDev(force)
        }
    }
}