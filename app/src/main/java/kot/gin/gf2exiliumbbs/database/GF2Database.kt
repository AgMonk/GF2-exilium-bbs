package kot.gin.gf2exiliumbbs.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kot.gin.gf2exiliumbbs.database.converter.MyTypeConverter
import kot.gin.gf2exiliumbbs.database.dao.CustomEmojiGroupEDao
import kot.gin.gf2exiliumbbs.database.dao.CustomEmojiItemEDao
import kot.gin.gf2exiliumbbs.database.dao.EmojiGroupEDao
import kot.gin.gf2exiliumbbs.database.dao.EmojiItemEDao
import kot.gin.gf2exiliumbbs.database.dao.EmojiUsageHistoryDao
import kot.gin.gf2exiliumbbs.database.dao.FavoriteImageDao
import kot.gin.gf2exiliumbbs.database.dao.GF2AccountDao
import kot.gin.gf2exiliumbbs.database.dao.GF2AppReleaseDao
import kot.gin.gf2exiliumbbs.database.dao.GF2BannerDao
import kot.gin.gf2exiliumbbs.database.dao.GF2HotThemeDao
import kot.gin.gf2exiliumbbs.database.dao.GF2PublishCategoryDao
import kot.gin.gf2exiliumbbs.database.dao.GF2StrategyDetailDao
import kot.gin.gf2exiliumbbs.database.dao.GF2StrategyGroupDao
import kot.gin.gf2exiliumbbs.database.dao.GF2StrategyModuleDao
import kot.gin.gf2exiliumbbs.database.dao.GF2TopicCategoryDao
import kot.gin.gf2exiliumbbs.database.dao.GF2TopicHistoryDao
import kot.gin.gf2exiliumbbs.database.dao.ReplyDraftDao
import kot.gin.gf2exiliumbbs.database.dao.ThumbnailCacheDao
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiItemE
import kot.gin.gf2exiliumbbs.database.entity.EmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.EmojiItemE
import kot.gin.gf2exiliumbbs.database.entity.EmojiUsageHistory
import kot.gin.gf2exiliumbbs.database.entity.FavoriteImage
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.database.entity.GF2AppRelease
import kot.gin.gf2exiliumbbs.database.entity.GF2Banner
import kot.gin.gf2exiliumbbs.database.entity.GF2HotTheme
import kot.gin.gf2exiliumbbs.database.entity.GF2PublishCategory
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyDetail
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyGroup
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyModule
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicCategory
import kot.gin.gf2exiliumbbs.database.entity.GF2TopicHistory
import kot.gin.gf2exiliumbbs.database.entity.ReplyDraft
import kot.gin.gf2exiliumbbs.database.entity.ThumbnailCache

@Database(
    version = 2,
    entities = [GF2Account::class, ThumbnailCache::class, EmojiItemE::class, EmojiGroupE::class,
        CustomEmojiGroupE::class, CustomEmojiItemE::class,
        EmojiUsageHistory::class, FavoriteImage::class, GF2AppRelease::class, GF2TopicCategory::class,
        GF2PublishCategory::class, GF2Banner::class, GF2HotTheme::class, GF2TopicHistory::class,
        GF2StrategyGroup::class, ReplyDraft::class, GF2StrategyModule::class, GF2StrategyDetail::class],
    autoMigrations = [
        AutoMigration(1, 2)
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
    abstract fun gf2AppReleaseDao(): GF2AppReleaseDao
    abstract fun gf2TopicCategoryDao(): GF2TopicCategoryDao
    abstract fun gf2PublishCategoryDao(): GF2PublishCategoryDao
    abstract fun gf2BannerDao(): GF2BannerDao
    abstract fun gf2HotThemeDao(): GF2HotThemeDao
    abstract fun gf2TopicHistoryDao(): GF2TopicHistoryDao
    abstract fun gf2StrategyGroupDao(): GF2StrategyGroupDao
    abstract fun gf2StrategyModuleDao(): GF2StrategyModuleDao
    abstract fun gf2StrategyDetailDao(): GF2StrategyDetailDao
    abstract fun replyDraftDao(): ReplyDraftDao
    abstract fun customEmojiGroupEDao(): CustomEmojiGroupEDao
    abstract fun customEmojiItemEDao(): CustomEmojiItemEDao

    companion object {
        private val TAG = GF2Database::class.java.simpleName
    }
}