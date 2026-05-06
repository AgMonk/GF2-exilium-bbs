package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * 头像+头像框
 */
@Composable
fun Avatar(size: Dp = 32.dp, avatar: String, frame: String? = null) {
    Box {
        AsyncImage(
            model = avatar, contentDescription = "头像", modifier = Modifier
                .clip(CircleShape)
                .size(size)
        )
        frame?.takeIf { it.isNotEmpty() }?.let {
            AsyncImage(
                model = it, contentDescription = "头像框", modifier = Modifier.size(size)
            )
        }
    }
}