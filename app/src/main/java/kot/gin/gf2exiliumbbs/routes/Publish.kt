package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.EmojiPickerDialog
import kot.gin.gf2exiliumbbs.enums.PublishType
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
}