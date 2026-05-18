package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2PublishCategory

@Dao
interface GF2PublishCategoryDao {
    /**
     * 批量插入或更新可发布版面分类
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(categories: List<GF2PublishCategory>)

    /**
     * 查询所有可发布版面分类（LiveData）
     */
    @Query("SELECT * FROM GF2PublishCategory ORDER BY sort ASC")
    fun listLiveData(): LiveData<List<GF2PublishCategory>>

    /**
     * 清空所有可发布版面分类数据
     */
    @Query("DELETE FROM GF2PublishCategory")
    fun clearAll()

}
