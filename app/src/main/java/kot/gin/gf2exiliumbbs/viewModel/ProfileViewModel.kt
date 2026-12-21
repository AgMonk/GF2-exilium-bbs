package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.config.UserModifyForm
import kot.gin.retrofit.response.config.AvatarFrame
import kot.gin.retrofit.response.config.AvatarInfo
import kot.gin.retrofit.response.user.UserDetail
import kotlinx.coroutines.launch

/**
 * 个人资料ViewModel
 * 负责管理个人资料的查询和修改功能
 *
 * @property userDetail 用户详细信息
 * @property avatarList 备选头像列表
 * @property avatarFrameList 备选头像框列表
 * @property loading 加载状态
 */
class ProfileViewModel : ViewModel() {
    private val TAG = ProfileViewModel::class.simpleName

    /**
     * 用户详细信息
     */
    val userDetail = MutableLiveData<UserDetail>()

    /**
     * 备选头像列表
     */
    val avatarList = MutableLiveData<List<AvatarInfo>>()

    /**
     * 备选头像框列表
     */
    val avatarFrameList = MutableLiveData<List<AvatarFrame>>()

    /**
     * 查询加载状态（用于初始加载和刷新）
     */
    val queryLoading = MutableLiveData(false)

    /**
     * 保存加载状态（用于修改个人资料）
     */
    val saveLoading = MutableLiveData(false)

    /**
     * 表单数据 - 昵称
     */
    val nickName = MutableLiveData("")

    /**
     * 表单数据 - 签名
     */
    val signature = MutableLiveData("")

    /**
     * 表单数据 - 选中的头像地址
     */
    val selectedAvatar = MutableLiveData("")

    /**
     * 表单数据 - 选中的头像框地址
     */
    val selectedAvatarFrame = MutableLiveData("")

    /**
     * 表单数据 - 选中的头像框ID（0 表示不带头像框）
     */
    val selectedAvatarFrameId = MutableLiveData(0)

    init {
        dLog("ProfileViewModel 初始化", TAG)
        loadUserProfile()
        loadAvatarList()
        loadAvatarFrameList()
    }

    /**
     * 加载用户个人资料
     */
    private fun loadUserProfile() {
        viewModelScope.launch {
            queryLoading.postValue(true)
            try {
                val userResult = Repo.get().userApi.detail().awaitSuspend()
                userDetail.postValue(userResult?.user)

                // 初始化表单数据
                userResult?.user?.let { user ->
                    nickName.postValue(user.nickName)
                    signature.postValue(user.signature)
                    selectedAvatar.postValue(user.avatar)
                    selectedAvatarFrame.postValue(user.avatarFrame)
                    selectedAvatarFrameId.postValue(user.avatarFrameId)
                }

                dLog("获取用户资料成功", TAG)
            } catch (e: Exception) {
                dLog("获取用户资料失败: ${e.message}", TAG)
                toast("获取用户资料失败: ${e.message}")
            } finally {
                queryLoading.postValue(false)
            }
        }
    }

    /**
     * 加载备选头像列表
     */
    private fun loadAvatarList() {
        viewModelScope.launch {
            try {
                val result = Repo.get().configApi.avatarList().awaitSuspend()
                avatarList.postValue(result?.avatarList?.reversed() ?: emptyList())
                dLog("获取头像列表成功，共${result?.avatarList?.size}个", TAG)
            } catch (e: Exception) {
                dLog("获取头像列表失败: ${e.message}", TAG)
                toast("获取头像列表失败")
            }
        }
    }

    /**
     * 加载备选头像框列表
     */
    private fun loadAvatarFrameList() {
        viewModelScope.launch {
            try {
                val result = Repo.get().configApi.avatarFrameList().awaitSuspend()
                avatarFrameList.postValue(result ?: emptyList())
                dLog("获取头像框列表成功，共${result?.size}个", TAG)
            } catch (e: Exception) {
                dLog("获取头像框列表失败: ${e.message}", TAG)
                toast("获取头像框列表失败")
            }
        }
    }

    /**
     * 修改个人资料
     * @param onSuccess 修改成功回调
     */
    fun modifyProfile(onSuccess: () -> Unit = {}) {
        val nick = nickName.value?.trim() ?: ""
        val sign = signature.value?.trim() ?: ""
        val avatar = selectedAvatar.value ?: ""
        val avatarFrameId = selectedAvatarFrameId.value ?: 0

        // 验证昵称
        if (nick.isEmpty()) {
            toast("昵称不能为空")
            return
        }

        // 验证签名长度（最多20字）
        if (sign.length > 20) {
            toast("签名不能超过20个字")
            return
        }

        viewModelScope.launch {
            saveLoading.postValue(true)
            try {
                val form = UserModifyForm(
                    avatar = avatar,
                    avatarFrame = avatarFrameId,
                    nickName = nick,
                    signature = sign
                )
                Repo.get().configApi.modify(form).awaitSuspend()
                toast("修改成功")
                dLog("修改个人资料成功", TAG)

                // 重新加载用户资料
                loadUserProfile()
                onSuccess()
            } catch (e: Exception) {
                dLog("修改个人资料失败: ${e.message}", TAG)
                toast("修改失败: ${e.message}")
            } finally {
                saveLoading.postValue(false)
            }
        }
    }

    /**
     * 选择头像
     * @param avatarUrl 头像URL
     */
    fun selectAvatar(avatarUrl: String) {
        selectedAvatar.postValue(avatarUrl)
        dLog("选择头像: $avatarUrl", TAG)
    }

    /**
     * 选择头像框
     * @param avatarFrameUrl 头像框URL
     * @param avatarFrameId 头像框ID，0 表示不带头像框
     */
    fun selectAvatarFrame(avatarFrameUrl: String, avatarFrameId: Int = 0) {
        selectedAvatarFrame.postValue(avatarFrameUrl)
        selectedAvatarFrameId.postValue(avatarFrameId)
        dLog("选择头像框: $avatarFrameId $avatarFrameUrl", TAG)
    }

    /**
     * 刷新个人资料数据
     */
    fun refresh() {
        dLog("刷新个人资料", TAG)
        loadUserProfile()
        loadAvatarList()
        loadAvatarFrameList()
    }

}
