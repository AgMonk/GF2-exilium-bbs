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
import kot.gin.gf2exiliumbbs.network.interceptor.GF2LogInterceptor
import kot.gin.retrofit.api.LoginApi
import kot.gin.retrofit.callback.GF2Callback
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.login.FetchCodeForm
import kot.gin.retrofit.parameter.login.LoginCodeForm
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.parameter.user.UserDetailForm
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
 * @property currentUid 当前账号uid
 * @property avatar 当前账号头像
 */
class AccountViewModel : ViewModel() {
    val loading = MutableLiveData(false)

    val username = MutableLiveData("")
    val password = MutableLiveData("")
    val verifyCode = MutableLiveData("")
    val logged = MutableLiveData(false)
    val codeFetching = MutableLiveData(false)
    val codeCanFetchCountDown = MutableLiveData(0)
    val currentUid = MutableLiveData<Int>(null)
    val avatar = MutableLiveData("")
    val nickname = MutableLiveData("")

    init {
        dLog("ViewModel初始化")
        startTimer()
        refreshAccount()
    }

    private fun api(): LoginApi = GF2BbsApiRepository(logInterceptor = GF2LogInterceptor()).loginApi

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
     * 刷新当前账号信息
     */
    fun refreshAccount() {
        // 获取当前账号
        val account = App.INSTANCE.database.accountDao().findEnable()
        if (account != null) {
            dLog("当前账号：${account.username}")
            currentUid.postValue(account.uid)

            // 发起请求获取头像
            viewModelScope.launch {
                dLog("发起请求获取用户信息")
                val repo = Repo.get()
                try {
                    val user = repo.userApi.detail(form = UserDetailForm(account.uid)).awaitSuspend().user
                    avatar.postValue(user.avatar)
                    nickname.postValue(user.nickName)
                } catch (e: GF2Exception) {
                    toast("获取用户信息失败(${e.code}): ${e.message}")
                }
            }
        }
    }

    /**
     * 登录成功的统一回调
     * @param enable 登录成功后是否将其设置为当前账号
     */
    private fun <T> loginCallback(
        enable: Boolean, form: T, callback: (LoginResult?) -> Unit = {}
    ): GF2Callback<LoginResult.P> {
        return object : GF2Callback<LoginResult.P>() {
            override fun handleException(exception: GF2Exception) {
                handleGF2Exception(exception)
                loading.postValue(false)
            }

            override fun onSuccess(data: LoginResult.P?) {
                val result = data?.account ?: throw NullPointerException("data.account is null")
                val dao = App.INSTANCE.database.accountDao()
                dLog("登录成功，账号：${username.value}", TAG)
                toast("登录成功", TAG)
                // 设置状态
                loading.postValue(false)
                logged.postValue(true)

                val entity = GF2Account(result.uid, result.token)

                if (form is LoginPwdForm) {
                    dLog("密码登录成功, 保存到数据库：用户名、密码、token", TAG)
                    dao.addOrUpdate(entity.copy(password = form.passwd, username = form.accountName))
                }
                if (form is LoginCodeForm) {
                    dLog("验证码登录成功, 保存到数据库：用户名、token", TAG)
                    dao.addOrUpdate(entity.copy(username = form.accountName))
                }

                if (enable) {
                    // 设置该用户为当前账号
                    dao.updateEnableByUid(result.uid)
                    currentUid.postValue(result.uid)
                }

                // 清空表单
                username.postValue("")
                password.postValue("")
                verifyCode.postValue("")


                callback(result)

            }
        }
    }

    /**
     * 登录
     * @param enable 登录成功后是否将其设置为当前账号
     */
    fun loginPwd(enable: Boolean, callback: (LoginResult?) -> Unit = {}) {
        val un = username.value?.takeIf { it.isNotEmpty() } ?: return
        val pwd = password.value?.takeIf { it.isNotEmpty() } ?: return
        dLog("准备执行密码登录，账号：${un}")
        loading.postValue(true)
        val form = LoginPwdForm(un, pwd, false)
        api().loginPwd(form).async(loginCallback(enable, form, callback))
    }

    /**
     * 使用验证码登录
     * @param enable 登录成功后是否将其设置为当前账号
     */
    fun loginCode(enable: Boolean, callback: (LoginResult?) -> Unit = {}) {
        val phone = username.value?.takeIf { it.isNotEmpty() } ?: return
        val code = verifyCode.value?.takeIf { it.isNotEmpty() } ?: return
        dLog("准备执行验证码登录，账号：${username.value}")
        loading.postValue(true)
        val form = LoginCodeForm(phone, code)
        api().loginCode(form).async(loginCallback(enable, form, callback))
    }

    /**
     * 获取验证码
     */
    fun fetchCode(callback: () -> Unit = {}) {
        val phone = username.value ?: return
        dLog("准备获取验证码，手机：${phone}")
        // 正则校验手机合法性
        if (!phone.matches(Regex("^1[3456789]\\d{9}$"))) {
            toast("手机号不合法")
            return
        }
        codeFetching.postValue(true)
        api().fetchCode(FetchCodeForm(phone)).async(object : GF2Callback<Void>() {
            override fun handleException(exception: GF2Exception) {
                handleGF2Exception(exception)
                codeFetching.postValue(false)
            }

            override fun onSuccess(data: Void?) {
                dLog("验证码获取成功，手机：${phone}", TAG)
                codeFetching.postValue(false)
                //开始倒数
                codeCanFetchCountDown.postValue(60)
                callback()
            }
        })
    }

    fun handleGF2Exception(exception: GF2Exception) {
        toast("请求异常(${exception.code}): ${exception.message}")
    }

    companion object {
        val TAG = AccountViewModel::class.simpleName
    }
}