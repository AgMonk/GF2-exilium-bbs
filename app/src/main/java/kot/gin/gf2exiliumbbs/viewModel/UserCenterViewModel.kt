package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.UserCommentPagingSource
import kot.gin.gf2exiliumbbs.paging.source.UserFansPagingSource
import kot.gin.gf2exiliumbbs.paging.source.UserFavorPagingSource
import kot.gin.gf2exiliumbbs.paging.source.UserFollowPagingSource
import kot.gin.gf2exiliumbbs.paging.source.UserTopicPagingSource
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
    private val pagingConfig = PagingConfig(
        pageSize = 10, // 每页加载10条数据
        prefetchDistance = 4, // 滑动到倒数第2条时预加载下一页
        enablePlaceholders = false, // 关闭占位（Compose 推荐关闭）
        initialLoadSize = 20 // 首次加载数量
    )

    // 当前登录用户ID
    val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 用户详细信息
    val userDetail = MutableLiveData<UserDetail>()

    // 加载状态
    val loading = MutableLiveData(false)

    // 用户发布主题
    val userTopic = Pager(pagingConfig) { UserTopicPagingSource(userId) }.flow.cachedIn(viewModelScope)

    // 用户发布评论
    val userComment = Pager(pagingConfig) { UserCommentPagingSource(userId) }.flow.cachedIn(viewModelScope)

    // 用户收藏主题
    val userFavor = Pager(pagingConfig) { UserFavorPagingSource(userId) }.flow.cachedIn(viewModelScope)

    // 用户粉丝列表
    val userFans = Pager(pagingConfig) { UserFansPagingSource(userId) }.flow.cachedIn(viewModelScope)

    // 用户关注列表
    val userFollow = Pager(pagingConfig) { UserFollowPagingSource(userId) }.flow.cachedIn(viewModelScope)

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
                val result = Repo.get().userApi.detail(UserDetailForm(userId)).awaitSuspend()
                userDetail.postValue(result?.user)
                dLog("获取用户详情成功: userId=$userId")
            } catch (e: Exception) {
                dLog("获取用户详情失败: ${e.message}")
            } finally {
                loading.postValue(false)
            }
        }
    }

    companion object {
        private val TAG = UserCenterViewModel::class.simpleName
    }
}
