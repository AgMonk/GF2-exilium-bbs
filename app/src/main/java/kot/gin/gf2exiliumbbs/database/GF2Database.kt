package kot.gin.gf2exiliumbbs.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kot.gin.gf2exiliumbbs.database.converter.MyTypeConverter
import kot.gin.gf2exiliumbbs.database.dao.EmojiGroupEDao
import kot.gin.gf2exiliumbbs.database.dao.EmojiItemEDao
import kot.gin.gf2exiliumbbs.database.dao.EmojiUsageHistoryDao
import kot.gin.gf2exiliumbbs.database.dao.FavoriteImageDao
import kot.gin.gf2exiliumbbs.database.dao.GF2AccountDao
import kot.gin.gf2exiliumbbs.database.dao.ThumbnailCacheDao
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.EmojiItemE
import kot.gin.gf2exiliumbbs.database.entity.EmojiUsageHistory
import kot.gin.gf2exiliumbbs.database.entity.FavoriteImage
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.database.entity.ThumbnailCache

@Database(
    version = 2,
    entities = [GF2Account::class, ThumbnailCache::class, EmojiItemE::class, EmojiGroupE::class, EmojiUsageHistory::class, FavoriteImage::class],
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
@TypeConverters(MyTypeConverter::class)
abstract class GF2Database : RoomDatabase() {
    abstract fun accountDao(): GF2AccountDao
    abstract fun thumbnailCacheDao(): ThumbnailCacheDao
    abstract fun emojiItemEDao(): EmojiItemEDao
    abstract fun emojiGroupEDao(): EmojiGroupEDao
    abstract fun emojiUsageHistoryDao(): EmojiUsageHistoryDao
    abstract fun favoriteImageDao(): FavoriteImageDao

    companion object {
        private val TAG = GF2Database::class.java.simpleName
    }
}