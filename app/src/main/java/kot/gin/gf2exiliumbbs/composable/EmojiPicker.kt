package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.database.entity.EmojiItemE
import kot.gin.gf2exiliumbbs.viewModel.EmojiViewModel

/**
 * 表情包选择器弹窗
 * @param onDismiss 关闭回调
 * @param onEmojiSelected 选择表情回调，返回表情URL
 */
@Composable
fun EmojiPickerDialog(
    onDismiss: () -> Unit,
    onEmojiSelected: (String) -> Unit
) {
    val viewModel: EmojiViewModel = viewModel()
    val topByUsage by viewModel.topEmojisByUsage.observeAsState(listOf())
    val topByTime by viewModel.topEmojisByTime.observeAsState(listOf())
    val allEnabledEmojis by viewModel.allEnabledEmojis.observeAsState(listOf())

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(0.95f)) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .height(250.dp)
            ) {
                Text("选择表情", fontSize = 20.sp, modifier = Modifier.padding(bottom = 8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                // 使用TabRowPager实现标签页
                TabRowPager(
                    tabList = listOf(
                        TabInfo(text = "使用最多") {
                            EmojiGrid(
                                emojis = topByUsage.map { EmojiItemE(-1, it.imageUrl, "", -1) },
                                onEmojiClick = { emoji ->
                                    viewModel.recordEmojiUsage(emoji.url)
                                    onEmojiSelected(emoji.url)
                                    onDismiss()
                                }
                            )
                        },
                        TabInfo(text = "最近使用") {
                            EmojiGrid(
                                emojis = topByTime.map { EmojiItemE(-1, it.imageUrl, "", -1) },
                                onEmojiClick = { emoji ->
                                    viewModel.recordEmojiUsage(emoji.url)
                                    onEmojiSelected(emoji.url)
                                    onDismiss()
                                }
                            )
                        },
                        TabInfo(text = "已启用") {
                            EmojiGrid(
                                emojis = allEnabledEmojis,
                                onEmojiClick = { emoji ->
                                    viewModel.recordEmojiUsage(emoji.url)
                                    onEmojiSelected(emoji.url)
                                    onDismiss()
                                }
                            )
                        }
                    ),
                )
            }
        }
    }
}

/**
 * 表情包网格
 */
@Composable
private fun EmojiGrid(
    emojis: List<EmojiItemE>,
    onEmojiClick: (EmojiItemE) -> Unit
) {
    if (emojis.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无表情数据", fontSize = 16.sp)
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(emojis) { emoji ->
                SubcomposeAsyncImage(
                    imageLoader = App.INSTANCE.emojiImageLoader,
                    model = emoji.url,
                    contentDescription = emoji.description,
                    loading = { LoadingSop(40.dp) },
                    modifier = Modifier
                        .size(60.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .clickable {
                            onEmojiClick(emoji)
                        }
                )
            }
        }
    }
}
