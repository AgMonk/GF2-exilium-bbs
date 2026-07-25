package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.utils.downloadManager
import kot.gin.gf2exiliumbbs.utils.enqueue
import kot.gin.gf2exiliumbbs.viewModel.PublishViewModel
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private fun getOriginalImageUrl(url: String): String {
    val httpUrl = url.toHttpUrlOrNull() ?: return url
    val builder = httpUrl.newBuilder()
    httpUrl.queryParameterNames.forEach { param ->
        if (param.startsWith("x-oss-process") ||
            param.startsWith("w_") ||
            param.startsWith("h_") ||
            param == "quality"
        ) {
            builder.removeAllQueryParameters(param)
        }
    }
    return builder.build().toString()
}

/**
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagePreview(route: Route.ImagePreview, onNav: (Route) -> Unit) {
    var rotation by remember { mutableFloatStateOf(0f) }
    var scale by remember { mutableFloatStateOf(1f) }
    var dragOffsetX by remember { mutableFloatStateOf(0F) }
    var dragOffsetY by remember { mutableFloatStateOf(0F) }
    val viewModel: PublishViewModel = viewModel()

    val originalUrl = getOriginalImageUrl(route.url)

    // 从 LiveData 中观察收藏状态
    val favoriteImages by viewModel.favoriteImages.observeAsState(listOf())
    val isFavorited = favoriteImages.any { it.imageUrl == route.url }


    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(title = {
            Text("图片预览")
        }, actions = {
            IconButton(onClick = {
                rotation -= 90f
            }) {
                Icon(Icons.AutoMirrored.Filled.RotateLeft, contentDescription = "向左旋转")
            }

            IconButton(onClick = {
                rotation += 90f
            }) {
                Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = "向右旋转")
            }

            IconButton(onClick = {
                rotation = 0f
                scale = 1f
                dragOffsetX = 0f
                dragOffsetY = 0f
            }) {
                Icon(Icons.Filled.Refresh, contentDescription = "重置")
            }
            IconButton(onClick = {
                App.INSTANCE.downloadManager.enqueue(originalUrl, dir = "gf2exiliumbbs/images")
                toast("下载已开始")
            }) {
                Icon(Icons.Filled.Download, contentDescription = "下载原图")
            }

            // 收藏/取消收藏按钮
            IconButton(onClick = {
                if (isFavorited) {
                    viewModel.removeFavoriteImage(originalUrl)
                } else {
                    viewModel.addFavoriteImage(originalUrl)
                }
            }) {
                Icon(
                    if (isFavorited) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorited) "取消收藏" else "收藏"
                )
            }
        })
    }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .background(color = MaterialTheme.colorScheme.onBackground)
                .fillMaxSize()
                .pointerInput(Unit) {
                    // 手势
                    detectTransformGestures { _, dragAmount, zoom, rotationChange ->
                        // 缩放大小
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        // 旋转角度
                        rotation += rotationChange

                        //拖动位置
                        dragOffsetX += dragAmount.x
                        dragOffsetY += dragAmount.y
                    }
                }
        ) {
            SubcomposeAsyncImage(
                model = originalUrl,
                contentDescription = "全屏预览图",
                loading = { LoadingSop(120.dp) },
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(dragOffsetX.toInt(), dragOffsetY.toInt()) }
                    .graphicsLayer(
                        rotationZ = rotation, scaleX = scale, scaleY = scale
                    ),
                contentScale = ContentScale.Fit)
        }
    }
}