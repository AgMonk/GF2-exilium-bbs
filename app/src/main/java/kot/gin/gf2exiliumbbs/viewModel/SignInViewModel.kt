package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.task.MonthSignInStatus
import kotlinx.coroutines.launch

/**
 * 签到ViewModel
 */
class SignInViewModel : ViewModel() {

    // 获取当前账号
    private val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 加载状态
    val loadingCalendar = MutableLiveData(false)
    val loadingSignIn = MutableLiveData(false)

    // 存储日历数据（直接使用API返回的MonthSignInStatus）
    val calendarDataValue = MutableLiveData<MonthSignInStatus?>(null)

    // 今天是否已签到
    val isTodaySigned = MutableLiveData(false)

    init {
        dLog("SignInViewModel 初始化")
        // 监听账号变化，账号变动后刷新签到状态
        account.observeForever { acc ->
            if (acc != null) {
                dLog("账号变化，刷新签到状态: uid=${acc.uid}")
                refreshCalendar()
                checkTodayStatus()
            }
        }
    }

    /**
     * 查询本月签到日历
     */
    private fun fetchCalendar() {
        viewModelScope.launch {
            try {
                loadingCalendar.postValue(true)
                dLog("查询签到日历")

                // 调用实际的API - 查询本月签到状态
                val result = Repo.get().taskApi.getMonthSignInStatus().awaitSuspend()

                if (result != null) {
                    // 直接存储API返回的数据，不做转换
                    calendarDataValue.postValue(result)
                    dLog("签到日历查询成功: 已签到${result.signInDays}天, 奖励${result.list.size}种")
                } else {
                    calendarDataValue.postValue(null)
                    dLog("签到日历查询返回空数据")
                }
            } catch (e: Exception) {
                dLog("签到日历查询失败: ${e.message}")
                toast("查询签到日历失败: ${e.message}")
            } finally {
                loadingCalendar.postValue(false)
            }
        }
    }

    /**
     * 刷新日历数据
     */
    fun refreshCalendar() {
        fetchCalendar()
    }

    /**
     * 检查今天签到状态
     */
    private fun checkTodayStatus() {
        viewModelScope.launch {
            try {
                dLog("检查今天签到状态")

                // 调用实际的API - 查询当前签到状态
                val result = Repo.get().taskApi.getCurrentSignInStatus().awaitSuspend()

                if (result != null) {
                    isTodaySigned.postValue(result.hasSignIn)
                    dLog("今天签到状态: ${result.hasSignIn}")
                } else {
                    isTodaySigned.postValue(false)
                    dLog("今天签到状态查询返回空数据")
                }
            } catch (e: Exception) {
                dLog("检查签到状态失败: ${e.message}")
                toast("检查签到状态失败: ${e.message}")
            }
        }
    }

    /**
     * 执行签到（智能签到：自动检查状态后执行）
     */
    fun signIn() {
        viewModelScope.launch {
            try {
                loadingSignIn.postValue(true)
                dLog("执行签到")

                // 先查询当前签到状态
                val statusResult = Repo.get().taskApi.getCurrentSignInStatus().awaitSuspend()

                if (statusResult?.hasSignIn == true) {
                    // 已经签到过了
                    toast("今天已经签到过了")
                    // 更新UI状态
                    isTodaySigned.postValue(true)
                } else {
                    // 未签到，执行签到
                    Repo.get().taskApi.signIn().awaitSuspend()
                    toast("签到成功！")

                    // 签到成功后刷新数据
                    refreshCalendar()
                    checkTodayStatus()
                }
            } catch (e: Exception) {
                dLog("签到失败: ${e.message}")
                toast("签到失败: ${e.message}")
            } finally {
                loadingSignIn.postValue(false)
            }
        }
    }

    companion object {
        val TAG = SignInViewModel::class.simpleName
    }
}
