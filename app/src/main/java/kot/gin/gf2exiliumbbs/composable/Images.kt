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
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.viewModel.ThumbnailViewModel
import kotlinx.coroutines.launch
import java.net.SocketException
import java.net.SocketTimeoutException

@Composable
fun ContentImage(url: String, modifier: Modifier = Modifier, onClickImage: (String) -> Unit) {
    Box(modifier = Modifier.clickable { onClickImage(url) }) {
        //        SubcomposeAsyncImage(model = url, contentDescription = "正文图", loading = { LoadingSop(80.dp) }, modifier = modifier)
        ThumbnailImage(url, modifier = modifier, { LoadingSop(64.dp) }, useThumbnail = MMKVPreference.contentImageUseThumbnail)
    }
}

/**
 * 使用公开API获取缩略图，节省流量
 * @param url 原始图片URL
 * @param modifier 修饰符
 * @param loading 加载中的显示组件
 * @param useThumbnail 是否使用缩略图
 */
@Composable
fun ThumbnailImage(url: String, modifier: Modifier = Modifier, loading: @Composable () -> Unit, useThumbnail: Boolean = true) {
    val viewModel: ThumbnailViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    var loadingState by remember(url) { mutableStateOf(true) }
    var imageUrl by remember(url) { mutableStateOf(if (useThumbnail) "" else url) }
    var retryCount by remember(url) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    // 页面加载时自动获取缩略图，url变化时重新获取
    LaunchedEffect(url) {
        imageUrl = if (useThumbnail) {
            viewModel.thumbnail(url)
        } else {
            url
        }
        loadingState = false
    }

    if (loadingState) {
        loading()
    } else {
        SubcomposeAsyncImage(
            model = "$imageUrl?retryCount=$retryCount",
            contentDescription = if (useThumbnail) "缩略图" else "图片",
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
                    System.err.println("图片获取失败: $imageUrl")
                    throwable.printStackTrace()
                    scope.launch {
                        loadingState = true
                        if (useThumbnail) {
                            imageUrl = viewModel.thumbnail(url, skipCache = true)
                        } else {
                            imageUrl = url
                        }
                        retryCount = 0
                        loadingState = false
                    }
                }
            })
    }
}