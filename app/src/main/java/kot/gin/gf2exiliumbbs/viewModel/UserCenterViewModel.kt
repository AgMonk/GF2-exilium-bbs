package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.user.UserDetailForm
import kot.gin.retrofit.response.user.UserDetail
import kotlinx.coroutines.launch

/**
 * 用户中心ViewModel
 * @property userId 用户ID
 * @property userDetail 用户详细信息
 * @property loading 加载状态
 */
class UserCenterViewModel(val userId: Int) : ViewModel() {
    // 当前登录用户ID
    val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 用户详细信息
    val userDetail = MutableLiveData<UserDetail>()

    // 加载状态
    val loading = MutableLiveData(false)

    init {
        dLog("UserCenterViewModel 初始化, userId=$userId")
        loadUserDetail()

    }

    /**
     * 加载用户详细信息
     */
    fun loadUserDetail() {
        viewModelScope.launch {
            loading.postValue(true)
            try {
                val result = Repo.anon().userApi.detail(UserDetailForm(userId)).awaitSuspend()
                userDetail.postValue(result?.user)
                dLog("获取用户详情成功: userId=$userId")
            } catch (e: Exception) {
                dLog("获取用户详情失败: ${e.message}")
            } finally {
                loading.postValue(false)
            }
        }
    }

    /**
     * 刷新用户信息
     */
    fun refresh() {
        loadUserDetail()
    }

    /**
     * 切换关注状态（占位符实现）
     */
    suspend fun toggleFollow(uid: Int) {
        Repo.get().userApi.follow(uid).awaitSuspend()
    }

    companion object {
        private val TAG = UserCenterViewModel::class.simpleName
    }
}
