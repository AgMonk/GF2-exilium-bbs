package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.user.UserDetailForm
import kot.gin.retrofit.response.user.UserDetail
import kotlinx.coroutines.launch

/**
 * 账号相关ViewModel，负责登录，获取当前账号
 * @property accounts 所有账号列表
 * @property account 当前账号
 * @property userDetail 当前账号对应的用户信息
 */
class AccountViewModel : ViewModel() {
    val accounts = dao().listLiveData()
    val account = dao().findEnableLiveData()
    val userDetail = account.switchMap { acc ->
        // 通过switchMap监听account变化，自动触发网络请求获取用户详情
        val liveData = MutableLiveData<UserDetail?>()
        if (acc != null) {
            viewModelScope.launch {
                try {
                    val user = Repo.get(acc).userApi.detail(UserDetailForm(acc.uid)).awaitSuspend()?.user
                    liveData.postValue(user)
                } catch (e: Exception) {
                    dLog("获取当前用户信息失败: ${e.message}")
                }
            }
        }
        liveData
    }

    override fun onCleared() {
        dLog("ViewModel Cleared")
    }

    init {
        dLog("ViewModel 初始化")
    }

    private fun dao() = App.INSTANCE.database.accountDao()

    fun setCurrentAccount(uid: Int) = dao().updateEnableByUid(uid)

    fun removeAccount(uid: Int) = dao().delete(uid)

    companion object {
        val TAG = AccountViewModel::class.simpleName
    }
}