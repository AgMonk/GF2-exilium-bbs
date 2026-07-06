package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import coil3.compose.SubcomposeAsyncImage
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingLazyColumn
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.composable.ThumbnailImage
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.viewModel.SearchViewModel
import kot.gin.retrofit.enums.TopicSortType
import kot.gin.retrofit.response.search.TopicSearch
import kot.gin.retrofit.response.search.UserInfoSearch
import kot.gin.retrofit.response.theme.ThemeSearch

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
        modifier = Modifier.fillMaxSize(), topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("搜索主题、用户或话题") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "搜索",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (searchText.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchText = ""
                                    viewModel.keyword.postValue("")
                                }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "清空")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { executeSearch() }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 10.dp)
                    )
                })
        }) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TabRowPager(tabList = listOf(TabInfo(text = "主题") {
                SearchTopicContent(keyword = searchKeyword, onNav = onNav)
            }, TabInfo(text = "用户") {
                SearchUserContent(keyword = searchKeyword, onNav = onNav)
            }, TabInfo(text = "话题") {
                SearchThemeContent(keyword = searchKeyword, onNav = onNav)
            }))
        }
    }
}

/**
 * 搜索主题内容
 */
@Composable
private fun SearchTopicContent(keyword: String, onNav: (Route) -> Unit) {
    val viewModel: SearchViewModel = viewModel()
    // 版面列表（仅非虚拟版面）
    val allCategories by App.INSTANCE.database.gf2TopicCategoryDao().listLiveData().observeAsState(emptyList())
    val nonVirtualCategories = remember(allCategories) { allCategories.filter { !it.isUnreal } }
    val currentCategoryId by viewModel.categoryId.observeAsState(0)
    val currentSortType by viewModel.sortType.observeAsState(TopicSortType.DEFAULT)
    var categoryExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }
    val flow by viewModel.searchTopicFlow.observeAsState()
    val topicFlow = flow?.collectAsLazyPagingItems()

    Column(modifier = Modifier.fillMaxSize()) {
        // 筛选栏：版面 + 排序
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 版面选择
            val currentCategoryName = if (currentCategoryId == 0) "综合"
            else nonVirtualCategories.firstOrNull { it.id == currentCategoryId }?.name ?: "综合"
            Box {
                Row(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                        .clickable { categoryExpanded = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(currentCategoryName, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.Filled.KeyboardArrowDown, contentDescription = "选择版面",
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("综合") },
                        trailingIcon = {
                            if (currentCategoryId == 0) Icon(
                                Icons.Filled.Check, contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            viewModel.setCategoryId(0)
                            categoryExpanded = false
                        }
                    )
                    nonVirtualCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            trailingIcon = {
                                if (currentCategoryId == category.id) Icon(
                                    Icons.Filled.Check, contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                viewModel.setCategoryId(category.id)
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            // 排序选择
            Box {
                Row(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                        .clickable { sortExpanded = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(currentSortType.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.Filled.KeyboardArrowDown, contentDescription = "排序方式",
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                    TopicSortType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.description) },
                            trailingIcon = {
                                if (currentSortType == type) Icon(
                                    Icons.Filled.Check, contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                viewModel.setSortType(type)
                                sortExpanded = false
                            }
                        )
                    }
                }
            }
        }

        if (keyword.isBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("请输入搜索关键词", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LoadingLazyColumn(lazyPagingItems = topicFlow) { topic, index ->
                ZebraBox(
                    index, modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onNav(Route.Topic(topic.topicId))
                        }, content = {
                        SearchTopicCard(topic = topic, onClickImage = { onNav(Route.ImagePreview(it)) })
                    })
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
 * 搜索结果主题卡片
 */
@Composable
private fun SearchTopicCard(topic: TopicSearch, onClickImage: (String) -> Unit) {
    val pictures = topic.picList ?: listOf()

    Column(Modifier.padding(4.dp)) { // 标题，赞回数
        Row {
            Text(topic.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            Text("回:${topic.commentNum}")
            Spacer(Modifier.width(2.dp))
            Text("赞:${topic.likeNum}", color = if (topic.isLike) MaterialTheme.colorScheme.secondary else Color.Unspecified)
        } // 正文摘要
        if (topic.content.isNotEmpty()) Text(
            topic.content, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.graphicsLayer { alpha = 0.6f })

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
                topic.themeInfo.forEach { Text("#${it.name}", color = MaterialTheme.colorScheme.tertiary) }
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
            topic.createDateTime?.also { SimpleDateTime(it) }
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
        ) { // 头像
            Avatar(avatar = user.avatar, frame = null, size = 48.dp)

            // 用户信息
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.nickName, fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "粉丝数: ${user.fansNum}", fontSize = 14.sp, modifier = Modifier.graphicsLayer { alpha = 0.7f })
                if (user.isAdmin) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "管理员", fontSize = 12.sp, color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * 搜索话题内容
 */
@Composable
private fun SearchThemeContent(keyword: String, onNav: (Route) -> Unit) {
    val viewModel: SearchViewModel = viewModel()
    val flow by viewModel.searchThemeFlow.observeAsState()
    val themeFlow = flow?.collectAsLazyPagingItems()

    if (keyword.isBlank()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("请输入搜索关键词", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LoadingLazyColumn(lazyPagingItems = themeFlow) { theme, index ->
            SearchThemeCard(theme = theme, onNav = onNav)
        }
    }
}

/**
 * 搜索话题卡片
 * 显示：活动标识、封面图、名称、讨论数、浏览数
 */
@Composable
private fun SearchThemeCard(theme: ThemeSearch, onNav: (Route.Theme) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            // 方形封面图，放在左侧
            SubcomposeAsyncImage(
                model = theme.coverImg,
                contentDescription = theme.name,
                loading = { LoadingSop(80.dp) },
                modifier = Modifier.size(100.dp)
            )
            Spacer(Modifier.width(12.dp))
            // 右侧信息
            Column(modifier = Modifier
                .weight(1f)
                .clickable { onNav(Route.Theme(theme.id)) }) {
                // 活动标识 + 名称
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (theme.active) {
                        Text(
                            text = "活动",
                            color = MaterialTheme.colorScheme.onError,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.error,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = theme.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (theme.desc.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = theme.desc,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer { alpha = 0.6f }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // 讨论数 + 浏览数
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "讨论: ${theme.discussNum}",
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { alpha = 0.7f }
                    )
                    Text(
                        text = "浏览: ${theme.viewNum}",
                        fontSize = 13.sp,
                        modifier = Modifier.graphicsLayer { alpha = 0.7f }
                    )
                }
            }
        }
    }
}