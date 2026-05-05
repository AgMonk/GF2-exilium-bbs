package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.response.login.AuthToken
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

/**
 * 启动脚本
 * @property completed 脚本是否执行完毕
 */
class LaunchViewModel : ViewModel() {
    val completed = MutableLiveData(false)
    val launching = MutableLiveData(false)
    val logFlow = MutableStateFlow(listOf<String>())
    val tag: String = this.javaClass.simpleName

    init {
        launch()
    }

    fun launch() {
        if (completed.value == true || launching.value == true) {
            dLog("APP已启动完成或正在启动", tag)
            return
        }
        launching.postValue(true)
        logFlow.update { it + "APP正在启动..." }
        viewModelScope.launch {
            tokenCheck()
            logFlow.update { it + "APP启动完成" }

            if (logFlow.value.size > 2) {
                delay(2000)
            }
            completed.postValue(true)
            launching.postValue(false)
        }
    }

    /**
     * 检查账号Token有效期, 如果提供了密码且Token临期，自动更新Token
     */
    private suspend fun tokenCheck() {
        val dao = App.INSTANCE.database.accountDao()
        val api = Repo.anon().loginApi
        //todo 从配置中加载自动更新小时数

        // 从账号列表中过滤出：有密码的，且Token过期时间小于指定小时数的
        dao.list().filter { it.password.isNotEmpty() }.filter { acc ->
            val authToken = AuthToken.fromToken(acc.token)
            if (authToken == null) {
                false
            } else {
                dLog("uid: ${acc.uid}, token过期时间: ${authToken.expireDateTime.format(SIMPLE_DATE_TIME_FORMATTER)}", tag)
                ZonedDateTime.now().plusHours(24).isAfter(authToken.expireDateTime)
            }
        }.forEach { acc ->
            val uid = acc.uid
            try {
                val res = api.loginPwd(LoginPwdForm(acc.username, acc.password, true)).awaitSuspend()?.account
                    ?: throw GF2Exception(-1, "响应为空")
                dao.updateTokenByUid(uid, res.token)
                logFlow.update { it + "Token已自动更新, uid: $uid" }
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("Token自动更新失败, uid: $uid: ${e.message}")
                } else {
                    e.printStackTrace()
                }
            }
        }
    }
}