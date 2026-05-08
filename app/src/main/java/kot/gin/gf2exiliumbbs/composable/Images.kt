package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage

@Composable
fun ContentImage(url: String, modifier: Modifier = Modifier, onClickImage: (String) -> Unit) {
    Box(modifier = Modifier.clickable { onClickImage(url) }) {
        SubcomposeAsyncImage(model = url, contentDescription = "正文图", loading = { LoadingSop(80.dp) }, modifier = modifier)
    }
}