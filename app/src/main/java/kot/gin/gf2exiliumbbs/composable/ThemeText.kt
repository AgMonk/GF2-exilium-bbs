package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.retrofit.response.theme.ThemeInfo

/**
 * 话题文本，根据话题是否为活动话题，显示不同的颜色
 */
@Composable
fun ThemeText(theme: ThemeInfo, onNav: (Route.Theme) -> Unit) {
    Text(
        "#${theme.name}",
        color = if (theme.active) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.clickable { onNav(Route.Theme(theme.id)) }
    )
}

@Composable
fun ThemeRow(themes: List<ThemeInfo>, onNav: (Route.Theme) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        themes.forEach { ThemeText(theme = it, onNav = onNav) }
    }
}

