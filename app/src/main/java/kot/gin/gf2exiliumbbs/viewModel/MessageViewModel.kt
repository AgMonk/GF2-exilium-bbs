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
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.MessageListPagingSource
import kot.gin.retrofit.enums.MessageType
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.message.ReadForm
import kot.gin.retrofit.response.message.MessageInfo
import kot.gin.retrofit.response.message.UnreadNums
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MessageViewModel : ViewModel() {
    val account = App.INSTANCE.database.accountDao().findEnableLiveData()
    val unreadCount = MutableLiveData<UnreadNums?>()
    val loadingUnreadCount = MutableLiveData(false)
    val pagingMap = mutableMapOf<MessageType, Flow<PagingData<MessageInfo>>>()
    val autoRefresh = MutableLiveData(false)

    // 1. 配置分页参数
    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 2, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 10 // 首次加载数量
    )

    init {
        // 监听 account 变化，自动获取未读消息数
        account.observeForever {
            if (it != null) {
                viewModelScope.launch {
                    findUnreadCount(it)
                }
            } else {
                unreadCount.postValue(null)
            }
        }

        viewModelScope.launch {
            while (true) {
                if (autoRefresh.value == true) {
                    findUnreadCount()
                }
                delay(30 * 1000)
            }
        }
    }

    fun getPagingFlow(type: MessageType): Flow<PagingData<MessageInfo>> {
        return pagingMap.getOrPut(type) {
            Pager(pagingConfig) { MessageListPagingSource(type) }.flow.cachedIn(viewModelScope)
        }
    }

    /**
     * 设置提醒消息已读
     */
    fun read(type: MessageType, msgId: Int) {
        viewModelScope.launch {
            try {
                api().read(ReadForm(type, msgId)).awaitSuspend()
            } catch (e: GF2Exception) {
                toast("提醒消息已读失败(${e.code}): ${e.message}")
            }
        }
    }

    override fun onCleared() {
        dLog("ViewModel Cleared")
    }

    init {
        dLog("ViewModel 初始化")
    }

    /**
     * 开启自动刷新未读消息数
     */
    fun autoRefresh() {
        viewModelScope.launch {
            while (true) {
                findUnreadCount()
                delay(30 * 1000)
            }
        }
    }


    suspend fun findUnreadCount(acc: GF2Account? = null) {
        try {
            loadingUnreadCount.postValue(true)
            api(acc).unreadNum().awaitSuspend()?.let {
                unreadCount.postValue(it)
            }
        } catch (e: GF2Exception) {
            toast("获取未读消息数失败(${e.code}): ${e.message}")
        } finally {
            loadingUnreadCount.postValue(false)
        }
    }

    private suspend fun api(acc: GF2Account? = null) = Repo.get(acc).messageApi

}