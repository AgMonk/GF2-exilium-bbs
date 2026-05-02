package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.message.UnreadNums
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MessageViewModel : ViewModel() {
    val account = App.INSTANCE.database.accountDao().findEnableLiveData()
    val unreadCount = MutableLiveData<UnreadNums?>()
    val loadingUnreadCount = MutableLiveData(false)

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
            Repo.get(acc).messageApi.unreadNum().awaitSuspend()?.let {
                unreadCount.postValue(it)
            }
        } catch (e: GF2Exception) {
            toast("获取未读消息数失败(${e.code}): ${e.message}")
        } finally {
            loadingUnreadCount.postValue(false)
        }
    }

}