package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyGroup

/**
 * 攻略分组 DAO
 */
@Dao
interface GF2StrategyGroupDao {
    /**
     * 批量插入或更新攻略分组
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(groups: List<GF2StrategyGroup>)

    /**
     * 查询所有攻略分组（LiveData，按 sort 排序）
     */
    @Query("SELECT * FROM GF2StrategyGroup ORDER BY sort ASC")
    fun listLiveData(): LiveData<List<GF2StrategyGroup>>

    /**
     * 根据 ID 查询攻略分组
     */
    @Query("SELECT * FROM GF2StrategyGroup WHERE id = :id")
    fun getById(id: Int): GF2StrategyGroup?

    /**
     * 清空所有攻略分组数据
     */
    @Query("DELETE FROM GF2StrategyGroup")
    fun clearAll()
}
