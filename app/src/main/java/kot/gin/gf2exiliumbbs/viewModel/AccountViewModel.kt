package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.retrofit.callback.GF2Callback
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.repository.GF2BbsApiRepository
import kot.gin.retrofit.repository.async
import kot.gin.retrofit.response.login.LoginResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 账号相关ViewModel，负责登录，获取当前账号
 * @property loading 登录加载状态
 * @property username 登录用户名
 * @property password 登录密码
 * @property verifyCode 验证码
 * @property codeFetching 验证码加载状态
 * @property codeCanFetchCountDown 验证码可再次获取倒数
 * @property logged 登录状态
 */
class AccountViewModel : ViewModel() {
    init {
        dLog("ViewModel初始化")
        startTimer()
    }

    val loading = MutableLiveData(false)
    val username = MutableLiveData("")
    val password = MutableLiveData("")
    val verifyCode = MutableLiveData("")
    val logged = MutableLiveData(false)
    val codeFetching = MutableLiveData(false)
    val codeCanFetchCountDown = MutableLiveData(0)

    private fun startTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val value = codeCanFetchCountDown.value?.minus(1) ?: 0
                codeCanFetchCountDown.postValue(value)
            }
        }
    }

    /**
     * 登录
     */
    fun loginPwd(callback: (LoginResult?) -> Unit = {}) {
        dLog("准备执行密码登录，账号：${username.value}")

        loading.postValue(true)

        GF2BbsApiRepository().loginApi.loginPwd(
            LoginPwdForm(
                username = username.value!!,
                password = password.value!!,
                pwdEncoded = false,
            )
        ).async(object : GF2Callback<LoginResult.P>() {
            override fun handleException(exception: GF2Exception) {
                toast("请求异常(${exception.code}): ${exception.message}", TAG)
                loading.postValue(false)
            }

            override fun onSuccess(data: LoginResult.P?) {
                toast("登录成功", TAG)
                // 设置状态
                loading.postValue(false)
                logged.postValue(true)
                // 清空表单
                username.postValue("")
                password.postValue("")
                callback(data?.account)
            }
        })
    }

    /**
     * 使用验证码登录
     */
    fun loginCode(callback: () -> Unit = {}) {
        dLog("准备执行验证码登录，账号：${username.value}")

        // todo 延迟5秒模拟登录, 登录成功后回调
        loading.postValue(true)
        Thread {
            Thread.sleep(5000)
            dLog("登录成功，账号：${username.value}")
            // 设置状态
            loading.postValue(false)
            logged.postValue(true)
            // 清空表单
            username.postValue("")
            verifyCode.postValue("")
            callback()
        }.start()
    }

    /**
     * 获取验证码
     */
    fun fetchCode(callback: () -> Unit = {}) {
        dLog("准备获取验证码，手机：${username.value}")

        // todo 延迟5秒模拟
        codeFetching.postValue(true)
        Thread {
            Thread.sleep(5000)
            dLog("验证码获取成功，账号：${username.value}")
            // 设置状态
            codeFetching.postValue(false)
            codeCanFetchCountDown.postValue(60)
            callback()
        }.start()
    }

    companion object {
        val TAG = AccountViewModel::class.simpleName
    }
}