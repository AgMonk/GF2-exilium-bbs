package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.EmojiItemE
import kot.gin.gf2exiliumbbs.database.entity.EmojiUsageHistory
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.publish.EmojiGroup
import kotlinx.coroutines.launch

class EmojiViewModel : ViewModel() {
    val tag = EmojiViewModel::class.simpleName
    val loading = MutableLiveData(false)

    // 从数据库获取表情包分组列表（LiveData）
    val emojiGroups = App.INSTANCE.database.emojiGroupEDao().listLiveData()

    // 使用次数最多的前20个表情
    val topEmojisByUsage = App.INSTANCE.database.emojiUsageHistoryDao().getTop20ByUsageCount()

    // 最近使用的前20个表情
    val topEmojisByTime = App.INSTANCE.database.emojiUsageHistoryDao().getTop20ByLastUsedTime()

    // 所有已启用的表情
    val allEnabledEmojis = App.INSTANCE.database.emojiItemEDao().listAllEnable()

    /**
     * 获取指定分组的表情列表
     */
    fun getEmojisByGroupId(groupId: Int) = App.INSTANCE.database.emojiItemEDao().listLiveDataByGroupId(groupId)

    /**
     * 更新表情包分组的启用状态
     */
    fun updateEnable(groupId: Int, enable: Boolean) {
        viewModelScope.launch {
            App.INSTANCE.database.emojiGroupEDao().updateEnableById(groupId, enable)
        }
    }

    /**
     * 记录表情包使用
     */
    fun recordEmojiUsage(imageUrl: String) {
        viewModelScope.launch {
            val dao = App.INSTANCE.database.emojiUsageHistoryDao()
            val currentTime = System.currentTimeMillis()

            // 尝试更新使用记录
            val updated = dao.updateUsage(imageUrl, currentTime)

            // 如果不存在则新增
            if (updated == 0) {
                dao.addOrUpdate(EmojiUsageHistory(imageUrl, 1, currentTime))
            }
        }
    }

    companion object {
        /**
         * 获取表情包分组列表
         */
        suspend fun query() = Repo.Companion.get().publishApi.emojiList().awaitSuspend()?.list

        /**
         * 将表情包分组数据写入数据库
         * @param list 表情包分组数据
         * @return 添加的表情包分组数量
         */
        fun update(list: List<EmojiGroup>): Int {
            val groups = list.map { EmojiGroupE(it) }
            val items = list.flatMap { gp -> gp.emojiList.map { EmojiItemE(gp.classifyId, it) } }
            App.INSTANCE.database.emojiGroupEDao().addAll(groups)
            App.INSTANCE.database.emojiItemEDao().addAll(items)
            return groups.size
        }
    }
}