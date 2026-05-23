package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.paging.source.StrategyPagingSource
import kot.gin.retrofit.response.strategy.TopicStrategy
import kotlinx.coroutines.flow.Flow

/**
 * 攻略主题列表ViewModel
 * @property classifyId 攻略子组ID
 */
class StrategyViewModel(val classifyId: Int) : ViewModel() {

    private val pagingConfig = PagingConfig(
        pageSize = 10,
        prefetchDistance = 4,
        enablePlaceholders = false,
        initialLoadSize = 10
    )

    /**
     * 攻略主题分页数据流
     */
    val topicFlow: Flow<androidx.paging.PagingData<TopicStrategy>> =
        Pager(pagingConfig) { StrategyPagingSource(classifyId) }
            .flow
            .cachedIn(viewModelScope)
}