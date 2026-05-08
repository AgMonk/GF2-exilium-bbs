package kot.gin.gf2exiliumbbs.composable

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.viewModel.ThumbnailViewModel

@Composable
fun ContentImage(url: String, modifier: Modifier = Modifier, onClickImage: (String) -> Unit) {
    Box(modifier = Modifier.clickable { onClickImage(url) }) {
        SubcomposeAsyncImage(model = url, contentDescription = "正文图", loading = { LoadingSop(80.dp) }, modifier = modifier)
    }
}

/**
 * 使用公开API获取缩略图，节省流量
 */
@Composable
fun ThumbnailImage(url: String, modifier: Modifier = Modifier, loading: @Composable () -> Unit) {
    val viewModel: ThumbnailViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    var loading by remember { mutableStateOf(true) }
    var thumbnailUrl by remember { mutableStateOf("") }

    // 页面加载时自动获取缩略图
    LaunchedEffect(Unit) {
        thumbnailUrl = viewModel.thumbnail(url)
        loading = false
    }

    if (loading) {
        loading()
    } else {
        SubcomposeAsyncImage(model = thumbnailUrl, contentDescription = "缩略图", loading = { loading() }, modifier = modifier)
    }

}