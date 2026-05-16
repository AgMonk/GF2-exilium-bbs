package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.composable.ThumbnailImage
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.ui.theme.blue
import kot.gin.gf2exiliumbbs.ui.theme.green
import kot.gin.gf2exiliumbbs.viewModel.SearchViewModel
import kot.gin.retrofit.response.search.TopicSearch
import kot.gin.retrofit.response.search.UserInfoSearch

/**
 * 搜索页面
 * 包含搜索主题和搜索用户两个标签页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRoute(onNav: (Route) -> Unit) {
    val viewModel: SearchViewModel = viewModel()
    val searchKeyword by viewModel.keyword.observeAsState("")
    var searchText by remember { mutableStateOf(searchKeyword) }
    val keyboardController = LocalSoftwareKeyboardController.current

    fun executeSearch() {
        if (searchText.isNotBlank()) {
            viewModel.keyword.postValue(searchText)
            keyboardController?.hide()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("搜索主题或用户") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { executeSearch() }
                        ),
                        trailingIcon = {
                            Row {
                                // 搜索按钮
                                IconButton(onClick = { executeSearch() }) {
                                    Icon(Icons.Filled.Search, contentDescription = "搜索")
                                }
                                // 清空按钮
                                if (searchText.isNotEmpty()) {
                                    IconButton(onClick = {
                                        searchText = ""
                                        viewModel.keyword.postValue("")
                                    }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "清空")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TabRowPager(
                tabList = listOf(
                    TabInfo(text = "主题") {
                        SearchTopicContent(keyword = searchKeyword, onNav = onNav)
                    },
                    TabInfo(text = "用户") {
                        SearchUserContent(keyword = searchKeyword, onNav = onNav)
                    }
                )
            )
        }
    }
}

/**
 * 搜索主题内容
 */
@Composable
private fun SearchTopicContent(keyword: String, onNav: (Route) -> Unit) {
    val viewModel: SearchViewModel = viewModel()
    val flow by viewModel.searchTopicFlow.observeAsState()
    val topicFlow = flow?.collectAsLazyPagingItems()

    if (keyword.isBlank()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("请输入搜索关键词", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LoadingLazyColumn(lazyPagingItems = topicFlow) { topic, index ->
            SearchTopicFrame(index, onClick = { onNav(Route.Topic(topic.topicId)) }) {
                SearchTopicCard(
                    topic = topic,
                    onClickImage = { onNav(Route.ImagePreview(it)) }
                )
            }
        }
    }
}

/**
 * 搜索用户内容
 */
@Composable
private fun SearchUserContent(keyword: String, onNav: (Route) -> Unit) {
    val viewModel: SearchViewModel = viewModel()
    val flow by viewModel.searchUserFlow.observeAsState()
    val userFlow = flow?.collectAsLazyPagingItems()

    if (keyword.isBlank()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("请输入搜索关键词", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LoadingLazyColumn(lazyPagingItems = userFlow) { user, index ->
            SearchUserCard(user = user, onClick = { onNav(Route.UserCenter(user.uid)) })
        }
    }
}

/**
 * 搜索结果主题卡片框架
 */
@Composable
fun SearchTopicFrame(
    index: Int,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (index % 2 == 0) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer
            )
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onClick() },
        content = content,
    )
}

/**
 * 搜索结果主题卡片
 */
@Composable
private fun SearchTopicCard(topic: TopicSearch, onClickImage: (String) -> Unit) {
    val pictures = topic.picList

    Column {
        // 标题，赞回数
        Row {
            Text(topic.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("回:${topic.commentNum}")
            Spacer(Modifier.width(2.dp))
            Text("赞:${topic.likeNum}", color = if (topic.isLike) green else Color.Unspecified)
        }
        // 正文摘要
        if (topic.content.isNotEmpty()) Text(
            topic.content,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer { alpha = 0.6f }
        )

        // 镇楼图
        if (pictures.isNotEmpty() && MMKVPreference.topicImageShow) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pictures.subList(0, pictures.size.coerceAtMost(3)).forEach { url ->
                    ThumbnailImage(
                        url = url,
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { onClickImage(url) },
                        loading = { LoadingSop(100.dp) },
                        useThumbnail = MMKVPreference.topicImageUseThumbnail
                    )
                }
            }
        }

        // 参与的话题
        if (topic.themeInfo.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                topic.themeInfo.forEach { Text("#${it.name}", color = blue) }
            }
        }

        // 底部信息
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(avatar = topic.userAvatar, frame = null)
                Text("${topic.userNickName} Lv${topic.userLevel}")
            }
            SimpleDateTime(topic.createDateTime)
        }
    }
}

/**
 * 搜索结果用户卡片
 */
@Composable
private fun SearchUserCard(user: UserInfoSearch, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 头像
            Avatar(avatar = user.avatar, frame = null, size = 48.dp)

            // 用户信息
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.nickName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "粉丝数: ${user.fansNum}",
                    fontSize = 14.sp,
                    modifier = Modifier.graphicsLayer { alpha = 0.7f }
                )
                if (user.isAdmin) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "管理员",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}