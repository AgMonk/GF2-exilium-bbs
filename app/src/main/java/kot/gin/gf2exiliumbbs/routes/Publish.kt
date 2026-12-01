package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import android.view.WindowManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.EmojiPickerDialog
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.database.entity.FavoriteImage
import kot.gin.gf2exiliumbbs.database.entity.GF2HotTheme
import kot.gin.gf2exiliumbbs.database.entity.GF2PublishCategory
import kot.gin.gf2exiliumbbs.enums.PublishType
import kot.gin.gf2exiliumbbs.enums.UploadStatus
import kot.gin.gf2exiliumbbs.viewModel.ImageUploadTask
import kot.gin.gf2exiliumbbs.viewModel.PublishViewModel
import kot.gin.gf2exiliumbbs.viewModel.RefreshViewModel
import kot.gin.retrofit.enums.TopicDeclare
import kot.gin.retrofit.parameter.publish.TopicPublishForm
import kot.gin.retrofit.parameter.vote.VoteAdd
import kot.gin.retrofit.response.draft.DraftInfo
import kot.gin.retrofit.response.theme.ThemeInfo
import kotlinx.coroutines.launch

/**
 * 在当前光标位置插入文本
 */
fun TextFieldValue.insert(insertText: String): TextFieldValue {

    val start = selection.start
    val end = selection.end
    // 在光标位置插入文本
    val before = text.substring(0, start)
    val after = text.substring(end)
    val newText = "$before$insertText$after"

    // 更新文本和光标位置（光标移到插入内容之后）
    val newCursorPos = start + insertText.length
    return TextFieldValue(
        text = newText,
        selection = TextRange(newCursorPos)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishRoute(route: Route.Publish, onNav: (Route) -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    // ViewModel及挂载数据
    val viewModel = viewModel<PublishViewModel>()
    val refreshViewModel: RefreshViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    val uploadTasks by viewModel.uploadTasks.collectAsStateWithLifecycle()
    val publishCategories by viewModel.publishCategoryList.observeAsState(listOf())

    // Loading状态
    val isLoading by viewModel.loading.observeAsState(false)

    // 焦点请求器: 正文
    val contentFocusRequester = remember { FocusRequester() }

    // 表单数据:标题
    var titleValue by remember { mutableStateOf(TextFieldValue("")) }
    // 表单数据:正文
    var contentValue by remember { mutableStateOf(TextFieldValue("")) }
    // 表单数据:创作声明
    var declare by remember { mutableStateOf(TopicDeclare.FORBIDDEN) }
    // 表单数据:参与话题
    var themeInfo by remember { mutableStateOf(listOf<GF2HotTheme>()) }
    // 表单数据:包含AI生成内容
    var hasAi by remember { mutableStateOf(false) }

    // 版面选择状态
    var selectedCategoryId by remember { mutableStateOf(route.categoryId) }
    var categoryPickerVisible by remember { mutableStateOf(false) }

    // 弹窗状态:表情包
    var emojiPickerVisible by remember { mutableStateOf(false) }
    // 弹窗状态:上传图片
    var uploadListVisible by remember { mutableStateOf(false) }
    // 弹窗状态:收藏图片
    var favoriteImagesVisible by remember { mutableStateOf(false) }
    // 弹窗状态:B站视频嵌入
    var bilibiliVideoVisible by remember { mutableStateOf(false) }
    var bilibiliBvid by remember { mutableStateOf("") }
    // 弹窗状态:创作声明
    var declarePickerVisible by remember { mutableStateOf(false) }
    // 弹窗状态:话题选择
    var themePickerVisible by remember { mutableStateOf(false) }

    // 投票配置状态
    var voteConfig by remember { mutableStateOf<List<VoteAdd>?>(null) }
    var voteConfigVisible by remember { mutableStateOf(false) }

    // 草稿相关状态
    var draftListVisible by remember { mutableStateOf(false) }
    val draftList by viewModel.draftList.observeAsState(emptyList())
    val currentDraftId by viewModel.currentDraftId.observeAsState()

    // 图片选择器
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
        onResult = { uris ->
            viewModel.selectAndCopyImages(uris)
            uploadListVisible = true
        }
    )

    // 页面加载时自动获取焦点
    LaunchedEffect(Unit) {
        contentFocusRequester.requestFocus()

        if (route.type == PublishType.TOPIC_UPDATE && route.topicId != null) {
            // 加载主题详情并填充表单
            val detail = viewModel.loadTopicDetail(route.topicId)
            if (detail != null) {
                titleValue = TextFieldValue(detail.title)
                contentValue = TextFieldValue(detail.content.replace("<br/>", "\n"))
                declare = detail.declare
                themeInfo = detail.themeInfo.map { GF2HotTheme(it) }
                selectedCategoryId = detail.categoryId
                // hasAi为Int状态值(0=无,1=声明,2=疑似,3=判定)，编辑表单仅还原"已声明"状态
                hasAi = detail.hasAi == 1
                // 将原图片添加到上传任务列表（标记为已上传状态）
                detail.picList?.forEach { imageUrl ->
                    uploadTasks.let { currentTasks ->
                        if (!currentTasks.any { it.imageUrl == imageUrl }) {
                            viewModel.addExistingImage(imageUrl)
                        }
                    }
                }
            }
        }

        // 从路由参数加载草稿
        val draftId = route.draftId
        if (draftId != null) {
            scope.launch {
                val draft = viewModel.loadDraftDetail(draftId)
                if (draft != null) {
                    titleValue = TextFieldValue(draft.title)
                    contentValue = TextFieldValue(draft.content)
                    declare = draft.declare
                    // 加载话题信息（如果有）
                    themeInfo = draft.themeInfo?.map { GF2HotTheme(it) } ?: emptyList()
                    // 加载投票配置（如果有）
                    voteConfig = draft.voteInfo
                    // hasAi为Int状态值(0=无,1=声明,2=疑似,3=判定)，仅还原"已声明"状态
                    hasAi = draft.hasAi == 1
                }
            }
        }

        // 加载回复草稿（仅针对回复类型）
        if (route.type == PublishType.COMMENT_NEW || route.type == PublishType.COMMENT_SUB) {
            val replyDraftContent = viewModel.loadReplyDraftContent(
                topicId = route.topicId!!,
                commentId = route.commentId ?: 0,
                commentSubId = route.commentSubId ?: 0
            )
            if (replyDraftContent != null) {
                contentValue = TextFieldValue(replyDraftContent)
                toast("已自动加载草稿")
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    when (route.type) {
                        PublishType.TOPIC_NEW -> Text(
                            if (currentDraftId != null) "编辑草稿: ${publishCategories.firstOrNull { it.id == selectedCategoryId }?.name ?: ""}"
                            else "发布主题: ${publishCategories.firstOrNull { it.id == selectedCategoryId }?.name ?: ""}"
                        )

                        PublishType.TOPIC_UPDATE -> Text("修改主题: ${publishCategories.firstOrNull { it.id == selectedCategoryId }?.name ?: ""}")
                        PublishType.COMMENT_NEW -> Text("发布回复")
                        PublishType.COMMENT_SUB -> Text("回复楼中楼")
                    }
                },
                //  右侧菜单按钮
                actions = {
                    // 仅在发布新主题时显示保存草稿按钮
                    if (route.type == PublishType.TOPIC_NEW || route.type == PublishType.TOPIC_UPDATE) {
                        IconButton(onClick = {
                            scope.launch {
                                if (selectedCategoryId == null) {
                                    toast("请先选择版面")
                                    return@launch
                                }
                                // 保存草稿
                                viewModel.saveDraft(
                                    categoryId = selectedCategoryId!!,
                                    title = titleValue.text,
                                    content = contentValue.text,
                                    pictureList = uploadTasks.mapNotNull { it.imageUrl },
                                    themeInfo = themeInfo.map {
                                        val info = ThemeInfo()
                                        info.id = it.id
                                        info.name = it.name
                                        info
                                    },
                                    declare = declare,
                                    voteInfo = voteConfig,
                                    hasAi = hasAi,
                                )
                            }
                        }) {
                            Icon(Icons.Filled.Save, contentDescription = "保存草稿")
                        }
                    }

                    // 仅在发布新主题时显示草稿列表按钮
                    if (route.type == PublishType.TOPIC_NEW || route.type == PublishType.TOPIC_UPDATE) {
                        IconButton(onClick = {
                            draftListVisible = true
                            scope.launch {
                                viewModel.loadDraftList()
                            }
                        }) {
                            Icon(Icons.Filled.Description, contentDescription = "草稿列表")
                        }
                    }

                    // 仅在回复类型时显示暂存按钮
                    if (route.type == PublishType.COMMENT_NEW || route.type == PublishType.COMMENT_SUB) {
                        IconButton(onClick = {
                            scope.launch {
                                if (contentValue.text.isEmpty()) {
                                    toast("请输入正文")
                                    return@launch
                                }
                                viewModel.saveReplyDraft(
                                    topicId = route.topicId!!,
                                    commentId = route.commentId ?: 0,
                                    commentSubId = route.commentSubId ?: 0,
                                    content = contentValue.text
                                )
                            }
                        }) {
                            Icon(Icons.Filled.Save, contentDescription = "暂存草稿")
                        }
                    }

                    IconButton(onClick = {
                        scope.launch {
                            if (contentValue.text.isEmpty()) {
                                toast("请输入正文")
                                return@launch
                            }
                            try {
                                when (route.type) {
                                    PublishType.TOPIC_NEW -> {
                                        // 参数校验
                                        if (titleValue.text.isEmpty()) {
                                            toast("请输入标题")
                                            return@launch
                                        }


                                        viewModel.topicPublish(
                                            TopicPublishForm(
                                                categoryId = selectedCategoryId!!,
                                                title = titleValue.text,
                                                content = contentValue.text,
                                                // 已上传图片列表
                                                pictures = uploadTasks.mapNotNull { it.imageUrl },
                                                declare = declare,
                                                themeInfo = themeInfo.map {
                                                    val info = ThemeInfo()
                                                    info.id = it.id
                                                    info.name = it.name
                                                    info
                                                },
                                                vote = voteConfig,
                                                aiContent = hasAi,
                                            )
                                        )
                                        // 发布成功后清除当前草稿ID
                                        viewModel.clearCurrentDraft()
                                        // 发布成功后，获取新主题ID并导航
                                        val topicList = viewModel.getUserTopics(0)
                                        val newTopicId = topicList.firstOrNull()?.topicId
                                        refreshViewModel.triggerRefresh(route.type)
                                        onBack()
                                        if (newTopicId != null) {
                                            onNav(Route.Topic(newTopicId))
                                        }
                                    }

                                    PublishType.TOPIC_UPDATE -> {
                                        // 参数校验
                                        if (titleValue.text.isEmpty()) {
                                            toast("请输入标题")
                                            return@launch
                                        }

                                        // 获取所有图片：原本列表 + 本次上传成功的图片
                                        val newPictures = uploadTasks
                                            .filter { it.status == UploadStatus.SUCCESS && it.imageUrl != null && !it.isExistingImage }
                                            .mapNotNull { it.imageUrl }
                                        val originalPictures = uploadTasks
                                            .filter { it.isExistingImage }
                                            .mapNotNull { it.imageUrl }
                                        val allPictures = originalPictures + newPictures

                                        // 调用更新主题API
                                        viewModel.topicUpdate(
                                            TopicPublishForm(
                                                categoryId = selectedCategoryId!!,
                                                topicId = route.topicId!!,
                                                title = titleValue.text,
                                                content = contentValue.text,
                                                pictures = allPictures,
                                                declare = declare,
                                                themeInfo = themeInfo.map {
                                                    val info = ThemeInfo()
                                                    info.id = it.id
                                                    info.name = it.name
                                                    info
                                                },
                                                aiContent = hasAi,
                                            )
                                        )
                                        refreshViewModel.triggerRefresh(route.type)
                                        onBack()
                                    }

                                    PublishType.COMMENT_NEW -> {
                                        viewModel.commentReply(contentValue.text, route.topicId!!)
                                        // 发布成功后删除回复草稿
                                        viewModel.deleteReplyDraft(route.topicId, 0, 0)
                                        refreshViewModel.triggerRefresh(route.type)
                                        onBack()
                                    }

                                    PublishType.COMMENT_SUB -> {
                                        viewModel.commentReply(
                                            contentValue.text,
                                            route.topicId!!,
                                            route.commentId!!,
                                            route.commentSubId ?: 0
                                        )
                                        // 发布成功后删除回复草稿
                                        viewModel.deleteReplyDraft(route.topicId!!, route.commentId!!, route.commentSubId ?: 0)
                                        refreshViewModel.triggerRefresh(route.type)
                                        onBack()
                                    }
                                }
                            } catch (e: Exception) {
                                dLog(e.message ?: "")
                            }

                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "提交按钮")
                    }
                })
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.imePadding()
            ) {
                // 上传列表按钮（包含添加图片功能）
                IconButton(onClick = { uploadListVisible = true }) {
                    Icon(Icons.Filled.Image, contentDescription = "上传列表")
                }

                // 版面选择按钮（仅发布主题和编辑主题时显示）
                if (route.type == PublishType.TOPIC_NEW || route.type == PublishType.TOPIC_UPDATE) {
                    IconButton(onClick = { categoryPickerVisible = true }) {
                        Icon(Icons.Filled.Category, contentDescription = "选择版面")
                    }
                }

                // 表情包按钮
                IconButton(onClick = { emojiPickerVisible = true }) {
                    Icon(Icons.Filled.EmojiEmotions, contentDescription = "表情")
                }

                // 收藏图片按钮
                IconButton(onClick = { favoriteImagesVisible = true }) {
                    Icon(Icons.Filled.Favorite, contentDescription = "收藏图片")
                }

                // 插入B站视频按钮
                IconButton(onClick = { bilibiliVideoVisible = true }) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = "插入B站视频")
                }

                // 创作声明按钮（仅发布主题时显示）
                if (route.type == PublishType.TOPIC_NEW || route.type == PublishType.TOPIC_UPDATE) {
                    IconButton(onClick = { declarePickerVisible = true }) {
                        Icon(Icons.Filled.Copyright, contentDescription = "创作声明")
                    }
                }

                // 话题选择按钮（仅发布主题时显示）
                if (route.type == PublishType.TOPIC_NEW || route.type == PublishType.TOPIC_UPDATE) {
                    IconButton(onClick = { themePickerVisible = true }) {
                        Icon(Icons.Filled.Grid3x3, contentDescription = "话题")
                    }
                }

                // 投票配置按钮（仅发布新主题时显示）
                if (route.type == PublishType.TOPIC_NEW) {
                    IconButton(onClick = { voteConfigVisible = true }) {
                        Icon(Icons.Filled.BarChart, contentDescription = "投票")
                    }
                }

            }
        }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Loading状态
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSop(120.dp)
                }
            } else {
                // 表单内容
                Column(modifier = Modifier.weight(1f)) {
                    if (route.type == PublishType.TOPIC_UPDATE || route.type == PublishType.TOPIC_NEW) TextField(
                        value = titleValue,
                        onValueChange = { newValue ->
                            titleValue = newValue
                        },
                        maxLines = 1,
                        label = { Text("标题") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = contentValue,
                        onValueChange = { newValue ->
                            contentValue = newValue
                        },
                        label = { Text("正文") },
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRequester(contentFocusRequester)
                    )
                }
            }
        }
    }

    // 表情包选择器弹窗
    if (emojiPickerVisible) {
        EmojiPickerDialog(
            onDismiss = { emojiPickerVisible = false },
            onEmojiSelected = { emojiHtml ->
                // 在光标当前位置插入表情HTML标签
                contentValue = contentValue.insert(emojiHtml)
            }
        )
    }

    // 上传列表弹窗
    if (uploadListVisible) {
        UploadListDialog(
            tasks = uploadTasks,
            onDismiss = { uploadListVisible = false },
            onRetry = { index -> viewModel.retryFailedTask(index) },
            onRemove = { index -> viewModel.removeUploadTask(index) },
            onInsertImage = { imageUrl ->
                // 在光标当前位置插入图片HTML标签
                contentValue = contentValue.insert("<img src='$imageUrl' class='showImg' />")
            },
            onInsertSourceLink = { link ->
                // 在光标当前位置插入来源链接HTML标签
                contentValue = contentValue.insert(link)
            },
            onAddImages = { uris ->
                viewModel.selectAndCopyImages(uris)
            },
            imagePickerLauncher = imagePickerLauncher
        )
    }

    // 版面选择弹窗
    if (categoryPickerVisible) {
        CategoryPickerDialog(
            categories = publishCategories,
            selectedCategoryId = selectedCategoryId,
            onDismiss = { categoryPickerVisible = false },
            onConfirm = { categoryId ->
                selectedCategoryId = categoryId
                categoryPickerVisible = false
            }
        )
    }

    // 收藏图片弹窗
    if (favoriteImagesVisible) {
        FavoriteImagePickerDialog(
            viewModel = viewModel,
            onDismiss = { favoriteImagesVisible = false },
            onImageSelected = { imageUrl ->
                // 在光标当前位置插入图片HTML标签
                contentValue = contentValue.insert("<img src='$imageUrl' class='showImg' />")
                // 记录使用次数
                viewModel.useFavoriteImage(imageUrl)
            },
            onPreviewImage = { imageUrl ->
                onNav(Route.ImagePreview(imageUrl))
            }
        )
    }

    // B站视频插入弹窗
    if (bilibiliVideoVisible) {
        BilibiliVideoInputDialog(
            bvid = bilibiliBvid,
            onBvidChange = { bilibiliBvid = it },
            onDismiss = {
                bilibiliVideoVisible = false
                bilibiliBvid = ""
            },
            onConfirm = {
                val bvid = bilibiliBvid.trim()
                if (bvid.isNotEmpty()) {
                    // 在光标当前位置插入iframe标签
                    val iframeHtml =
                        "<iframe src=\"https://player.bilibili.com/player.html?page=1&high_quality=1&autoplay=0&bvid=$bvid\" allowfullscreen=\"\"/>"
                    contentValue = contentValue.insert(iframeHtml)
                    bilibiliVideoVisible = false
                    bilibiliBvid = ""
                }
            }
        )
    }

    // 创作声明弹窗
    if (declarePickerVisible) {
        DeclarePickerDialog(
            currentDeclare = declare,
            currentHasAi = hasAi,
            onDismiss = { declarePickerVisible = false },
            onConfirm = { selected, aiChecked ->
                declare = selected
                hasAi = aiChecked
                declarePickerVisible = false
            }
        )
    }

    // 话题选择弹窗
    if (themePickerVisible) {
        ThemePickerDialog(
            viewModel = viewModel,
            selectedThemes = themeInfo,
            onDismiss = { themePickerVisible = false },
            onConfirm = { selected ->
                themeInfo = selected
                themePickerVisible = false
            }
        )
    }

    // 投票配置弹窗
    if (voteConfigVisible) {
        VoteConfigDialog(
            currentConfig = voteConfig,
            onDismiss = { voteConfigVisible = false },
            onConfirm = { config ->
                voteConfig = config
                voteConfigVisible = false
            }
        )
    }

    // ========== 草稿列表弹窗 ==========
    if (draftListVisible) {
        DraftListDialog(
            draftList = draftList,
            onDismiss = { draftListVisible = false },
            onSelectDraft = { draftId ->
                scope.launch {
                    val draft = viewModel.loadDraftDetail(draftId)
                    if (draft != null) {
                        titleValue = TextFieldValue(draft.title)
                        contentValue = TextFieldValue(draft.content.replace("<br/*>".toRegex(), "\n"))
                        declare = draft.declare
                        themeInfo = draft.themeInfo?.map { GF2HotTheme(it) } ?: emptyList()
                        voteConfig = draft.voteInfo
                        // hasAi为Int状态值(0=无,1=声明,2=疑似,3=判定)，仅还原"已声明"状态
                        hasAi = draft.hasAi == 1
                    }
                    draftListVisible = false
                }
            },
            onDeleteDraft = { draftId ->
                scope.launch {
                    viewModel.deleteDraft(draftId)
                    viewModel.loadDraftList()
                }
            }
        )
    }
}

/**
 * 上传列表弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadListDialog(
    tasks: List<ImageUploadTask>,
    onDismiss: () -> Unit,
    onRetry: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onInsertImage: (String) -> Unit = {},
    onInsertSourceLink: (String) -> Unit = {},
    onAddImages: (List<android.net.Uri>) -> Unit = {},
    imagePickerLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null
) {
    // 打开弹窗时阻止屏幕自动锁定
    val activity = LocalActivity.current
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("上传列表 (${tasks.size})")
                // 添加图片按钮
                if (imagePickerLauncher != null) {
                    IconButton(onClick = {
                        // 不能使用 image/* 否则无法获取文件原文件名
                        imagePickerLauncher.launch("*/*")
                    }) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "添加图片")
                    }
                }
            }
        },
        text = {
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("暂无上传任务")
                        Spacer(modifier = Modifier.height(8.dp))
                        if (imagePickerLauncher != null) {
                            Button(onClick = {
                                imagePickerLauncher.launch("*/*")
                            }) {
                                Text("添加图片")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(tasks) { index, task ->
                        UploadTaskItem(
                            task = task,
                            onRetry = { onRetry(index) },
                            onRemove = { onRemove(index) },
                            onClick = { task.imageUrl?.let { onInsertImage(it) } },
                            onInsertSourceLink = onInsertSourceLink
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
    onRemove: () -> Unit,
    onClick: (() -> Unit)? = null,
    onInsertSourceLink: ((String) -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .then(if (onClick != null && task.status == UploadStatus.SUCCESS) Modifier.clickable { onClick() } else Modifier)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左侧图片缩略图
            Box(
                modifier = Modifier
                    .size(60.dp)
            ) {
                AsyncImage(
                    model = task.file ?: task.imageUrl,
                    contentDescription = "图片缩略图",
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 右侧信息区域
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
                                tint = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "排队中",
                                color = colorScheme.onSurfaceVariant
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
                                color = colorScheme.primary
                            )
                        }

                        UploadStatus.SUCCESS -> {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "已上传",
                                modifier = Modifier.size(16.dp),
                                tint = colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "已上传",
                                color = colorScheme.primary
                            )
                        }

                        UploadStatus.FAILED -> {
                            Icon(
                                Icons.Filled.Error,
                                contentDescription = "上传失败",
                                modifier = Modifier.size(16.dp),
                                tint = colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "失败",
                                color = colorScheme.error
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 文件大小
                    Text(
                        text = "${task.fileSizeKB} KB",
                        color = colorScheme.onSurfaceVariant
                    )
                }

                // 错误信息
                if (task.status == UploadStatus.FAILED && !task.errorMessage.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.errorMessage ?: "",
                        color = colorScheme.error,
                        maxLines = 2
                    )
                }

                // 图片来源信息
                if (task.sourceInfo != null && task.status == UploadStatus.SUCCESS) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "来源: ${task.sourceInfo.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.primary
                    )
                }
            }

            // 操作按钮
            Row {
                // 来源链接按钮（仅在识别到来源且上传成功时显示）
                if (task.sourceInfo != null && task.status == UploadStatus.SUCCESS && onInsertSourceLink != null) {
                    IconButton(
                        onClick = {
                            val link = "<p><a href=\"${task.sourceInfo.url}\" target=\"_blank\">${task.sourceInfo.title}</a></p>"
                            onInsertSourceLink(link)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Filled.Copyright,
                            contentDescription = "插入来源链接",
                            tint = colorScheme.primary
                        )
                    }
                }

                if (task.status == UploadStatus.FAILED) {
                    IconButton(onClick = onRetry, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "重试",
                            tint = colorScheme.primary
                        )
                    }
                }

                if (task.status == UploadStatus.QUEUED || task.status == UploadStatus.FAILED) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "移除",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * 收藏图片选择弹窗
 */
@Composable
fun FavoriteImagePickerDialog(
    viewModel: PublishViewModel,
    onDismiss: () -> Unit,
    onImageSelected: (String) -> Unit,
    onPreviewImage: (String) -> Unit
) {
    val favoriteImages by viewModel.favoriteImages.observeAsState(listOf())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("收藏图片 (${favoriteImages.size})")
        },
        text = {
            if (favoriteImages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无收藏图片")
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(favoriteImages.size) { index ->
                        val favorite = favoriteImages[index]
                        FavoriteImageItem(
                            favorite = favorite,
                            onClick = { onImageSelected(favorite.imageUrl) },
                            onLongClick = { onPreviewImage(favorite.imageUrl) }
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
 * 收藏图片项
 */
@Composable
fun FavoriteImageItem(
    favorite: FavoriteImage,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onClick() },
                        onLongPress = { onLongClick() }
                    )
                }
        ) {
            AsyncImage(
                model = favorite.imageUrl,
                contentDescription = "收藏图片",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * B站视频输入弹窗
 */
@Composable
fun BilibiliVideoInputDialog(
    bvid: String,
    onBvidChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("插入B站视频")
        },
        text = {
            Column {
                Text(
                    text = "请输入B站视频的BV号",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = bvid,
                    onValueChange = onBvidChange,
                    label = { Text("BV号") },
                    placeholder = { Text("请输入BV号") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = bvid.trim().isNotEmpty()
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 话题选择弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerDialog(
    viewModel: PublishViewModel,
    selectedThemes: List<GF2HotTheme>,
    onDismiss: () -> Unit,
    onConfirm: (List<GF2HotTheme>) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchKeyword by remember { mutableStateOf("") }
    var themeList by remember { mutableStateOf<List<GF2HotTheme>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var currentSelected by remember { mutableStateOf(selectedThemes) }
    val dbThemes by viewModel.hotThemeLiveData.observeAsState(listOf())

    LaunchedEffect(dbThemes, searchKeyword) {
        if (searchKeyword.isEmpty()) {
            themeList = dbThemes
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("选择话题")
        },
        text = {
            Column {
                TextField(
                    value = searchKeyword,
                    onValueChange = { searchKeyword = it },
                    label = { Text("搜索话题") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        if (searchKeyword.isNotEmpty()) {
                            IconButton(onClick = {
                                searchKeyword = ""
                            }) {
                                Icon(Icons.Filled.Close, contentDescription = "清除")
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = {
                            searchKeyword = ""
                        }
                    ) {
                        Text("热门话题")
                    }
                    TextButton(
                        onClick = {
                            if (searchKeyword.isNotBlank()) {
                                scope.launch {
                                    isLoading = true
                                    themeList = viewModel.searchThemes(searchKeyword)
                                    isLoading = false
                                }
                            }
                        }
                    ) {
                        Text("搜索")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingSop(80.dp)
                    }
                } else if (themeList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("暂无话题")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        items(themeList) { theme ->
                            val isSelected = currentSelected.any { it.id == theme.id }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentSelected = if (isSelected) {
                                            currentSelected.filter { it.id != theme.id }
                                        } else {
                                            currentSelected + theme
                                        }
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                androidx.compose.material3.Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        currentSelected = if (checked) {
                                            currentSelected + theme
                                        } else {
                                            currentSelected.filter { it.id != theme.id }
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(theme.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(currentSelected) }) {
                Text("确定 (${currentSelected.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 创作声明选择弹窗
 */
@Composable
fun DeclarePickerDialog(
    currentDeclare: TopicDeclare,
    currentHasAi: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (TopicDeclare, Boolean) -> Unit
) {
    var selected by remember { mutableStateOf(currentDeclare) }
    var aiChecked by remember { mutableStateOf(currentHasAi) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("创作声明")
        },
        text = {
            Column {
                TopicDeclare.entries.forEach { declare ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = declare }
                            .padding(vertical = 12.dp)
                    ) {
                        androidx.compose.material3.RadioButton(
                            selected = selected == declare,
                            onClick = { selected = declare }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(declare.description)
                    }
                }
                // 分隔线
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                // AI生成内容复选框
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { aiChecked = !aiChecked }
                        .padding(vertical = 8.dp)
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = aiChecked,
                        onCheckedChange = { aiChecked = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("包含AI生成内容", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected, aiChecked) }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

// ========== 投票配置弹窗 ==========
/**
 * 投票配置弹窗（多组投票）
 * 列表视图展示所有投票，支持增删改
 */
@Composable
fun VoteConfigDialog(
    currentConfig: List<VoteAdd>?,
    onDismiss: () -> Unit,
    onConfirm: (List<VoteAdd>) -> Unit
) {
    // 投票列表（使用 mutableStateListOf 以支持响应式增删）
    var voteList by remember { mutableStateOf(currentConfig ?: mutableListOf()) }
    // 正在编辑的投票索引（null 表示未编辑）
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (voteList.isEmpty()) "投票配置" else "投票配置（共 ${voteList.size} 个）"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (voteList.isEmpty()) {
                    // 空状态
                    Text(
                        "暂未添加投票",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    // 投票卡片列表
                    voteList.forEachIndexed { index, vote ->
                        VoteCard(
                            vote = vote,
                            onEdit = { editingIndex = index },
                            onDelete = {
                                voteList = voteList.toMutableList().also { it.removeAt(index) }
                            }
                        )
                    }
                }

                // 添加投票按钮
                TextButton(
                    onClick = {
                        val newVote = VoteAdd()
                        newVote.title = ""
                        newVote.maxSelect = 1
                        newVote.expireAt = java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Shanghai")).plusDays(7)
                        newVote.options = listOf("", "")
                        voteList = voteList.toMutableList().also { it.add(newVote) }
                        editingIndex = voteList.size - 1
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("添加投票")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (voteList.isEmpty()) {
                        App.toast("请至少添加一个投票")
                        return@TextButton
                    }
                    // 验证所有投票
                    for ((i, vote) in voteList.withIndex()) {
                        if (vote.title.isBlank()) {
                            App.toast("第 ${i + 1} 个投票标题不能为空")
                            return@TextButton
                        }
                        if (vote.options.count { it.isNotBlank() } < 2) {
                            App.toast("第 ${i + 1} 个投票至少需要2个选项")
                            return@TextButton
                        }
                    }
                    onConfirm(voteList.toList())
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )

    // 编辑投票子弹窗
    editingIndex?.let { index ->
        val vote = voteList[index]
        VoteEditDialog(
            initialVote = vote,
            onDismiss = { editingIndex = null },
            onConfirm = { editedVote ->
                voteList = voteList.toMutableList().also { it[index] = editedVote }
                editingIndex = null
            }
        )
    }
}

// ========== 投票卡片 ==========
/**
 * 投票卡片组件
 * 展示投票概要信息，提供编辑和删除按钮
 */
@Composable
fun VoteCard(
    vote: VoteAdd,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    OutlinedCard(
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
                Text(
                    text = vote.title.ifEmpty { "未命名投票" },
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "选项: ${vote.options.size}个 · 最大可选: ${vote.maxSelect} · 过期: ${
                        vote.expireAt.format(
                            java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm")
                        ) ?: "未设置"
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "编辑")
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// ========== 编辑单组投票弹窗 ==========
/**
 * 编辑单组投票弹窗
 * 支持编辑投票标题、最大可选数、过期时间、选项列表
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoteEditDialog(
    initialVote: VoteAdd,
    onDismiss: () -> Unit,
    onConfirm: (VoteAdd) -> Unit
) {
    var voteTitle by remember { mutableStateOf(initialVote.title) }
    var maxSelect by remember { mutableStateOf(initialVote.maxSelect) }
    var expireDateTime by remember { mutableStateOf(initialVote.expireAt) }
    var options by remember { mutableStateOf(initialVote.options.toMutableList()) }

    // 日期/时间选择器可见性
    var datePickerVisible by remember { mutableStateOf(false) }
    var timePickerVisible by remember { mutableStateOf(false) }

    // DatePickerDialog
    if (datePickerVisible) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = expireDateTime?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { datePickerVisible = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.of("Asia/Shanghai"))
                            .toLocalDate()
                        val existingTime = expireDateTime?.toLocalTime() ?: java.time.LocalTime.now()
                        expireDateTime =
                            java.time.ZonedDateTime.of(selectedDate, existingTime, java.time.ZoneId.of("Asia/Shanghai"))
                    }
                    datePickerVisible = false
                    timePickerVisible = true
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { datePickerVisible = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // TimeInput 弹窗
    if (timePickerVisible) {
        val initialHour = expireDateTime?.hour ?: java.time.LocalTime.now().hour
        val initialMinute = expireDateTime?.minute ?: java.time.LocalTime.now().minute
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { timePickerVisible = false },
            title = { Text("选择时间") },
            text = { TimeInput(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val date = expireDateTime?.toLocalDate() ?: java.time.LocalDate.now()
                    expireDateTime = java.time.ZonedDateTime.of(
                        date,
                        java.time.LocalTime.of(timePickerState.hour, timePickerState.minute),
                        java.time.ZoneId.of("Asia/Shanghai")
                    )
                    timePickerVisible = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { timePickerVisible = false }) { Text("取消") }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑投票") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // 投票标题
                TextField(
                    value = voteTitle,
                    onValueChange = { voteTitle = it },
                    label = { Text("投票标题") },
                    placeholder = { Text("例如：你最喜欢哪个角色？") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 最大可选数
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("最大可选数: ", style = MaterialTheme.typography.bodyMedium)
                    IconButton(
                        onClick = { if (maxSelect > 1) maxSelect-- },
                        enabled = maxSelect > 1
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "减少")
                    }
                    Text(
                        text = "$maxSelect",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(
                        onClick = { if (maxSelect < options.size) maxSelect++ },
                        enabled = maxSelect < options.size
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "增加")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 过期时间（可点击选择）
                OutlinedCard(
                    onClick = { datePickerVisible = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("过期时间", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = expireDateTime?.format(
                                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                                ) ?: "请选择过期时间",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Icon(Icons.Filled.EditCalendar, contentDescription = "选择时间")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 选项列表
                Text("投票选项:", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))

                Column {
                    options.forEachIndexed { index, option ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            TextField(
                                value = option,
                                onValueChange = { newValue ->
                                    options = options.toMutableList().also { it[index] = newValue }
                                },
                                placeholder = { Text("选项 ${index + 1}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            if (options.size > 2) {
                                IconButton(
                                    onClick = {
                                        options = options.toMutableList().also { it.removeAt(index) }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "删除选项",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.size(36.dp))
                            }
                        }
                    }
                }

                // 添加选项按钮
                TextButton(
                    onClick = {
                        options = options.toMutableList().also { it.add("") }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("添加选项")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val validOptions = options.filter { it.isNotBlank() }
                    if (voteTitle.isBlank()) {
                        App.toast("请输入投票标题")
                        return@TextButton
                    }
                    if (validOptions.size < 2) {
                        App.toast("至少需要2个选项")
                        return@TextButton
                    }
                    if (expireDateTime == null) {
                        App.toast("请选择过期时间")
                        return@TextButton
                    }

                    val result = VoteAdd()
                    result.title = voteTitle
                    result.maxSelect = maxSelect
                    result.expireAt = expireDateTime
                    result.options = validOptions
                    onConfirm(result)
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

// ========== 草稿列表弹窗 ==========
@Composable
fun DraftListDialog(
    draftList: List<DraftInfo>,
    onDismiss: () -> Unit,
    onSelectDraft: (Int) -> Unit,
    onDeleteDraft: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("我的草稿 (${draftList.size})") },
        text = {
            if (draftList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无草稿")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(draftList) { draft ->
                        DraftItem(
                            draft = draft,
                            onClick = { onSelectDraft(draft.id) },
                            onDelete = { onDeleteDraft(draft.id) }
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
 * 草稿列表项
 */
@Composable
fun DraftItem(
    draft: DraftInfo,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = draft.title.ifEmpty { "无标题" },
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = draft.editTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "删除草稿",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ========== 版面选择弹窗 ==========
@Composable
fun CategoryPickerDialog(
    categories: List<GF2PublishCategory>,
    selectedCategoryId: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var selected by remember { mutableStateOf(selectedCategoryId ?: categories.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("选择版面")
        },
        text = {
            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无可用版面")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { category ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = category.id }
                                .padding(vertical = 12.dp)
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = selected == category.id,
                                onClick = { selected = category.id }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selected?.let { onConfirm(it) } },
                enabled = selected != null
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
