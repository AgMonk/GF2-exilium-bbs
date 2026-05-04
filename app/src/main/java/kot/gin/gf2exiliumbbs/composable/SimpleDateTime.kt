package kot.gin.gf2exiliumbbs.composable

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.ui.theme.blue
import kot.gin.gf2exiliumbbs.ui.theme.green
import kot.gin.gf2exiliumbbs.ui.theme.orange
import kot.gin.gf2exiliumbbs.ui.theme.red
import java.time.Duration
import java.time.ZonedDateTime
import java.util.Locale
import kotlin.time.DurationUnit
import kotlin.time.toKotlinDuration

@Composable
fun SimpleDateTime(zdt: ZonedDateTime) {
    val now = ZonedDateTime.now()
    // 根据zdt与当前时间的差距显示不同的文字内容和颜色

    val duration = Duration.between(zdt, now).toKotlinDuration()

    val minutes = duration.toInt(DurationUnit.MINUTES)
    val hours = duration.toInt(DurationUnit.HOURS)
    val days = duration.toDouble(DurationUnit.DAYS)
    val weeks = duration.toDouble(DurationUnit.DAYS) / 7
    val months = duration.toDouble(DurationUnit.DAYS) / 30

    val modifier = Modifier.graphicsLayer { alpha = 0.6f }
    when {
        hours < 1 -> Text("${minutes}分钟前", color = green, modifier = Modifier.graphicsLayer { alpha = 0.6f })
        days < 3 -> Text("${hours}小时前", color = blue, modifier = modifier)
        weeks < 2 -> Text(String.format(Locale.CHINA, "%.1f天前", days), color = orange, modifier = modifier)
        months < 2 -> Text(String.format(Locale.CHINA, "%.1f周前", weeks), color = orange, modifier = modifier)
        else -> Text(SIMPLE_DATE_TIME_FORMATTER.format(zdt), color = red, modifier = modifier)
    }

}