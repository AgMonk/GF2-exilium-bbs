package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.GF2AppRelease

@Dao
interface GF2AppReleaseDao {
    /**
     * 插入或更新版本发布信息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(release: GF2AppRelease)

    /**
     * 批量插入或更新版本发布信息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateAll(releases: List<GF2AppRelease>)

    /**
     * 删除指定ID的版本发布
     */
    @Query("DELETE FROM GF2AppRelease WHERE id = :id")
    fun delete(id: Int): Int

    /**
     * 获取所有版本发布列表（按创建时间降序）
     */
    @Query("SELECT * FROM GF2AppRelease ORDER BY createdAt DESC")
    fun list(): List<GF2AppRelease>

    /**
     * 获取所有版本发布列表（LiveData，按创建时间降序）
     */
    @Query("SELECT * FROM GF2AppRelease ORDER BY createdAt DESC")
    fun listLiveData(): LiveData<List<GF2AppRelease>>

    /**
     * 获取最新的版本发布
     */
    @Query("SELECT * FROM GF2AppRelease ORDER BY createdAt DESC LIMIT 1")
    fun getLatest(): GF2AppRelease?

    /**
     * 获取最新的版本发布（LiveData）
     */
    @Query("SELECT * FROM GF2AppRelease ORDER BY createdAt DESC LIMIT 1")
    fun getLatestLiveData(): LiveData<GF2AppRelease?>

    /**
     * 清空所有版本发布数据
     */
    @Query("DELETE FROM GF2AppRelease")
    fun clearAll()

    /**
     * 获取版本发布总数
     */
    @Query("SELECT COUNT(*) FROM GF2AppRelease")
    fun count(): Int
}
