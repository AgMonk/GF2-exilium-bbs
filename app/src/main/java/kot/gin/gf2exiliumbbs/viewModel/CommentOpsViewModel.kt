package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.ComplaintReason
import kot.gin.retrofit.parameter.comment.CommentFloorForm
import kot.gin.retrofit.parameter.complaint.ComplaintForm

/**
 * 对回复操作
 */
class CommentOpsViewModel : ViewModel() {
    private fun api() = Repo.get().commentApi
    suspend fun like(topicId: Int, commentId: Int) = api().like(CommentFloorForm(topicId, commentId)).awaitSuspend()
    suspend fun dislike(topicId: Int, commentId: Int) = api().bad(CommentFloorForm(topicId, commentId)).awaitSuspend()
    suspend fun delete(topicId: Int, commentId: Int) = api().remove(topicId, commentId).awaitSuspend()
    suspend fun complaint(topicId: Int, commentId: Int, reason: ComplaintReason) =
        api().complaint(ComplaintForm(topicId, reason, commentId)).awaitSuspend()
}