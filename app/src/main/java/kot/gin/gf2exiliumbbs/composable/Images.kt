package kot.gin.gf2exiliumbbs.composable

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.viewModel.ThumbnailViewModel
import kotlinx.coroutines.launch
import java.net.SocketException
import java.net.SocketTimeoutException

@Composable
fun ContentImage(url: String, modifier: Modifier = Modifier, onClickImage: (String) -> Unit) {
    Box(modifier = Modifier.clickable { onClickImage(url) }) {
//        SubcomposeAsyncImage(model = url, contentDescription = "正文图", loading = { LoadingSop(80.dp) }, modifier = modifier)
        ThumbnailImage(url, modifier = modifier, { LoadingSop(64.dp) })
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
    var retryCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    // 页面加载时自动获取缩略图
    LaunchedEffect(Unit) {
        thumbnailUrl = viewModel.thumbnail(url)
        loading = false
    }

    if (loading) {
        loading()
    } else {
        SubcomposeAsyncImage(
            model = "$thumbnailUrl?retryCount=$retryCount",
            contentDescription = "缩略图",
            loading = { loading() },
            modifier = modifier,
            onError = { err ->
                val result = err.result
                val throwable = result.throwable
                throwable.printStackTrace()
                if (throwable is SocketTimeoutException || throwable is SocketException) {
                    System.err.println("缩略图获取失败执行重试")
                    //重试请求
                    retryCount++
                } else {
                    System.err.println("缩略图获取失败: $thumbnailUrl")
                    throwable.printStackTrace()
                    scope.launch {
                        loading = true
                        thumbnailUrl = viewModel.thumbnail(url, skipCache = true)
                        retryCount = 0
                        loading = false
                    }
                }
            })
    }

}