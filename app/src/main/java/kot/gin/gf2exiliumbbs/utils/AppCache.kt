package kot.gin.gf2exiliumbbs.utils

import coil3.SingletonImageLoader
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import java.io.File
import java.util.Locale

/** 应用内可管理的磁盘缓存分类。 */
enum class AppCacheType(val title: String, val description: String) {
    IMAGE("图片缓存", "主题、评论、头像等网络图片"),
    EMOJI("表情包缓存", "官方与自定义表情包图片"),
    UPLOAD_TEMP("上传临时文件", "发帖与自定义表情包上传产生的临时图片"),
}

/** 某一类缓存的当前占用与配置上限。 */
data class AppCacheUsage(
    val type: AppCacheType,
    val usedBytes: Long,
    val limitBytes: Long? = null,
)

/** 磁盘缓存统计与清理。 */
object AppCacheManager {
    private const val IMAGE_CACHE_DIR = "image_cache"
    private const val EMOJI_CACHE_DIR = "emoji_cache"
    private const val IMAGE_UPLOAD_TEMP_DIR = "image_upload_temp"
    private const val CUSTOM_EMOJI_UPLOAD_TEMP_DIR = "custom_emoji_upload_temp"

    private val context get() = App.INSTANCE
    private val cacheDir get() = context.cacheDir
    private val dataDir get() = context.dataDir

    private val imageCacheDir get() = File(cacheDir, IMAGE_CACHE_DIR)
    private val emojiCacheDir get() = File(dataDir, EMOJI_CACHE_DIR)
    private val uploadTempDirs
        get() = listOf(
            File(cacheDir, IMAGE_UPLOAD_TEMP_DIR),
            File(cacheDir, CUSTOM_EMOJI_UPLOAD_TEMP_DIR),
        )

    private fun imageLimitBytes() = MMKVPreference.imageCacheSizeMB.toLong() * 1024L * 1024L
    private fun emojiLimitBytes() = MMKVPreference.emojiCacheSizeMB.toLong() * 1024L * 1024L

    private fun imageUsedBytes(): Long {
        val diskCache = runCatching { SingletonImageLoader.get(context).diskCache }.getOrNull()
        return diskCache?.size ?: directoryBytes(imageCacheDir)
    }

    private fun emojiUsedBytes(): Long {
        val diskCache = runCatching { context.emojiImageLoader.diskCache }.getOrNull()
        return diskCache?.size ?: directoryBytes(emojiCacheDir)
    }

    fun snapshot(): List<AppCacheUsage> = listOf(
        AppCacheUsage(AppCacheType.IMAGE, imageUsedBytes(), imageLimitBytes()),
        AppCacheUsage(AppCacheType.EMOJI, emojiUsedBytes(), emojiLimitBytes()),
        AppCacheUsage(AppCacheType.UPLOAD_TEMP, uploadTempDirs.sumOf { directoryBytes(it) }),
    )

    /** 清空指定缓存，返回释放的字节数。 */
    fun clear(type: AppCacheType): Long {
        val before = snapshot().firstOrNull { it.type == type }?.usedBytes ?: 0L
        when (type) {
            AppCacheType.IMAGE -> {
                val loader = SingletonImageLoader.get(context)
                loader.memoryCache?.clear()
                val diskCache = loader.diskCache
                if (diskCache != null) diskCache.clear() else imageCacheDir.deleteRecursively()
            }

            AppCacheType.EMOJI -> {
                val loader = context.emojiImageLoader
                loader.memoryCache?.clear()
                val diskCache = loader.diskCache
                if (diskCache != null) diskCache.clear() else emojiCacheDir.deleteRecursively()
            }

            AppCacheType.UPLOAD_TEMP -> uploadTempDirs.forEach { it.deleteRecursively() }
        }
        val after = snapshot().firstOrNull { it.type == type }?.usedBytes ?: 0L
        return (before - after).coerceAtLeast(0L)
    }

    /** 清空全部应用缓存，返回释放的字节数。 */
    fun clearAll(): Long {
        val before = snapshot().sumOf { it.usedBytes }
        AppCacheType.entries.forEach { clear(it) }
        val after = snapshot().sumOf { it.usedBytes }
        return (before - after).coerceAtLeast(0L)
    }
}

/** 计算文件或目录占用的字节数（目录递归统计，文件不存在返回 0）。 */
fun directoryBytes(file: File): Long {
    if (!file.exists()) return 0L
    if (file.isFile) return file.length()
    return file.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
}

/** 将字节数格式化为便于阅读的大小文本。 */
fun formatCacheSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = 1024.0
    val mb = kb * 1024.0
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / kb)
        else -> String.format(Locale.US, "%.1f MB", bytes / mb)
    }
}