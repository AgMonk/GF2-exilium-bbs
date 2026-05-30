package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyModule

@Dao
interface GF2StrategyModuleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(modules: List<GF2StrategyModule>)

    @Query("SELECT * FROM GF2StrategyModule WHERE groupId = :groupId ORDER BY id ASC")
    fun listLiveDataByGroupId(groupId: Int): LiveData<List<GF2StrategyModule>>

    @Query("SELECT * FROM GF2StrategyModule WHERE groupId = :groupId ORDER BY id ASC")
    fun listByGroupId(groupId: Int): List<GF2StrategyModule>

    @Query("DELETE FROM GF2StrategyModule")
    fun clearAll()

    @Query("SELECT * FROM GF2StrategyModule ORDER BY id ASC")
    fun listLiveData(): LiveData<List<GF2StrategyModule>>
}

