package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.parameter.item.ExchangeItemForm
import kot.gin.retrofit.response.exchangeableItem.ExchangeableItem
import kotlinx.coroutines.launch

/**
 * 兑换ViewModel
 */
class ExchangeViewModel : ViewModel() {

    // 获取当前账号
    private val account = App.INSTANCE.database.accountDao().findEnableLiveData()

    // 加载状态
    val loading = MutableLiveData(false)

    // 可兑换道具列表
    val exchangeableItems = MutableLiveData<List<ExchangeableItem>>(emptyList())

    init {
        dLog("ExchangeViewModel 初始化")
        // 监听账号变化，账号变动后刷新兑换列表
        account.observeForever { acc ->
            if (acc != null) {
                dLog("账号变化，刷新兑换列表: uid=${acc.uid}")
                fetchExchangeableItems()
            }
        }
        refreshExchangeableItems()
    }

    /**
     * 查询可兑换道具列表
     */
    private fun fetchExchangeableItems() {
        viewModelScope.launch {
            try {
                loading.postValue(true)
                dLog("查询可兑换道具列表")

                val result = Repo.get().itemApi.exchangeList().awaitSuspend()?.list

                if (result != null) {
                    exchangeableItems.postValue(result)
                    dLog("可兑换道具列表查询成功: ${result.size}个道具")
                } else {
                    exchangeableItems.postValue(emptyList())
                    dLog("可兑换道具列表查询返回空数据")
                }
            } catch (e: Exception) {
                dLog("可兑换道具列表查询失败: ${e.message}")
                toast("查询可兑换道具列表失败: ${e.message}")
            } finally {
                loading.postValue(false)
            }
        }
    }

    /**
     * 兑换道具
     * @param itemId 道具ID
     */
    fun exchangeItem(itemId: Int) {
        viewModelScope.launch {
            try {
                dLog("执行兑换: itemId=$itemId")

                Repo.get().itemApi.exchange(ExchangeItemForm(itemId)).awaitSuspend()

                toast("兑换成功！")
            } catch (e: Exception) {
                dLog("兑换失败: ${e.message}")
                toast("兑换失败: ${e.message}")
            }
        }
    }

    /**
     * 刷新兑换列表
     */
    fun refreshExchangeableItems() {
        fetchExchangeableItems()
    }

    companion object {
        val TAG = ExchangeViewModel::class.simpleName
    }
}
