package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2HotTheme

@Dao
interface GF2HotThemeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(themes: List<GF2HotTheme>)

    @Query("SELECT * FROM GF2HotTheme")
    fun listLiveData(): LiveData<List<GF2HotTheme>>

    @Query("SELECT * FROM GF2HotTheme")
    fun list(): List<GF2HotTheme>

    @Query("DELETE FROM GF2HotTheme")
    fun clearAll()
}