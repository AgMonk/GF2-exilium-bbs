package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2Banner

@Dao
interface GF2BannerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(banners: List<GF2Banner>)

    @Query("SELECT * FROM GF2Banner ORDER BY sort ASC")
    fun listLiveData(): LiveData<List<GF2Banner>>

    @Query("DELETE FROM GF2Banner")
    fun clearAll()
}