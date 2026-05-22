package kot.gin.gf2exiliumbbs.viewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicHistory
import kotlinx.coroutines.launch

class TopicHistoryViewModel : ViewModel() {
    private val _histories = mutableStateOf<List<GF2TopicHistory>?>(null)
    val histories = _histories

    fun loadHistories() {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.gf2TopicHistoryDao()
                val historyList = dao.getAll()
                _histories.value = historyList
                dLog("已加载 ${historyList.size} 条浏览历史")
            } catch (e: Exception) {
                dLog("加载浏览历史失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun clearAllHistories() {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.gf2TopicHistoryDao()
                dao.deleteAll()
                _histories.value = emptyList()
                dLog("已清空所有浏览历史")
            } catch (e: Exception) {
                dLog("清空浏览历史失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun removeHistory(topicId: Int) {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.gf2TopicHistoryDao()
                dao.deleteByTopicId(topicId)
                _histories.value = _histories.value?.filter { it.topicId != topicId }
                dLog("已删除主题 $topicId 的浏览历史")
            } catch (e: Exception) {
                dLog("删除浏览历史失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}