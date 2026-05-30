
package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.strategy.StrategyModuleDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StrategyCollectionViewModel(
    private val id: Int
) : ViewModel() {
    private val _collectionData = MutableStateFlow<StrategyModuleDetail?>(null)
    val collectionData: StateFlow<StrategyModuleDetail?> = _collectionData.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        dLog("StrategyCollectionViewModel 初始化, id: $id")
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                dLog("加载攻略集, id: $id")
                val response = Repo.get().strategyApi.strategyCollection(id).awaitSuspend()
                _collectionData.value = response?.collection
                dLog("攻略集加载成功: ${response?.collection?.name}")
            } catch (e: Exception) {
                dLog("加载攻略集失败: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}

