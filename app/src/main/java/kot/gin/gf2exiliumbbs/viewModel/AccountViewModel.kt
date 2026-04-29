package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog

/**
 * 账号相关ViewModel，负责登录，获取当前账号
 * @property loading 登录加载状态
 * @property username 登录用户名
 * @property password 登录密码
 */
class AccountViewModel : ViewModel() {
    init {
        dLog("ViewModel初始化")
    }

    val loading = MutableLiveData(false)
    val username = MutableLiveData("")
    val password = MutableLiveData("")

    /**
     * 登录
     */
    fun login(callback: () -> Unit) {
        // todo 延迟5秒模拟登录, 登录成功后回调
        loading.postValue(true)
        Thread {
            Thread.sleep(5000)
            loading.postValue(false)
            callback()
        }.start()
    }

}