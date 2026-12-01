package kot.gin.gf2exiliumbbs.routes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.viewModel.FeedbackViewModel
import kotlinx.coroutines.launch
import kot.gin.retrofit.enums.FeedbackType

/**
 * 用户反馈弹窗
 * @param onDismiss 关闭弹窗
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedbackDialog(onDismiss: () -> Unit) {
    val viewModel: FeedbackViewModel = viewModel()
    val scope = rememberCoroutineScope()

    var type by remember { mutableStateOf(FeedbackType.FUNCTION_EXCEPTION) }
    var content by remember { mutableStateOf("") }
    var contactInfo by remember { mutableStateOf("") }
    var pictures by remember { mutableStateOf<List<String>>(emptyList()) }
    var submitting by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }

    val contentValid = content.trim().length >= 10

    // 截图选择器
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        uploading = true
        scope.launch {
            // 官方反馈页共4个截图槽位
            val remain = 4 - pictures.size
            uris.take(remain).forEach { uri ->
                val url = viewModel.uploadImage(uri)
                if (url != null) {
                    pictures = pictures + url
                }
            }
            if (uris.size > remain) {
                dLog("反馈截图最多4张, 已忽略多余选择")
            }
            uploading = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        title = {
            Text("用户反馈")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // 问题类型
                Text("问题类型", style = MaterialTheme.typography.bodyMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    FeedbackType.entries.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (type == item) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier.clickable { type = item }
                        ) {
                            Text(
                                text = item.description,
                                fontSize = 12.sp,
                                color = if (type == item) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 反馈内容
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("反馈内容") },
                    placeholder = { Text("请描述遇到的问题或建议（不少于10个字）") },
                    supportingText = {
                        Text(
                            if (content.isNotEmpty() && !contentValid) "反馈内容不能少于10个字" else "不少于10个字",
                            color = if (content.isNotEmpty() && !contentValid) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 联系方式（选填）
                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it.take(30) },
                    label = { Text("联系方式（选填）") },
                    placeholder = { Text("输入手机号或邮箱") },
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 反馈截图
                Text(
                    "截图（选填，最多4张）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    // 已上传截图缩略图
                    pictures.forEachIndexed { index, url ->
                        Box(
                            modifier = Modifier.size(56.dp)
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = "反馈截图${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            // 移除按钮
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "移除截图",
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(16.dp)
                                    .background(
                                        Color.Black.copy(alpha = 0.6f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { pictures = pictures - url }
                                    .padding(1.dp)
                            )
                        }
                    }
                    // 添加截图按钮
                    if (pictures.size < 4 && !uploading) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(56.dp)
                                .clickable { imagePickerLauncher.launch("image/*") }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "添加截图",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    // 上传中指示
                    if (uploading) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                LoadingSop(size = 24.dp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !submitting && !uploading && contentValid,
                onClick = {
                    submitting = true
                    viewModel.submit(type, content, contactInfo, pictures) { success ->
                        submitting = false
                        if (success) {
                            onDismiss()
                        }
                    }
                }
            ) {
                Text(if (submitting) "提交中..." else "提交")
            }
        },
        dismissButton = {
            TextButton(enabled = !submitting, onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
