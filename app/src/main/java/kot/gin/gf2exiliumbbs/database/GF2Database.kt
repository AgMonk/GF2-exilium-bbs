package kot.gin.gf2exiliumbbs.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kot.gin.gf2exiliumbbs.database.converter.MyTypeConverter
import kot.gin.gf2exiliumbbs.database.dao.GF2AccountDao
import kot.gin.gf2exiliumbbs.database.dao.ThumbnailCacheDao
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.database.entity.ThumbnailCache

@Database(version = 1, entities = [GF2Account::class, ThumbnailCache::class])
@TypeConverters(MyTypeConverter::class)
abstract class GF2Database : RoomDatabase() {

    abstract fun accountDao(): GF2AccountDao
    abstract fun thumbnailCacheDao(): ThumbnailCacheDao

    companion object {
        private val TAG = GF2Database::class.java.simpleName
    }
}