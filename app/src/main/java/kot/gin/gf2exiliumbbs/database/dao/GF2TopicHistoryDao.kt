package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicHistory
import java.time.ZonedDateTime

@Dao
interface GF2TopicHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(history: GF2TopicHistory)

    @Query("SELECT * FROM GF2TopicHistory ORDER BY lastViewTime DESC")
    fun getAll(): List<GF2TopicHistory>

    @Query("SELECT * FROM GF2TopicHistory ORDER BY lastViewTime DESC")
    fun getAllLiveData(): LiveData<List<GF2TopicHistory>>

    @Query("DELETE FROM GF2TopicHistory WHERE topicId = :topicId")
    fun deleteByTopicId(topicId: Int)

    @Query("DELETE FROM GF2TopicHistory")
    fun deleteAll()

    @Query("SELECT * FROM GF2TopicHistory WHERE topicId = :topicId")
    fun getByTopicId(topicId: Int): GF2TopicHistory?

    @Transaction
    fun insertOrUpdateWithCurrentTime(history: GF2TopicHistory) {
        val updatedHistory = history.copy(lastViewTime = ZonedDateTime.now())
        insertOrUpdate(updatedHistory)
    }
}