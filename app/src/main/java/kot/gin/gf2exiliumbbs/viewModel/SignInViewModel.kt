package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.task.SignInMonth
import kot.gin.retrofit.response.task.SignInRecord
import kotlinx.coroutines.launch

/**
 * 签到ViewModel
 * 2026/12/01 签到协议改版：signInRecord 一次返回普通/限定双日历，签到入口改为 common_sign_in
 */
class SignInViewModel : ViewModel() {

    // 获取当前账号
    private val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 加载状态
    val loadingCalendar = MutableLiveData(false)
    val loadingSignIn = MutableLiveData(false)
    val loadingRepair = MutableLiveData(false)

    // 签到面板完整数据
    val recordDataValue = MutableLiveData<SignInRecord?>(null)

    // 普通签到月历
    val monthDataValue = MutableLiveData<SignInMonth?>(null)

    // 限定签到月历（无活动时为 null）
    val limitedDataValue = MutableLiveData<SignInMonth?>(null)

    // 今天是否已签到
    val isTodaySigned = MutableLiveData(false)

    // 是否可补签
    val canRepair = MutableLiveData(false)

    init {
        dLog("SignInViewModel 初始化")
        // 监听账号变化，账号变动后刷新签到状态
        account.observeForever { acc ->
            if (acc != null) {
                dLog("账号变化，刷新签到状态: uid=${acc.uid}")
                refreshCalendar()
            }
        }
    }

    /**
     * 查询签到面板（普通/限定双日历、积分、推荐主题）
     */
    private fun fetchRecord() {
        viewModelScope.launch {
            try {
                loadingCalendar.postValue(true)
                dLog("查询签到面板")

                val result = Repo.get().taskApi.signInRecord().awaitSuspend()

                if (result != null) {
                    recordDataValue.postValue(result)
                    val normal = result.normal
                    monthDataValue.postValue(normal)
                    limitedDataValue.postValue(result.limited?.detail)
                    isTodaySigned.postValue(normal?.todaySigned == true)
                    canRepair.postValue(normal?.canRepair == true && (normal?.repairRemain ?: 0) > 0)
                    dLog("签到面板查询成功: 已签到${normal?.signedCount}天, 今日已签=${normal?.todaySigned}")
                } else {
                    dLog("签到面板查询返回空数据")
                }
            } catch (e: Exception) {
                dLog("签到面板查询失败: ${e.message}")
                toast("查询签到面板失败: ${e.message}")
            } finally {
                loadingCalendar.postValue(false)
            }
        }
    }

    /**
     * 刷新面板数据
     */
    fun refreshCalendar() {
        fetchRecord()
    }

    /**
     * 执行每日签到
     */
    fun signIn() {
        viewModelScope.launch {
            try {
                loadingSignIn.postValue(true)
                dLog("执行签到")

                Repo.get().taskApi.commonSignIn().awaitSuspend()
                toast("签到成功！")

                // 签到成功后刷新数据
                refreshCalendar()
            } catch (e: Exception) {
                dLog("签到失败: ${e.message}")
                toast("签到失败: ${e.message}")
            } finally {
                loadingSignIn.postValue(false)
            }
        }
    }

    /**
     * 补签（消耗积分）
     */
    fun repair() {
        viewModelScope.launch {
            try {
                loadingRepair.postValue(true)
                dLog("执行补签")

                Repo.get().taskApi.signInRepair().awaitSuspend()
                toast("补签成功！")

                refreshCalendar()
            } catch (e: Exception) {
                dLog("补签失败: ${e.message}")
                toast("补签失败: ${e.message}")
            } finally {
                loadingRepair.postValue(false)
            }
        }
    }

    companion object {
        val TAG = SignInViewModel::class.simpleName
    }
}
