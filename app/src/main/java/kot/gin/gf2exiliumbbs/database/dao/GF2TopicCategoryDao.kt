package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicCategory

@Dao
interface GF2TopicCategoryDao {
    /**
     * 批量插入或更新版面分类
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(categories: List<GF2TopicCategory>)

    /**
     * 查询所有版面分类（LiveData）
     */
    @Query("SELECT * FROM GF2TopicCategory ORDER BY sort ASC")
    fun listLiveData(): LiveData<List<GF2TopicCategory>>

    /**
     * 清空所有版面分类数据
     */
    @Query("DELETE FROM GF2TopicCategory")
    fun clearAll()
}
