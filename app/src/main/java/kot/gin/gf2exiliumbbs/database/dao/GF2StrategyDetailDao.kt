package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyDetail

@Dao
interface GF2StrategyDetailDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(details: List<GF2StrategyDetail>)

    @Query("DELETE FROM GF2StrategyDetail")
    fun clearAll()

    @Query("SELECT * FROM GF2StrategyDetail ORDER BY id ASC")
    fun listLiveData(): LiveData<List<GF2StrategyDetail>>
}

