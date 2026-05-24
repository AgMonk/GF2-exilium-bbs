package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.ReplyDraft

@Dao
interface ReplyDraftDao {
    /**
     * 插入或更新草稿
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(draft: ReplyDraft)

    /**
     * 根据草稿ID查询草稿
     */
    @Query("SELECT * FROM ReplyDraft WHERE draftId = :draftId")
    fun findById(draftId: String): ReplyDraft?

    /**
     * 根据草稿ID删除草稿
     */
    @Query("DELETE FROM ReplyDraft WHERE draftId = :draftId")
    fun deleteById(draftId: String)

    /**
     * 查询所有草稿，按更新时间降序
     */
    @Query("SELECT * FROM ReplyDraft ORDER BY updateTime DESC")
    fun listAll(): LiveData<List<ReplyDraft>>

    /**
     * 删除某主题的所有草稿
     */
    @Query("DELETE FROM ReplyDraft WHERE topicId = :topicId")
    fun deleteByTopicId(topicId: Int)
}