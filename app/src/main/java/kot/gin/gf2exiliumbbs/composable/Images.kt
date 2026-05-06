package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev

@Composable
fun ContentImage(url: String, modifier: Modifier = Modifier) {
    Box(modifier = Modifier.clickable { App.toastDev("打开图片预览") }) {
        SubcomposeAsyncImage(model = url, contentDescription = "正文图", loading = { LoadingSop(80.dp) }, modifier = modifier)
    }
}