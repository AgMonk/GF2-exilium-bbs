package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE

@Dao
interface EmojiGroupEDao {
    @Query("select * from EmojiGroupE order by id desc")
    fun listLiveData(): LiveData<List<EmojiGroupE>>

    @Query("select * from EmojiGroupE order by id desc limit :limit")
    fun listTop(limit: Int): List<EmojiGroupE>

    @Query("update EmojiGroupE set enable=:enable where id=:id")
    fun updateEnableById(id: Int, enable: Boolean): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addAll(list: List<EmojiGroupE>)

    @Query("select count(*) from EmojiGroupE")
    fun count(): Int
}