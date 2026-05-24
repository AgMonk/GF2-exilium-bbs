package kot.gin.gf2exiliumbbs.utils

import android.annotation.SuppressLint
import android.content.Intent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.composable.ContentImage
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

/**
 * 渲染一段HTML代码
 * @param html String
 * @param textStyle TextStyle?
 */
@Composable
fun HtmlText(
    html: String,
    textStyle: TextStyle = TextStyle(),
    onClickImage: (String) -> Unit = {},
    onClickLink: (String) -> Unit = {}
) {
    val document = Jsoup.parse(html).body()
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
        SelectionContainer {
            NodesRender(
                elements = document.childNodes(),
                textStyle = textStyle,
                onClickImage = onClickImage, onClickLink = onClickLink
            )
        }
    }
}

/**
 * 外层设置的文字style
 * @param node Node
 * @param textStyle TextStyle?
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NodeRender(node: Node, textStyle: TextStyle = TextStyle(), onClickImage: (String) -> Unit, onClickLink: (String) -> Unit) {
    val context = LocalContext.current
    if (node is TextNode) {
        Text(node.text(), style = textStyle)
    } else if (node is Element) when (node.tagName()) {
        "p", "div", "hr", "span" -> FlowRow(itemVerticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
            NodesRender(node.childNodes(), textStyle, onClickImage = onClickImage, onClickLink = onClickLink)
        }

        "h1" -> FlowRow(itemVerticalAlignment = Alignment.Bottom) {
            NodesRender(
                node.childNodes(),
                textStyle.copy(
                    fontSize = 24.sp, fontWeight = FontWeight.Bold
                ),
                onClickImage = onClickImage, onClickLink = onClickLink
            )
        }

        "h2" -> FlowRow(itemVerticalAlignment = Alignment.Bottom) {
            NodesRender(
                node.childNodes(),
                textStyle.copy(
                    fontSize = 20.sp, fontWeight = FontWeight.Bold
                ),
                onClickImage = onClickImage, onClickLink = onClickLink
            )
        }

        "h3" -> FlowRow(itemVerticalAlignment = Alignment.Bottom) {
            NodesRender(
                node.childNodes(),
                textStyle.copy(
                    fontSize = 16.sp, fontWeight = FontWeight.Bold
                ),
                onClickImage = onClickImage, onClickLink = onClickLink
            )
        }

        "br" -> FlowRow { Text(" ", modifier = Modifier.weight(1f)) }
        "b" -> FlowRow(itemVerticalAlignment = Alignment.Bottom) {
            Box(Modifier.padding(2.dp)) {
                NodesRender(
                    node.childNodes(),
                    textStyle.copy(fontWeight = FontWeight.Bold),
                    onClickImage = onClickImage,
                    onClickLink = onClickLink
                )
            }
        }

        "th" -> FlowRow(itemVerticalAlignment = Alignment.Bottom, modifier = Modifier.border(1.dp, color = Color.Black)) {
            Box(Modifier.padding(2.dp)) {
                NodesRender(
                    node.childNodes(),
                    textStyle.copy(fontWeight = FontWeight.Bold),
                    onClickImage = onClickImage,
                    onClickLink = onClickLink
                )
            }
        }

        "td" -> FlowRow(itemVerticalAlignment = Alignment.Bottom, modifier = Modifier.border(1.dp, color = Color.Black)) {
            NodesRender(
                node.childNodes(), textStyle, onClickImage = onClickImage, onClickLink = onClickLink
            )
        }

        "strike" -> FlowRow(itemVerticalAlignment = Alignment.Bottom) {
            NodesRender(
                node.childNodes(),
                textStyle.copy(textDecoration = TextDecoration.LineThrough),
                onClickImage = onClickImage,
                onClickLink = onClickLink
            )
        }

        "u" -> FlowRow(itemVerticalAlignment = Alignment.Bottom) {
            NodesRender(
                node.childNodes(),
                textStyle.copy(textDecoration = TextDecoration.Underline), onClickImage = onClickImage, onClickLink = onClickLink,
            )
        }

        "font" -> {
            val size = node.attr("size").toIntOrNull()
            val color = node.attr("color").takeIf { it.isNotEmpty() }?.toColorInt()?.let { Color(it) }
            val style = HtmlStyle(node.attr("style"))
            val newTextStyle = textStyle.copy(
                fontSize = size?.em ?: textStyle.fontSize,
                color = color ?: textStyle.color,
            )
            val modifier = style.backgroundColor?.let { Modifier.background(it) } ?: Modifier
            println("style.backgroundColor = ${style.backgroundColor}")
            FlowRow(itemVerticalAlignment = Alignment.Bottom, modifier = modifier) {
                NodesRender(
                    node.childNodes(), newTextStyle, onClickImage = onClickImage, onClickLink = onClickLink
                )
            }
        }

        "table" -> HtmlTable(node, textStyle, onClickImage = onClickImage, onClickLink = onClickLink)

        "a" -> {
            Text(
                text = node.text(),
                style = textStyle.copy(color = Color.Blue),
                modifier = Modifier.clickable(node.attr("href").isNotEmpty()) {
                    //                context.startActivity(Intent(Intent.ACTION_VIEW, node.attr("href").toUri()))
                    onClickLink(node.attr("href"))
                })
        }

        "img" -> {
            val url = node.attr("src")
            when {
                node.hasClass("emoji") -> SubcomposeAsyncImage(
                    imageLoader = App.INSTANCE.emojiImageLoader,
                    model = url,
                    contentDescription = "表情包",
                    loading = { LoadingSop(64.dp) },
                    modifier = Modifier.size(64.dp)
                )

                else -> {
                    // 根据策略决定：显示图片 或 显示占位
                    if (MMKVPreference.contentImageShow) {
                        ContentImage(url, onClickImage = onClickImage)
                    } else {
                        // 显示占位图
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onClickImage(url) }) {
                            Icon(Icons.Filled.Image, contentDescription = "占位图", modifier = Modifier.size(80.dp))
                            Text("点击预览")
                        }

                    }
                }
                // else -> Text(node.toString(), style = textStyle)
            }
        }

        "iframe" -> {
            val httpUrl = node.attr("src").toHttpUrlOrNull()
            when (httpUrl?.host) {
                "player.bilibili.com" -> BilibiliIframe(httpUrl)

                else -> Text(node.toString(), style = textStyle)
            }
        }

        else -> Text(node.toString(), style = textStyle)
    }

}

@Composable
fun NodesRender(
    elements: List<Node>,
    textStyle: TextStyle = TextStyle(),
    onClickImage: (String) -> Unit,
    onClickLink: (String) -> Unit
) =
    elements.forEach { NodeRender(it, textStyle, onClickImage = onClickImage, onClickLink = onClickLink) }

@Composable
fun HtmlTable(tableElement: Element, textStyle: TextStyle, onClickImage: (String) -> Unit, onClickLink: (String) -> Unit) {
    // 所有行
    val lines = tableElement.select("tr")
    // 移除表格中的所有换行
    lines.removeAll { it.tagName() == "br" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Black)
    ) {

        for ((rowIndex, tr) in lines.withIndex()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .width(IntrinsicSize.Min)
                    .border(0.5.dp, Color.LightGray)

            ) {
                val cells = tr.children().toList()
                for ((cellIndex, cell) in cells.withIndex()) {
                    val isHeader = cell.tagName() == "th"

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            //                            .wrapContentWidth()
                            .border(0.5.dp, Color.LightGray)
                            .padding(4.dp)
                    ) {
                        NodesRender(
                            cell.childNodes(),
                            if (isHeader) textStyle.copy(fontWeight = FontWeight.Bold) else textStyle,
                            onClickImage = onClickImage, onClickLink = onClickLink
                        )
                    }
                }
            }
        }
    }

}

/**
 * 渲染Bilibili视频
 * @param url 视频URL
 */
@Composable
private fun BilibiliIframe(url: HttpUrl) {
    val context = LocalContext.current
    val bvId = url.queryParameter("bvid")
    if (bvId.isNullOrBlank()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("识别错误", style = TextStyle(color = MaterialTheme.colorScheme.error))
        }
        return
    }
    val html = """
        <iframe src="$url" scrolling="no" 
                    frameborder="no" 
                    framespacing="0" 
                    allowfullscreen="true"/>
    """.trimIndent()
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    @SuppressLint("SetJavaScriptEnabled")
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            try {
                // 构建 B 站视频的 URL Scheme
                val intent = Intent(Intent.ACTION_VIEW, "bilibili://video/$bvId".toUri())
                context.startActivity(intent)
            } catch (e: Exception) {
                // 如果未安装 B 站 App，跳转失败，可以打开网页版作为降级方案
                val fallbackIntent = Intent(Intent.ACTION_VIEW, "https://www.bilibili.com/video/$bvId".toUri())
                context.startActivity(fallbackIntent)
            }
        }) {
            Text("跳转 B 站 App")
        }
    }

}

class HtmlStyle() {
    var attributes = mutableMapOf<String, String>()

    val backgroundColor: Color?
        get() {
            val color = attributes["background-color"]
            return if (color.isNullOrEmpty()) null
            else {
                val values = color.substringAfter("(").substringBefore(")").split(",").map { it.trim() }
                if (values.size > 1) {
                    Color(
                        red = values.getOrNull(0)?.toIntOrNull() ?: 0,
                        green = values.getOrNull(1)?.toIntOrNull() ?: 0,
                        blue = values.getOrNull(2)?.toIntOrNull() ?: 0,
                        alpha = values.getOrNull(3)?.toIntOrNull() ?: 0xFF
                    )
                } else null
            }
        }


    constructor(styleString: String) : this() {
        styleString.split(";").map { it.trim() }.forEach { attr ->
            val kv = attr.split(":")
            val key = kv[0].trim()
            val value = kv.getOrNull(1)?.trim()
            if (!value.isNullOrEmpty()) {
                attributes[key] = value
            }
        }
    }
}