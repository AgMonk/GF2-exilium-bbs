package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.ScoreLogPagingSource
import kot.gin.gf2exiliumbbs.paging.source.SignInHistoryPagingSource
import kot.gin.retrofit.response.task.ScoreLog
import kot.gin.retrofit.response.task.SignInHistory
import kot.gin.retrofit.response.task.TaskInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 任务ViewModel
 */
class TaskViewModel : ViewModel() {

    // 获取当前账号
    private val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 加载状态
    val loading = MutableLiveData(false)

    // 任务数据
    val taskData = MutableLiveData<TaskInfo.Body?>(null)

    // 积分历史分页数据
    val scoreLogFlow: Flow<PagingData<ScoreLog>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        )
    ) {
        ScoreLogPagingSource()
    }.flow.cachedIn(viewModelScope)

    // 签到领取记录分页数据 (游标分页)
    val signInHistoryFlow: Flow<PagingData<SignInHistory.Item>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        )
    ) {
        SignInHistoryPagingSource()
    }.flow.cachedIn(viewModelScope)

    init {
        dLog("TaskViewModel 初始化")
        // 监听账号变化，账号变动后刷新任务数据
        account.observeForever { acc ->
            if (acc != null) {
                dLog("账号变化，刷新任务数据: uid=${acc.uid}")
                fetchTasks()
            }
        }
        refreshTasks()
    }

    /**
     * 查询任务列表
     */
    private fun fetchTasks() {
        viewModelScope.launch {
            try {
                loading.postValue(true)
                dLog("查询任务列表")

                // 调用实际的API - 查询当前任务列表
                val result = Repo.get().taskApi.getCurrentTaskList().awaitSuspend()

                if (result != null) {
                    taskData.postValue(result)
                    dLog("任务列表查询成功")
                } else {
                    taskData.postValue(null)
                    dLog("任务列表查询返回空数据")
                }
            } catch (e: Exception) {
                dLog("任务列表查询失败: ${e.message}")
                toast("查询任务列表失败: ${e.message}")
            } finally {
                loading.postValue(false)
            }
        }
    }

    /**
     * 刷新任务数据
     */
    fun refreshTasks() {
        fetchTasks()
    }

    companion object {
        val TAG = TaskViewModel::class.simpleName
    }
}
