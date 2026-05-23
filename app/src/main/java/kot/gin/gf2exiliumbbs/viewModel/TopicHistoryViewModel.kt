package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicHistory
import kotlinx.coroutines.launch

class TopicHistoryViewModel : ViewModel() {
    val histories: LiveData<List<GF2TopicHistory>> = App.INSTANCE.database.gf2TopicHistoryDao().getAllLiveData()

    fun clearAllHistories() {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.gf2TopicHistoryDao()
                dao.deleteAll()
                dLog("已清空所有浏览历史")
            } catch (e: Exception) {
                dLog("清空浏览历史失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

}