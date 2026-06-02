package kot.gin.gf2exiliumbbs.utils

import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.ComplaintReason
import kot.gin.retrofit.parameter.complaint.ComplaintForm
import kot.gin.retrofit.parameter.vote.VoteForm

/**
 * 对贴操作
 */
class TopicOps {
    companion object {
        private fun api() = Repo.get().topicApi
        suspend fun like(topicId: Int) = api().like(topicId).awaitSuspend()
        suspend fun dislike(topicId: Int) = api().bad(topicId).awaitSuspend()
        suspend fun delete(topicId: Int) = api().remove(topicId).awaitSuspend()
        suspend fun complaint(topicId: Int, reason: ComplaintReason) =
            api().complaint(ComplaintForm(topicId, reason)).awaitSuspend()

        suspend fun favor(topicId: Int) = api().favor(topicId).awaitSuspend()
        suspend fun voteSubmit(topicId: Int, voteId: Int, optionIds: List<Int>) =
            api().voteSubmit(VoteForm(topicId, voteId, optionIds)).awaitSuspend()
    }
}