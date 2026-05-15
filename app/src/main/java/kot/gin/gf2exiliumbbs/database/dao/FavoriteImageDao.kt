package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.FavoriteImage

@Dao
interface FavoriteImageDao {
    /**
     * 添加或更新收藏图片
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addOrUpdate(favorite: FavoriteImage)

    /**
     * 按使用次数降序、最后使用时间降序查询所有收藏图片
     */
    @Query("SELECT * FROM FavoriteImage ORDER BY usageCount DESC, lastUsedTime DESC")
    fun listAllByUsage(): LiveData<List<FavoriteImage>>

    /**
     * 更新使用次数和时间
     */
    @Query("UPDATE FavoriteImage SET usageCount = usageCount + 1, lastUsedTime = :currentTime WHERE imageUrl = :imageUrl")
    fun updateUsage(imageUrl: String, currentTime: Long): Int

    /**
     * 根据图片地址查询收藏
     */
    @Query("SELECT * FROM FavoriteImage WHERE imageUrl = :imageUrl")
    fun findByImageUrl(imageUrl: String): FavoriteImage?

    /**
     * 删除指定收藏图片
     */
    @Query("DELETE FROM FavoriteImage WHERE imageUrl = :imageUrl")
    fun delete(imageUrl: String): Int

    /**
     * 获取所有收藏图片
     */
    @Query("SELECT * FROM FavoriteImage")
    fun listAll(): LiveData<List<FavoriteImage>>
}
