package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems

/**
 * 封装Loading动画及报错信息的LazyColumn
 */
@Composable
fun <T : Any> LoadingLazyColumn(
    modifier: Modifier = Modifier,
    lazyPagingItems: LazyPagingItems<T>?,
    state: LazyListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() },
    content: @Composable (data: T, index: Int) -> Unit
) {
    val loadState = lazyPagingItems?.loadState ?: return

    if (loadState.refresh is LoadState.Loading) {
        // 正在刷新或为首次请求
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LoadingSop(128.dp)
        }
    } else if (loadState.refresh is LoadState.Error) {
        // 刷新失败
        Box(
            modifier = modifier
                .fillMaxSize()
                .clickable { lazyPagingItems.retry() }, contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Filled.WarningAmber, contentDescription = "警告信息")
                Text((loadState.refresh as LoadState.Error).error.message ?: "")
            }
        }
    } else {
        // 列表
        LazyColumn(modifier = modifier, state = state) {
            items(lazyPagingItems.itemCount) { index ->
                content(lazyPagingItems[index]!!, index)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp), horizontalArrangement = Arrangement.Center
                ) {
                    when (loadState.append) {
                        is LoadState.Loading -> LoadingSop(64.dp)
                        is LoadState.Error -> {
                            val msg = (loadState.append as? LoadState.Error)?.error?.message ?: ""
                            Text(
                                text = "加载失败, 点击重试: $msg",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { lazyPagingItems.retry() })
                        }

                        else -> Text(text = "没有更多了")
                    }
                }
            }

        }
    }
}