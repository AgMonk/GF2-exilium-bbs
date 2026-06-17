package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kot.gin.retrofit.response.login.AuthToken
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountRoute(onNav: (Route) -> Unit) {
    val accountViewModel: AccountViewModel = viewModel()
    val accounts by accountViewModel.accounts.observeAsState(listOf())

    var accountToDelete by remember { mutableStateOf<GF2Account?>(null) }
    var showAddMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "账号管理") },
                actions = {
                    Box {
                        IconButton(onClick = { showAddMenu = true }) {
                            Icon(imageVector = Icons.Filled.Add, contentDescription = "添加新账号")
                        }
                        DropdownMenu(
                            expanded = showAddMenu,
                            onDismissRequest = { showAddMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("验证码登录") },
                                onClick = {
                                    showAddMenu = false
                                    // 首个账号登录后设为当前账号
                                    onNav(Route.LoginByCode(enable = accounts.isEmpty()))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("账号密码登录") },
                                onClick = {
                                    showAddMenu = false
                                    onNav(Route.LoginByBrowser(accounts.isEmpty()))
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(accounts, key = { it.uid }) { account ->
                AccountCard(
                    account = account,
                    onSwitchAccount = { accountViewModel.setCurrentAccount(account.uid) },
                    onRefreshToken = { accountViewModel.refreshToken(account) },
                    onRefreshByCode = { onNav(Route.LoginByCode(enable = false)) },
                    onDeleteAccount = { accountToDelete = account }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    accountToDelete?.let { account ->
        DeleteConfirmDialog(
            account = account,
            onConfirm = {
                accountViewModel.removeAccount(account.uid)
                App.toast("删除成功")
                accountToDelete = null
            },
            onDismiss = { accountToDelete = null }
        )
    }
}

@Composable
private fun AccountCard(
    account: GF2Account,
    onSwitchAccount: () -> Unit,
    onRefreshToken: () -> Unit,
    onRefreshByCode: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val authToken = remember(account.token) { AuthToken.fromToken(account.token) }
    val expireDays = remember(authToken) {
        if (authToken != null && !authToken.isExpired) {
            val days = ZonedDateTime.now().until(authToken.expireDateTime, ChronoUnit.DAYS)
            if (days > 0) days else 0
        } else {
            0
        }
    }
    val isRefreshable = account.password.isNotEmpty()
    val sourceIcon = if (account.source == "phone") Icons.Filled.Phone else Icons.Filled.Email
    val sourceText = if (account.source == "phone") "手机" else "邮箱"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = !account.enable
            ) { onSwitchAccount() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (account.enable) Color(0xFFE3F2FD) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(60.dp)
                ) {
                    Avatar(
                        size = 60.dp,
                        avatar = account.avatar,
                        frame = account.avatarFrame
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = account.nickName.ifEmpty { "未设置昵称" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (account.enable) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "当前账号",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "UID: ${account.uid}",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = sourceIcon,
                            contentDescription = sourceText,
                            modifier = Modifier.size(14.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = sourceText,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    TokenExpireBadge(
                        expireDays = expireDays,
                        isExpired = authToken?.isExpired == true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        if (isRefreshable) {
                            IconButton(
                                onClick = onRefreshToken,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "刷新Token",
                                    tint = Color(0xFF2196F3),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            // 无密码账号（验证码登录）：跳转验证码登录页重新登录以更新 Token
                            IconButton(
                                onClick = onRefreshByCode,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "验证码重新登录",
                                    tint = Color(0xFF2196F3),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDeleteAccount,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "删除账号",
                                tint = Color.Red,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TokenExpireBadge(expireDays: Long, isExpired: Boolean) {
    val (backgroundColor, textColor, text) = when {
        isExpired || expireDays <= 0 -> Triple(Color.Red.copy(alpha = 0.1f), Color.Red, "已过期")
        expireDays <= 1 -> Triple(Color.Red.copy(alpha = 0.1f), Color.Red, "今日过期")
        expireDays <= 3 -> Triple(Color(0xFFFFC107).copy(alpha = 0.1f), Color(0xFFF57C00), "${expireDays}天")
        else -> Triple(Color(0xFF4CAF50).copy(alpha = 0.1f), Color(0xFF388E3C), "${expireDays}天")
    }

    Box(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DeleteConfirmDialog(
    account: GF2Account,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("确认删除账号") },
        text = {
            Column {
                Text("确定要删除以下账号吗？")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "昵称: ${account.nickName.ifEmpty { "未设置" }}",
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "UID: ${account.uid}",
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("删除", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
