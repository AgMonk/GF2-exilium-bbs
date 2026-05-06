package kot.gin.gf2exiliumbbs.enums

/**
 * 图片显示策略，涉及：镇楼图，正文图片
 */
enum class ImageStrategy(val description: String) {
    ALWAYS("总是显示"),
    WIFI("在Wifi下显示"),
    NEVER("不显示"),
}