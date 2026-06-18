package kot.gin.gf2exiliumbbs.network.response

/**
 * 自定义表情分组导入/导出、订阅更新共用的 JSON 结构
 *
 * 示例：
 * ```json
 * {
 *   "name": "分组名",
 *   "prefix": "prefix",
 *   "emojis": [
 *     { "name": "表情名", "imageUrl": "https://..." }
 *   ]
 * }
 * ```
 */
class CustomEmojiGroupJson {
    var name: String = ""
    var prefix: String = ""
    var emojis: List<Emoji> = emptyList()
}

class Emoji {
    var name: String = ""
    var imageUrl: String = ""
}
