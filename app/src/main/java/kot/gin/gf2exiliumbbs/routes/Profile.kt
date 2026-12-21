package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.viewModel.ProfileViewModel
import kot.gin.retrofit.response.config.AvatarFrame
import kot.gin.retrofit.response.config.AvatarInfo

/**
 * 个人资料页，修改头像、头像框、昵称、签名
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileRoute(onNav: (Route) -> Unit) {
    val viewModel = viewModel { ProfileViewModel() }
    val userDetail by viewModel.userDetail.observeAsState()
    val avatarList by viewModel.avatarList.observeAsState(emptyList())
    val avatarFrameList by viewModel.avatarFrameList.observeAsState(emptyList())
    val queryLoading by viewModel.queryLoading.observeAsState(false)
    val saveLoading by viewModel.saveLoading.observeAsState(false)
    val nickName by viewModel.nickName.observeAsState("")
    val signature by viewModel.signature.observeAsState("")
    val selectedAvatar by viewModel.selectedAvatar.observeAsState("")
    val selectedAvatarFrame by viewModel.selectedAvatarFrame.observeAsState("")
    val selectedAvatarFrameId by viewModel.selectedAvatarFrameId.observeAsState(0)

    // 头像选择对话框状态
    var showAvatarPicker by remember { mutableStateOf(false) }
    // 头像框选择对话框状态
    var showAvatarFramePicker by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("个人资料") },
                actions = {
                    // 刷新按钮
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (queryLoading) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingSop(size = 120.dp)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 头像和头像框选择区域
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 头像 - 点击打开选择器
                        Box(
                            modifier = Modifier.clickable { showAvatarPicker = true }
                        ) {
                            Avatar(
                                size = 100.dp,
                                avatar = selectedAvatar,
                                frame = selectedAvatarFrame
                            )
                        }
                        Text(
                            text = "点击更换头像",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 当前头像框信息
                        if (selectedAvatarFrame.isNotEmpty()) {
                            Text(
                                text = "当前头像框已设置",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // 选择头像框按钮
                        Button(
                            onClick = { showAvatarFramePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("选择头像框")
                        }
                    }
                }

                // 昵称输入框
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "昵称",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = nickName,
                            onValueChange = { viewModel.nickName.postValue(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("请输入昵称") },
                            trailingIcon = {
                                if (nickName.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.nickName.postValue("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "清空")
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions.Default,
                            singleLine = true
                        )
                        Text(
                            text = "提示：昵称修改后有30天冷却期",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // 签名输入框
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "签名（最多20字）",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${signature.length}/20",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (signature.length >= 20) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = signature,
                            onValueChange = { newValue ->
                                if (newValue.length <= 20) {
                                    viewModel.signature.postValue(newValue)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("请输入个性签名（最多20字）") },
                            trailingIcon = {
                                if (signature.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.signature.postValue("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "清空")
                                    }
                                }
                            },
                            maxLines = 3
                        )
                    }
                }

                // 保存按钮
                Button(
                    onClick = { viewModel.modifyProfile() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    enabled = !saveLoading && nickName.isNotEmpty() && signature.length <= 20
                ) {
                    if (saveLoading) {
                        LoadingSop()
                    } else {
                        Text("保存修改")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // 头像选择对话框
    if (showAvatarPicker) {
        Dialog(onDismissRequest = { showAvatarPicker = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "选择头像",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    // 使用3列网格布局
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(4.dp),
                        modifier = Modifier.heightIn(max = 400.dp)
                    ) {
                        items(avatarList) { avatar ->
                            AvatarItem(
                                avatar = avatar,
                                isSelected = avatar.imgAddr == selectedAvatar,
                                onClick = {
                                    viewModel.selectAvatar(avatar.imgAddr)
                                    showAvatarPicker = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // 头像框选择对话框
    if (showAvatarFramePicker) {
        Dialog(onDismissRequest = { showAvatarFramePicker = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "选择头像框",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    // 使用3列网格布局
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(4.dp),
                        modifier = Modifier.heightIn(max = 400.dp)
                    ) {
                        items(avatarFrameList) { frame ->
                            AvatarFrameItem(
                                frame = frame,
                                isSelected = frame.id == selectedAvatarFrameId,
                                onClick = {
                                    viewModel.selectAvatarFrame(frame.imgAddr, frame.id)
                                    showAvatarFramePicker = false
                                }
                            )
                        }
                    }
                    // 添加取消选项
                    Button(
                        onClick = {
                            viewModel.selectAvatarFrame("")
                            showAvatarFramePicker = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text("不带头像框")
                    }
                }
            }
        }
    }
}

/**
 * 头像选择项组件
 */
@Composable
private fun AvatarItem(
    avatar: AvatarInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = avatar.imgAddr,
            contentDescription = "头像",
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "已选中",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
            )
        }
    }
}

/**
 * 头像框选择项组件
 */
@Composable
private fun AvatarFrameItem(
    frame: AvatarFrame,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // 显示一个示例头像用于预览头像框效果
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = frame.imgAddr,
                contentDescription = "头像框",
                modifier = Modifier.size(60.dp),
                contentScale = ContentScale.Fit
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "已选中",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
            )
        }
    }
}
