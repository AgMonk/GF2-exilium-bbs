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
        ThumbnailImage(url, modifier = modifier, loading = { LoadingSop(64.dp) })
    }
}

@Composable
fun ThumbnailImage(url: String, modifier: Modifier = Modifier, loading: @Composable () -> Unit) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = "图片",
        loading = { loading() },
        modifier = modifier,
    )
}
