package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2Account

@Dao
interface GF2AccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addOrUpdate(account: GF2Account)

    @Query("delete from GF2Account where uid=:uid")
    fun delete(uid: Int): Int

    @Query("select * from GF2Account")
    fun list(): List<GF2Account>

    @Query("select * from GF2Account")
    fun listLiveData(): LiveData<List<GF2Account>>

    @Query("select * from GF2Account where enable=1 limit 1")
    fun findEnableLiveData(): LiveData<GF2Account?>

    @Query("select * from GF2Account where enable=1 limit 1")
    fun findEnable(): GF2Account?

    @Query("update GF2Account set enable = uid=:uid")
    fun updateEnableByUid(uid: Int)

    @Query("update GF2Account set `token`=:token where uid=:uid")
    fun updateTokenByUid(uid: Int, token: String)

    @Query("UPDATE GF2Account SET nickName=:nickName, avatar=:avatar, avatarFrame=:avatarFrame WHERE uid=:uid")
    fun updateAccountInfo(uid: Int, nickName: String, avatar: String, avatarFrame: String)
}