package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiGroupE

@Dao
interface CustomEmojiGroupEDao {
    @Query("select * from CustomEmojiGroupE order by id desc")
    fun listLiveData(): LiveData<List<CustomEmojiGroupE>>

    @Query("select * from CustomEmojiGroupE where id = :id")
    fun getById(id: Long): CustomEmojiGroupE?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(group: CustomEmojiGroupE): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun update(group: CustomEmojiGroupE)

    @Query("delete from CustomEmojiGroupE where id = :id")
    fun deleteById(id: Long)

    @Query("update CustomEmojiGroupE set enable = :enable where id = :id")
    fun updateEnableById(id: Long, enable: Boolean)

    @Query("update CustomEmojiGroupE set lastSubscribeUpdateTime = :time where id = :id")
    fun updateSubscribeTime(id: Long, time: Long)

    @Query("update CustomEmojiGroupE set name = :name where id = :id")
    fun updateName(id: Long, name: String)

    @Query("select * from CustomEmojiGroupE where isSubscribed = 1")
    fun listSubscribed(): List<CustomEmojiGroupE>
}