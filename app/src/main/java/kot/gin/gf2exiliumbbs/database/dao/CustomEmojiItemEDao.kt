package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiItemE

@Dao
interface CustomEmojiItemEDao {
    @Query("select * from CustomEmojiItemE where groupId = :groupId order by id desc")
    fun listByGroupIdLiveData(groupId: Long): LiveData<List<CustomEmojiItemE>>

    @Query("select * from CustomEmojiItemE where groupId = :groupId order by id desc")
    fun listByGroupId(groupId: Long): List<CustomEmojiItemE>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(item: CustomEmojiItemE): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<CustomEmojiItemE>)

    @Query("delete from CustomEmojiItemE where id = :id")
    fun deleteById(id: Long)

    @Query("update CustomEmojiItemE set name = :name where id = :id")
    fun updateName(id: Long, name: String)

    @Query("delete from CustomEmojiItemE where groupId = :groupId")
    fun deleteByGroupId(groupId: Long)

    @Query("select * from CustomEmojiItemE where groupId in (select id from CustomEmojiGroupE where enable = 1)")
    fun listAllEnable(): LiveData<List<CustomEmojiItemE>>
}