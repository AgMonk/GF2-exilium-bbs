package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.ViewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.utils.ResmushUtils

class ThumbnailViewModel : ViewModel() {
    val cacheMap = mutableMapOf<String, String>()

    suspend fun thumbnail(url: String, quality: Int = 30): String {
        val cache = cacheMap[url]
        if (!cache.isNullOrEmpty()) return cache

        try {
            val result = ResmushUtils.thumbnail(url, quality)
            val dest = result?.dest
            if (!dest.isNullOrEmpty()) {
                cacheMap[url] = dest
                return dest
            } else {
                cacheMap[url] = url
            }
            dLog("缩略图获取失败: $url, code: ${result?.error}: ${result?.errorLong}")
        } catch (e: Exception) {
            dLog("缩略图获取失败: ${e.message}")
            e.printStackTrace()
        }
        return url
    }
}