package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.ThumbnailCache

@Dao
interface ThumbnailCacheDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addOrUpdate(account: ThumbnailCache)

    @Query("delete from ThumbnailCache where originalUrl=:originalUrl")
    fun delete(originalUrl: String): Int

    @Query("select * from ThumbnailCache")
    fun list(): List<ThumbnailCache>

    @Query("select * from ThumbnailCache where originalUrl=:originalUrl")
    fun findByOriginalUrl(originalUrl: String): ThumbnailCache?

    @Query("select * from ThumbnailCache")
    fun listLiveData(): LiveData<List<ThumbnailCache>>

    @Query("select * from ThumbnailCache where expired>=:time")
    fun findEnableLiveData(time: Long): LiveData<List<ThumbnailCache>>
}