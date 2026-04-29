package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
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
    fun loginPwd(callback: () -> Unit = {}) {
        dLog("准备执行密码登录，账号：${username.value}")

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
            password.postValue("")
            viewModelScope.launch { callback() }
        }.start()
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
            viewModelScope.launch { callback() }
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
            viewModelScope.launch { callback() }
        }.start()
    }

}