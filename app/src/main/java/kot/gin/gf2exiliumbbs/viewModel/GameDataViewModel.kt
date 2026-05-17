package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.game.GameDataForm
import kot.gin.retrofit.response.game.GameData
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

    companion object {
        private val TAG = GameDataViewModel::class.simpleName
    }
}
