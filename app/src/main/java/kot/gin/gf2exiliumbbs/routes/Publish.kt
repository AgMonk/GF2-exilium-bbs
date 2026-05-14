package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.EmojiPickerDialog
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.enums.UploadStatus
import kot.gin.gf2exiliumbbs.viewModel.ImageUploadTask
import kot.gin.gf2exiliumbbs.viewModel.PublishViewModel
import kot.gin.gf2exiliumbbs.viewModel.RefreshViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishRoute(route: Route.Publish, onNav: (Route) -> Unit, onBack: () -> Unit) {
    val viewModel = viewModel<PublishViewModel>()

    val publishCategories by viewModel.publishCategoryDataSource.also { it.firstQuery() }.data.observeAsState(listOf())
    // 发布主题的版面
    val category = publishCategories.firstOrNull { it.id == route.categoryId }
    // 正文
    val content by viewModel.content.observeAsState("")
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    var emojiPickerVisible by remember { mutableStateOf(false) }
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }

    val refreshViewModel: RefreshViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)

    // 图片选择器
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
        onResult = { uris -> viewModel.selectAndCopyImages(uris) }
    )

    // 上传列表弹窗状态
    var uploadListVisible by remember { mutableStateOf(false) }
    val uploadTasks by viewModel.uploadTasks.observeAsState(listOf())

    // 页面加载时自动获取焦点
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = {
                when (route.type) {
                    PublishType.TOPIC_NEW -> Text("发布主题: ${category?.name}")
                    PublishType.TOPIC_UPDATE -> Text("修改主题")
                    PublishType.COMMENT_NEW -> Text("发布回复")
                    PublishType.COMMENT_SUB -> Text("回复楼中楼")
                }
            },
            //  右侧菜单按钮
            actions = {
                IconButton(onClick = {
                    scope.launch {
                        when (route.type) {
                            PublishType.TOPIC_NEW -> toastDev("发布主题: ${category?.name}")
                            PublishType.TOPIC_UPDATE -> toastDev("修改主题")
                            PublishType.COMMENT_NEW -> {
                                viewModel.commentReply(route.topicId!!)
                                refreshViewModel.triggerRefresh(route.type)
                                onBack()
                            }

                            PublishType.COMMENT_SUB -> {
                                viewModel.commentReply(
                                    route.topicId!!,
                                    route.commentId!!,
                                    route.commentSubId ?: 0
                                )
                                refreshViewModel.triggerRefresh(route.type)
                                onBack()
                            }
                        }

                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "提交按钮")
                }
            })
    }, bottomBar = {
        BottomAppBar() {
            // 图片选择按钮
            IconButton(onClick = {
                // 不能使用 image/* 否则无法获取文件原文件名
                imagePickerLauncher.launch("*/*")
            }) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "上传图片")
            }

            // 上传列表按钮
            IconButton(onClick = { uploadListVisible = true }) {
                Icon(Icons.Filled.List, contentDescription = "上传列表")
            }

            // 表情包按钮
            IconButton(onClick = { emojiPickerVisible = true }) {
                Icon(Icons.Filled.EmojiEmotions, contentDescription = "表情")
            }
        }
    }

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            TextField(
                value = textFieldValue,
                onValueChange = { newValue ->
                    textFieldValue = newValue
                    viewModel.content.postValue(newValue.text)
                },
                label = { Text("正文") },
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester)
            )
        }
    }

    // 表情包选择器弹窗
    if (emojiPickerVisible) {
        EmojiPickerDialog(
            onDismiss = { emojiPickerVisible = false },
            onEmojiSelected = { emojiUrl ->
                // 在光标当前位置插入表情HTML标签
                val emojiHtml = "<img class='emoji' src='$emojiUrl' />"
                val selection = textFieldValue.selection
                val start = selection.start
                val end = selection.end

                // 在光标位置插入表情
                val before = textFieldValue.text.substring(0, start)
                val after = textFieldValue.text.substring(end)
                val newText = "$before$emojiHtml$after"

                // 更新文本和光标位置（光标移到插入内容之后）
                val newCursorPos = start + emojiHtml.length
                textFieldValue = TextFieldValue(
                    text = newText,
                    selection = TextRange(newCursorPos)
                )
                viewModel.content.postValue(newText)
            }
        )
    }

    // 上传列表弹窗
    if (uploadListVisible) {
        UploadListDialog(
            tasks = uploadTasks,
            onDismiss = { uploadListVisible = false },
            onRetry = { index -> viewModel.retryFailedTask(index) },
            onRemove = { index -> viewModel.removeUploadTask(index) }
        )
    }
}

/**
 * 上传列表弹窗
 */
@Composable
fun UploadListDialog(
    tasks: List<ImageUploadTask>,
    onDismiss: () -> Unit,
    onRetry: (Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("上传列表 (${tasks.size})")
        },
        text = {
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无上传任务")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(tasks) { index, task ->
                        UploadTaskItem(
                            task = task,
                            onRetry = { onRetry(index) },
                            onRemove = { onRemove(index) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}

/**
 * 上传任务列表项
 */
@Composable
fun UploadTaskItem(
    task: ImageUploadTask,
    onRetry: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // 文件名
                Text(
                    text = task.displayName,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 状态和大小
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 状态图标和文字
                    when (task.status) {
                        UploadStatus.QUEUED -> {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "排队中",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "排队中",
                                color = Color.Gray
                            )
                        }

                        UploadStatus.UPLOADING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "上传中...",
                                color = Color.Blue
                            )
                        }

                        UploadStatus.SUCCESS -> {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "已上传",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Green
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "已上传",
                                color = Color.Green
                            )
                        }

                        UploadStatus.FAILED -> {
                            Icon(
                                Icons.Filled.Error,
                                contentDescription = "上传失败",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Red
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "失败",
                                color = Color.Red
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 文件大小
                    Text(
                        text = "${task.fileSizeKB} KB",
                        color = Color.Gray
                    )
                }

                // 错误信息
                if (task.status == UploadStatus.FAILED && !task.errorMessage.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.errorMessage ?: "",
                        color = Color.Red,
                        maxLines = 2
                    )
                }
            }

            // 操作按钮
            Row {
                if (task.status == UploadStatus.FAILED) {
                    IconButton(onClick = onRetry, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "重试",
                            tint = Color.Blue
                        )
                    }
                }

                if (task.status == UploadStatus.QUEUED || task.status == UploadStatus.FAILED) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "移除",
                            tint = Color.Gray
                        )
                    }
                }
            }
        }
    }
}