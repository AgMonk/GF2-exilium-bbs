package kot.gin.gf2exiliumbbs.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kot.gin.gf2exiliumbbs.database.entity.EmojiUsageHistory

@Dao
interface EmojiUsageHistoryDao {
    /**
     * 添加或更新表情包使用记录
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addOrUpdate(history: EmojiUsageHistory)

    /**
     * 按使用次数降序查询前20个表情包
     */
    @Query("SELECT * FROM EmojiUsageHistory ORDER BY usageCount DESC,lastUsedTime DESC LIMIT 20")
    fun getTop20ByUsageCount(): LiveData<List<EmojiUsageHistory>>

    /**
     * 按最后使用时间降序查询前20个表情包
     */
    @Query("SELECT * FROM EmojiUsageHistory ORDER BY lastUsedTime DESC LIMIT 20")
    fun getTop20ByLastUsedTime(): LiveData<List<EmojiUsageHistory>>

    /**
     * 更新使用次数和时间
     */
    @Query("UPDATE EmojiUsageHistory SET usageCount = usageCount + 1, lastUsedTime = :currentTime WHERE imageUrl = :imageUrl")
    fun updateUsage(imageUrl: String, currentTime: Long): Int

    /**
     * 根据图片地址查询使用历史
     */
    @Query("SELECT * FROM EmojiUsageHistory WHERE imageUrl = :imageUrl")
    fun findByImageUrl(imageUrl: String): EmojiUsageHistory?

    /**
     * 删除指定表情包的使用历史
     */
    @Query("DELETE FROM EmojiUsageHistory WHERE imageUrl = :imageUrl")
    fun delete(imageUrl: String): Int

    /**
     * 获取所有使用历史记录
     */
    @Query("SELECT * FROM EmojiUsageHistory")
    fun listAll(): LiveData<List<EmojiUsageHistory>>
}
