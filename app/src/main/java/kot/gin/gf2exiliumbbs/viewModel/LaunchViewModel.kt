package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.ReleasePagingSource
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
    var wait = false
    val tag: String = this.javaClass.simpleName

    init {
        launch()
    }

    private fun addLog(text: String, wait: Boolean = false) {
        logFlow.update { it + text }
        this.wait = this.wait || wait
    }

    fun launch() {
        if (completed.value == true || launching.value == true) {
            dLog("APP已启动完成或正在启动", tag)
            return
        }
        launching.postValue(true)
        addLog("APP正在启动...")
        viewModelScope.launch {
            tokenCheck()
            releaseCheck()


            addLog("APP启动完成...")
            if (wait) delay(2000)
            completed.postValue(true)
            launching.postValue(false)
        }
    }

    /**
     * 检查版本更新
     */
    private suspend fun releaseCheck() {
        val thisVersion = App.INSTANCE.versionName
        addLog("APP当前版本: $thisVersion")
        try {
            addLog("检查版本更新...")
            val release = ReleasePagingSource.fetch(1).awaitSuspends()?.firstOrNull()
            if (release == null) {
                addLog("未获取到版本列表...")
                return
            }
            val newVersion = release.tagName.replace("v", "", true)

            if (thisVersion < newVersion) {
                addLog("发现新版本: $newVersion", true)
                toast("发现新版本: $newVersion")
            }
        } catch (e: Exception) {
            addLog("版本获取失败...")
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
                val res =
                    api.loginPwd(LoginPwdForm(acc.username, acc.password, true)).awaitSuspend()?.account ?: throw GF2Exception(
                        -1,
                        "响应为空"
                    )
                dao.updateTokenByUid(uid, res.token)
                addLog("Token已自动更新, uid: $uid", true)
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