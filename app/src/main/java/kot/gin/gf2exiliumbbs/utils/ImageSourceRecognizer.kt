package kot.gin.gf2exiliumbbs.utils

import kotlin.math.max

/**
 * 图片来源识别结果
 * @property title 来源标题
 * @property url 来源链接
 */
data class ImageSourceInfo(
    val title: String,
    val url: String
)

/**
 * 图片来源识别工具类
 */
object ImageSourceRecognizer {

    /**
     * 识别图片来源
     * @param fileName 文件名（不含路径）
     * @return 识别结果，如果未识别到返回null
     */
    fun recognize(fileName: String): ImageSourceInfo? {
        // 移除文件扩展名
        val nameWithoutExtension = fileName.substringBeforeLast('.', fileName)
        
        // 识别Pixiv图片：数字_p数字 或 数字_ugoira1920x1080
        val pixivMatch = "^(\\d+)_p\\d+|^(\\d+)_ugoira".toRegex().find(nameWithoutExtension)
        if (pixivMatch != null) {
            val workId = pixivMatch.groupValues.getOrNull(1) ?: pixivMatch.groupValues.getOrNull(2)
            if (!workId.isNullOrEmpty()) {
                return ImageSourceInfo(
                    title = "pixiv:$workId",
                    url = "https://www.pixiv.net/artworks/$workId"
                )
            }
        }
        
        // 识别X图片：英文或数字_18或19位数字
        val xMatch = "[a-zA-Z0-9]+_(\\d{18,19})".toRegex().find(nameWithoutExtension)
        if (xMatch != null) {
            val tweetId = xMatch.groupValues.getOrNull(1)
            if (!tweetId.isNullOrEmpty()) {
                return ImageSourceInfo(
                    title = "x:$tweetId",
                    url = "https://x.com/i/status/$tweetId"
                )
            }
        }
        
        return null
    }
}
