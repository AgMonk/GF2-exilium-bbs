package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.viewModel.PrivacyViewModel
import kot.gin.retrofit.response.config.PrivacyProperty
import kotlinx.coroutines.launch

/**
 * 隐私设置页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsRoute(onNav: (Route) -> Unit) {
    val viewModel: PrivacyViewModel = viewModel()
    val userPrivacyItems = viewModel.userPrivacyFlow.collectAsLazyPagingItems()
    val gameDataPrivacyItems = viewModel.gameDataPrivacyFlow.collectAsLazyPagingItems()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("隐私设置") },
                actions = {
                    // 提醒消息按钮
                    MessageActionButton(onNav = onNav)
                    // 刷新按钮
                    IconButton(onClick = {
                        userPrivacyItems.refresh()
                        gameDataPrivacyItems.refresh()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // 用户隐私设置部分
            item {
                Text(
                    text = "用户隐私设置",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // 根据加载状态显示不同内容
            when (val refreshState = userPrivacyItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingSop(size = 48.dp)
                        }
                    }
                }

                is LoadState.Error -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { userPrivacyItems.refresh() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "加载失败: ${refreshState.error.message}\n点击重试",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                else -> {
                    // LoadState.NotLoading，显示数据
                    items(userPrivacyItems.itemCount) { index ->
                        userPrivacyItems[index]?.let { privacy ->
                            PrivacySettingItem(privacy = privacy)
                        }
                    }
                }
            }

            // 游戏数据隐私设置部分
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "游戏数据隐私设置",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            // 根据加载状态显示不同内容
            when (val refreshState = gameDataPrivacyItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingSop(size = 48.dp)
                        }
                    }
                }

                is LoadState.Error -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { gameDataPrivacyItems.refresh() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "加载失败: ${refreshState.error.message}\n点击重试",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                else -> {
                    // LoadState.NotLoading，显示4个固定的游戏数据隐私设置项
                    items(gameDataPrivacyItems.itemCount) { index ->
                        gameDataPrivacyItems[index]?.let { privacy ->
                            GameDataPrivacySettingItem(
                                title = privacy.title,
                                isShown = privacy.show,
                                showType = privacy.showType
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacySettingItem(privacy: PrivacyProperty) {
    val viewModel: PrivacyViewModel = viewModel()
    var isUpdating by remember { mutableStateOf(false) }
    var show by remember { mutableStateOf(privacy.show) }
    val coroutineScope = rememberCoroutineScope()

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = privacy.name,
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isUpdating) {
                    LoadingSop(size = 20.dp)
                }
                Switch(
                    checked = show,
                    enabled = !isUpdating,
                    onCheckedChange = {
                        isUpdating = true
                        coroutineScope.launch {
                            val success = viewModel.setUserPrivacy(privacy.type)
                            isUpdating = false
                            // 只有请求成功时才更新显示状态
                            if (success) {
                                show = !show
                            }
                        }
                    },
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
fun GameDataPrivacySettingItem(
    title: String,
    isShown: Boolean,
    showType: kot.gin.retrofit.enums.GameDataShowType
) {
    val viewModel: PrivacyViewModel = viewModel()
    var isUpdating by remember { mutableStateOf(false) }
    var show by remember { mutableStateOf(isShown) }
    val coroutineScope = rememberCoroutineScope()

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isUpdating) {
                    LoadingSop(size = 20.dp)
                }
                Switch(
                    checked = show,
                    enabled = !isUpdating,
                    onCheckedChange = {
                        isUpdating = true
                        coroutineScope.launch {
                            val success = viewModel.setGameDataPrivacy(showType)
                            isUpdating = false
                            // 只有请求成功时才更新显示状态
                            if (success) {
                                show = !show
                            }
                        }
                    },
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}
