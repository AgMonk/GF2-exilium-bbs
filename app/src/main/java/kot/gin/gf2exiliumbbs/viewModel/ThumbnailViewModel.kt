package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.database.entity.ThumbnailCache
import kot.gin.gf2exiliumbbs.network.utils.ResmushUtils
import java.text.SimpleDateFormat
import java.util.Locale

class ThumbnailViewModel : ViewModel() {
    val cacheMap = mutableMapOf<String, String>()

    val dao = App.INSTANCE.database.thumbnailCacheDao()

    suspend fun thumbnail(url: String, quality: Int = 30, skipCache: Boolean = false): String {
        if (url.endsWith(".gif")) return url
        val cache = dao.findByOriginalUrl(url)
        //todo 可能还需判断有效期
        if (cache != null && !skipCache) return cache.thumbnailUrl

        try {
            val result = ResmushUtils.thumbnail(url, quality)
            val dest = result?.dest
            if (!dest.isNullOrEmpty()) {
                result.expires?.let { date ->
                    dLog(
                        "缩略图地址获取成功: $dest, 过期时间: ${
                            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINESE).format(
                                date
                            )
                        }"
                    )
                }
                dao.addOrUpdate(
                    ThumbnailCache(
                        originalUrl = url,
                        thumbnailUrl = dest,
                        expired = result.expires?.time?.div(1000) ?: (System.currentTimeMillis() / 1000 + 5 * 60)
                    )
                )
                return dest
            } else {
                dao.addOrUpdate(
                    ThumbnailCache(
                        originalUrl = url,
                        thumbnailUrl = url,
                        expired = Long.MAX_VALUE
                    )
                )
            }
            dLog("缩略图地址获取失败: $url, code: ${result?.error}: ${result?.errorLong}")
        } catch (e: Exception) {
            dLog("缩略图地址获取失败: ${e.message}, ${e.javaClass.simpleName}")
            e.printStackTrace()
        }
        return url
    }
}