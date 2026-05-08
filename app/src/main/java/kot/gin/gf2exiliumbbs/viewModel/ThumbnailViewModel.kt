package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.utils.ResmushUtils
import java.text.SimpleDateFormat

class ThumbnailViewModel : ViewModel() {
    val cacheMap = mutableMapOf<String, String>()

    suspend fun thumbnail(url: String, quality: Int = 30, skipCache: Boolean = false): String {
        val cache = cacheMap[url]
        if (!cache.isNullOrEmpty() && !skipCache) return cache

        try {
            val result = ResmushUtils.thumbnail(url, quality)
            val dest = result?.dest
            if (!dest.isNullOrEmpty()) {
                dLog(
                    "缩略图地址获取成功: $dest, 过期时间: ${
                        SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            java.util.Locale.CHINESE
                        ).format(result.expires)
                    }"
                )
                cacheMap[url] = dest
                return dest
            } else {
                cacheMap[url] = url
            }
            dLog("缩略图地址获取失败: $url, code: ${result?.error}: ${result?.errorLong}")
        } catch (e: Exception) {
            dLog("缩略图地址获取失败: ${e.message}")
            e.printStackTrace()
        }
        return url
    }
}