package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.paging.source.GameDataPrivacyPagingSource
import kot.gin.gf2exiliumbbs.paging.source.UserPrivacyPagingSource
import kot.gin.retrofit.enums.GameDataShowType
import kot.gin.retrofit.parameter.config.PrivacyForm
import kot.gin.retrofit.parameter.game.SetDisplayForm
import kot.gin.retrofit.response.config.PrivacyProperty
import kot.gin.retrofit.response.game.GameDataPrivacy
import kotlinx.coroutines.flow.Flow

/**
 * 隐私设置ViewModel
 * 负责管理用户隐私和游戏数据隐私的查询和修改功能
 */
class PrivacyViewModel : ViewModel() {
    private val TAG = PrivacyViewModel::class.simpleName

    /**
     * 用户隐私设置分页数据流
     */
    val userPrivacyFlow: Flow<PagingData<PrivacyProperty>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { UserPrivacyPagingSource() }
    ).flow.cachedIn(viewModelScope)

    /**
     * 游戏数据隐私设置分页数据流
     */
    val gameDataPrivacyFlow: Flow<PagingData<GameDataPrivacy>> = Pager(
        config = PagingConfig(
            pageSize = 10,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { GameDataPrivacyPagingSource() }
    ).flow.cachedIn(viewModelScope)

    init {
        dLog("PrivacyViewModel 初始化", TAG)
    }

    /**
     * 修改用户隐私设置
     * @param showType 显示类型
     * @return 操作是否成功
     */
    suspend fun setUserPrivacy(showType: Int): Boolean {
        return try {
            val form = PrivacyForm(showType = showType)
            Repo.get().configApi.setPrivacy(form).awaitSuspend()
            toast("隐私设置修改成功")
            dLog("修改用户隐私设置成功，类型: $showType", TAG)
            true
        } catch (e: Exception) {
            dLog("修改用户隐私设置失败: ${e.message}", TAG)
            toast("修改失败: ${e.message}")
            false
        }
    }

    /**
     * 修改游戏数据隐私设置
     * @param showType 显示类型
     * @return 操作是否成功
     */
    suspend fun setGameDataPrivacy(showType: GameDataShowType): Boolean {
        return try {
            val form = SetDisplayForm(showType = showType)
            Repo.get().gameDataApi.setDisplay(form).awaitSuspend()
            toast("游戏数据隐私设置修改成功")
            dLog("修改游戏数据隐私设置成功，类型: ${showType.description}", TAG)
            true
        } catch (e: Exception) {
            dLog("修改游戏数据隐私设置失败: ${e.message}", TAG)
            toast("修改失败: ${e.message}")
            false
        }
    }

}
