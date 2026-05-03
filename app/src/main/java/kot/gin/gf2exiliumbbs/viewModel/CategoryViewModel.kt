package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.datasource.ToppedTopicDataSource

class CategoryViewModel : ViewModel() {
    val toppedTopicDataSourceMap = mutableMapOf<Int, ToppedTopicDataSource>()

    fun findToppedTopicDataSource(categoryId: Int) = toppedTopicDataSourceMap.getOrPut(categoryId) {
        ToppedTopicDataSource(viewModelScope, categoryId)
    }
}