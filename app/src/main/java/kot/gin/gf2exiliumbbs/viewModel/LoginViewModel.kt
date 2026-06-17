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
import kot.gin.retrofit.parameter.login.FetchCodeForm
import kot.gin.retrofit.parameter.login.LoginCodeForm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 验证码登录 ViewModel
 *
 * 负责发送短信验证码、验证码登录、以及登录成功后的账号持久化。
 * 账号保存逻辑与 [kot.gin.gf2exiliumbbs.routes.LoginByBrowserRoute] 一致：
 * 同一手机号登录返回同一 uid，[GF2Account] 以 uid 为主键，新增/覆盖使用同一套逻辑，
 * 因此"刷新 Token"与"新增登录"无需区分模式。
 *
 * 验证码登录的账号无密码（`password = ""`），不参与密码刷新流程
 * （[AccountViewModel.refreshToken]、`LaunchViewModel.tokenCheck` 均跳过无密码账号）。
 *
 * @property phone 手机号
 * @property code 验证码
 * @property countdown 倒计时剩余秒数，0 表示可重新发送
 * @property sendingCode 正在请求发送验证码（防重复点击）
 * @property loading 正在登录（防重复点击）
 */
class LoginViewModel : ViewModel() {
    val tag = LoginViewModel::class.simpleName

    val phone = MutableLiveData("")
    val code = MutableLiveData("")
    val countdown = MutableLiveData(0)
    val sendingCode = MutableLiveData(false)
    val loading = MutableLiveData(false)

    /**
     * 登录是否成功，UI 观察后执行返回操作
     */
    val loginSuccess = MutableLiveData(false)

    private fun dao() = App.INSTANCE.database.accountDao()

    /**
     * 发送短信验证码
     *
     * @param phone 手机号（11 位）
     * @return 是否成功发起请求，调用方可据此决定后续 UI 行为
     */
    fun sendCode(phone: String) {
        if (!isPhoneValid(phone)) {
            toast("请输入正确的手机号")
            return
        }
        if (sendingCode.value == true || countdown.value?.let { it > 0 } == true) return

        viewModelScope.launch {
            sendingCode.postValue(true)
            try {
                dLog("发送验证码到: $phone", tag)
                Repo.anon1().loginApi.fetchCode(FetchCodeForm(phone)).awaitSuspend()
                toast("验证码已发送")
                startCountdown()
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("发送验证码失败(${e.code}): ${e.message}")
                } else {
                    toast("发送验证码失败: ${e.message}")
                }
                dLog("发送验证码失败: ${e.message}", tag)
            } finally {
                sendingCode.postValue(false)
            }
        }
    }

    /**
     * 使用验证码登录
     *
     * @param phone 手机号
     * @param code 验证码
     */
    fun login(phone: String, code: String) {
        if (loading.value == true) return
        if (!isPhoneValid(phone)) {
            toast("请输入正确的手机号")
            return
        }
        if (code.isBlank()) {
            toast("请输入验证码")
            return

        }
        viewModelScope.launch {
            loading.postValue(true)
            try {
                dLog("验证码登录, phone: $phone", tag)
                val result = Repo.anon1().loginApi.loginCode(LoginCodeForm(phone, code)).awaitSuspend()
                val loginResult = result?.account
                if (loginResult == null || loginResult.uid <= 0) {
                    toast("登录失败: 响应为空")
                    return@launch
                }
                saveAccount(loginResult.uid, loginResult.token, phone)
                toast("登录成功, uid: ${loginResult.uid}")
                loginSuccess.postValue(true)
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("登录失败(${e.code}): ${e.message}")
                } else {
                    toast("登录失败: ${e.message}")
                }
                dLog("验证码登录失败: ${e.message}", tag)
            } finally {
                loading.postValue(false)
            }
        }
    }

    /**
     * 持久化登录账号。同一手机号 → 同一 uid，[GF2AccountDao.addOrUpdate] 以 REPLACE 覆盖，
     * 天然实现"刷新 Token"。
     *
     * enable 策略与 [LoginByBrowserRoute] 保持一致：仅当无启用账号或本账号已是当前账号时设为当前。
     */
    private suspend fun saveAccount(uid: Int, token: String, phone: String) {
        val enableAcc = dao().findEnable()
        val account = GF2Account(
            uid = uid,
            token = token,
            username = phone,
            password = "",
            source = "phone",
            enable = enableAcc == null || enableAcc.uid == uid
        )
        dao().addOrUpdate(account)
        dLog("账号已保存, uid: $uid", tag)
    }

    /**
     * 启动 60 秒倒计时
     */
    private fun startCountdown() {
        viewModelScope.launch {
            for (i in 60 downTo 1) {
                countdown.postValue(i)
                delay(1000)
            }
            countdown.postValue(0)
        }
    }

    private fun isPhoneValid(phone: String): Boolean {
        return phone.length == 11 && phone.all { it.isDigit() }
    }
}
