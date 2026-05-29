package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.parameter.user.UserDetailForm
import kot.gin.retrofit.response.login.AuthToken
import kot.gin.retrofit.response.user.UserDetail
import kotlinx.coroutines.launch

class AccountViewModel : ViewModel() {
    val accounts = dao().listLiveData()
    val account = dao().findEnableLiveData()
    val userDetail = account.switchMap { acc ->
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
        refreshAllAccounts()
    }

    private fun dao() = App.INSTANCE.database.accountDao()

    fun setCurrentAccount(uid: Int) = dao().updateEnableByUid(uid)

    fun removeAccount(uid: Int) = dao().delete(uid)

    fun refreshAllAccounts() {
        viewModelScope.launch {
            val accountList = dao().list()
            for (account in accountList) {
                val authToken = AuthToken.fromToken(account.token)
                if (authToken != null && !authToken.isExpired) {
                    updateAccountInfo(account)
                }
            }
        }
    }

    private suspend fun updateAccountInfo(account: GF2Account) {
        try {
            val repo = Repo.get(account)
            val userDetail = repo.userApi.detail(UserDetailForm(account.uid)).awaitSuspend()?.user
            if (userDetail != null) {
                dao().updateAccountInfo(
                    uid = account.uid,
                    nickName = userDetail.nickName,
                    avatar = userDetail.avatar,
                    avatarFrame = userDetail.avatarFrame
                )
                dLog("账号 ${account.uid} 信息更新成功")
            }
        } catch (e: Exception) {
            dLog("更新账号 ${account.uid} 信息失败: ${e.message}")
        }
    }

    fun refreshToken(account: GF2Account) {
        if (account.password.isEmpty()) {
            App.INSTANCE.toast("该账号无可用密码，无法刷新")
            return
        }
        viewModelScope.launch {
            try {
                val repo = Repo.anon1()
                val loginForm = LoginPwdForm(
                    accountName = account.username,
                    passwd = account.password,
                    source = account.source
                )
                val result = repo.loginApi.loginPwd(loginForm).awaitSuspend()?.account
                if (result != null && result.uid > 0) {
                    dao().updateTokenByUid(account.uid, result.token)
                    dao().updateEnableByUid(account.uid)
                    updateAccountInfo(account.copy(token = result.token))
                    App.INSTANCE.toast("Token刷新成功")
                } else {
                    App.INSTANCE.toast("Token刷新失败")
                }
            } catch (e: Exception) {
                App.INSTANCE.toast("Token刷新失败: ${e.message}")
                dLog("Token刷新失败: ${e.message}")
            }
        }
    }

    companion object {
        val TAG = AccountViewModel::class.simpleName
    }
}