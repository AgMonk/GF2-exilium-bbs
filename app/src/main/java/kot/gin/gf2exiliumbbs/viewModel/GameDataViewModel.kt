package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.game.GameDataForm
import kot.gin.retrofit.parameter.game.HeroListForm
import kot.gin.retrofit.parameter.game.SetHeroSeqForm
import kot.gin.retrofit.response.game.GameData
import kot.gin.retrofit.response.game.HeroInfo
import kotlinx.coroutines.launch

/**
 * 游戏数据ViewModel
 * @property userId 用户ID
 * @property gameData 游戏数据
 * @property loading 加载状态
 */
class GameDataViewModel(val userId: Int) : ViewModel() {
    // 当前登录用户ID
    val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 游戏数据
    val gameData = MutableLiveData<GameData>()

    // 加载状态
    val loading = MutableLiveData(false)

    // 角色列表
    val heroList = MutableLiveData<List<HeroInfo>>()

    // 角色列表加载状态
    val heroLoading = MutableLiveData(false)

    // 提交状态
    val submitting = MutableLiveData(false)

    init {
        dLog("GameDataViewModel 初始化, userId=$userId")
        loadGameData()
    }

    /**
     * 加载游戏数据
     */
    fun loadGameData() {
        viewModelScope.launch {
            loading.postValue(true)
            try {
                val result = Repo.get().gameDataApi.gameInfo(GameDataForm(userId)).awaitSuspend()
                if (result != null) {
                    gameData.postValue(result)
                    dLog("获取游戏数据成功: userId=$userId")
                } else {
                    dLog("获取游戏数据失败: 响应为空")
                }
            } catch (e: Exception) {
                dLog("获取游戏数据失败: ${e.message}")
            } finally {
                loading.postValue(false)
            }
        }
    }

    /**
     * 加载角色列表
     */
    fun loadHeroList() {
        viewModelScope.launch {
            heroLoading.postValue(true)
            try {
                val result = Repo.get().gameDataApi.heroList(HeroListForm()).awaitSuspend()
                if (result != null) {
                    heroList.postValue(result.list)
                    dLog("获取角色列表成功, 共 ${result.list.size} 个角色")
                } else {
                    dLog("获取角色列表失败: 响应为空")
                }
            } catch (e: Exception) {
                dLog("获取角色列表失败: ${e.message}")
            } finally {
                heroLoading.postValue(false)
            }
        }
    }

    /**
     * 提交选择的角色顺序
     * @param selectedIds 选择的 heroId 列表
     * @param onSuccess 成功回调
     */
    fun submitHeroSeq(selectedIds: List<Int>, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            submitting.postValue(true)
            try {
                Repo.get().gameDataApi.setHeroSeq(SetHeroSeqForm(selectedIds)).awaitSuspend()
                toast("保存成功")
                dLog("提交角色顺序成功: $selectedIds")
                onSuccess?.invoke()
            } catch (e: Exception) {
                dLog("提交角色顺序失败: ${e.message}")
                toast("保存失败: ${e.message}")
            } finally {
                submitting.postValue(false)
            }
        }
    }

    companion object {
        private val TAG = GameDataViewModel::class.simpleName
    }
}
