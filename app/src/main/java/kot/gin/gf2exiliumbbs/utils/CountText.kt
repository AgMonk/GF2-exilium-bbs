package kot.gin.gf2exiliumbbs.utils

/**
 * 数量文本工具：兼容后端返回的纯数字（"1234"）与缩写文本（"1.2万"）。
 */
fun parseCountText(text: String): Long? {
    val normalized = text.trim()
    if (normalized.isEmpty()) return null
    normalized.toLongOrNull()?.let { return it }
    if (normalized.endsWith("万")) {
        val number = normalized.dropLast(1).trim().toDoubleOrNull() ?: return null
        return (number * 10000).toLong()
    }
    return null
}

/**
 * 本地增减数量：仅纯数字文本可精确增减；"x.x万"等缩写文本保持服务端原值。
 */
fun adjustCountText(text: String, delta: Int): String {
    val value = text.trim().toLongOrNull() ?: return text
    return (value + delta).coerceAtLeast(0).toString()
}

/**
 * 判断数量是否大于阈值，支持解析"x.x万"文本。
 */
fun countTextGreaterThan(text: String, threshold: Long): Boolean =
    (parseCountText(text) ?: 0L) > threshold