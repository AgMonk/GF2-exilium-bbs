package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.EmojiItemE

@Dao
interface EmojiItemEDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addAll(list: List<EmojiItemE>)

    @Query("select * from EmojiItemE where groupId in (select id from EmojiGroupE where enable=1) order by id desc")
    fun listAllEnable(): LiveData<List<EmojiItemE>>

    @Query("select * from EmojiItemE where groupId = :groupId")
    fun listLiveDataByGroupId(groupId: Int): LiveData<List<EmojiItemE>>

    @Query("select * from EmojiItemE where groupId in (:groupIds)")
    fun listByGroupIds(groupIds: List<Int>): List<EmojiItemE>
}