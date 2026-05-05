package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.parameter.user.UserDetailForm
import kot.gin.retrofit.response.login.AuthToken
import kot.gin.retrofit.response.user.UserDetail
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

/**
 * 账号相关ViewModel，负责登录，获取当前账号
 * @property accounts 所有账号列表
 * @property account 当前账号
 * @property userDetail 当前账号对应的用户信息
 * @property accountChecked 账号Token检查状态
 */
class AccountViewModel : ViewModel() {
    val accountChecking = MutableLiveData(false)
    val accountChecked = MutableLiveData(false)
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

    /**
     * 检查Token有效性, 提供了密码的且有效时间小于1天的，自动更新token
     */
    fun tokenCheck() {
        if (accountChecking.value == true || accountChecked.value == true) return
        dLog("开始检查账号Token有效性")
        viewModelScope.launch {
            accountChecking.postValue(true)
            val api = Repo.anon().loginApi
            val dao = dao()

            // 从账号列表中过滤出：有密码的，且Token过期时间小于1天的
            dao.list().filter { it.password.isNotEmpty() }
                .filter { acc ->
                    val authToken = AuthToken.fromToken(acc.token)
                    if (authToken == null) {
                        false
                    } else {
                        dLog("uid: ${acc.uid}, token过期时间: ${authToken.expireDateTime.format(SIMPLE_DATE_TIME_FORMATTER)}")
                        ZonedDateTime.now().plusDays(1).isAfter(authToken.expireDateTime)
                    }
                }.forEach { acc ->
                    try {
                        val res = api.loginPwd(LoginPwdForm(acc.username, acc.password, true))
                            .awaitSuspend()?.account ?: throw GF2Exception(-1, "响应为空")
                        dao.updateTokenByUid(acc.uid, res.token)
                        toast("Token自动更新成功, uid:${acc.uid}")
                    } catch (e: Exception) {
                        if (e is GF2Exception) {
                            toast("Token自动更新失败, uid: ${acc.uid}: ${e.message}")
                        } else {
                            e.printStackTrace()
                        }
                    }
                }
            accountChecked.postValue(true)
            accountChecking.postValue(false)
        }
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