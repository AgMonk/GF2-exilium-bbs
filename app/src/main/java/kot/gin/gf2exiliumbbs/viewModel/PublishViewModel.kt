package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.PublishCategoryDataSource
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.publish.CommentForm

/**
 * 发布
 * @property content 表单变量：正文
 */
class PublishViewModel : ViewModel() {
    val tag = PublishViewModel::class.simpleName
    val content = MutableLiveData<String>()

    val loading = MutableLiveData(false)

    val publishCategoryDataSource = PublishCategoryDataSource(viewModelScope)

    private fun api() = Repo.get().publishApi

    suspend fun commentReply(topicId: Int, commentId: Int = 0, commentSubId: Int = 0) {
        if (loading.value == true) {
            toast("正在发布中, 请勿重复操作")
            return
        }
        try {
            loading.postValue(true)
            val content = content.value?.takeIf { it.isNotEmpty() } ?: throw GF2Exception(-401, "正文不能为空")
            dLog("正在发布回复, topicId: $topicId, commentId: $commentId, commentSubId: $commentSubId")
            api().commentReply(CommentForm(topicId, content, commentId, commentSubId)).awaitSuspend()
            toast("回复成功", tag)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("回复失败: ${e.code} , ${e.message}", tag)
            } else {
                toast("回复失败: ${e.message}", tag)
            }
        } finally {
            loading.postValue(false)
        }
    }
}