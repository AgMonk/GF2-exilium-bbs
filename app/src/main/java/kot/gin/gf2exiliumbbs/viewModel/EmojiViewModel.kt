package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.EmojiItemE
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.response.publish.EmojiGroup
import kotlinx.coroutines.launch

class EmojiViewModel : ViewModel() {
    val tag = EmojiViewModel::class.simpleName
    val loading = MutableLiveData(false)

    // 从数据库获取表情包分组列表（LiveData）
    val emojiGroups = App.INSTANCE.database.emojiGroupEDao().listLiveData()

    /**
     * 更新表情包分组的启用状态
     */
    fun updateEnable(groupId: Int, enable: Boolean) {
        viewModelScope.launch {
            App.INSTANCE.database.emojiGroupEDao().updateEnableById(groupId, enable)
        }
    }

    companion object {
        /**
         * 获取表情包分组列表
         */
        suspend fun query() = Repo.anon().publishApi.emojiList().awaitSuspend()?.list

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