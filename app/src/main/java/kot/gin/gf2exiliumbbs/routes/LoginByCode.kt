package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.viewModel.LoginViewModel

/**
 * 验证码登录页
 *
 * @param route 路由参数，[Route.LoginByCode.enable] 控制登录成功后是否设为当前账号
 * @param onBack 返回回调
 * @param onNav 导航回调（用于跳转账号密码登录页）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginByCodeRoute(
    route: Route.LoginByCode,
    onBack: () -> Unit,
    onNav: (Route) -> Unit,
) {
    val viewModel: LoginViewModel = viewModel()
    val phone by viewModel.phone.observeAsState("")
    val code by viewModel.code.observeAsState("")
    val countdown by viewModel.countdown.observeAsState(0)
    val sendingCode by viewModel.sendingCode.observeAsState(false)
    val loading by viewModel.loading.observeAsState(false)
    val loginSuccess by viewModel.loginSuccess.observeAsState(false)

    // 登录成功后自动返回
    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            viewModel.loginSuccess.value = false
            onBack()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("验证码登录") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // 手机号输入框
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "手机号",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { viewModel.phone.value = it.filter { c -> c.isDigit() }.take(11) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("请输入手机号") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    trailingIcon = {
                        if (phone.isNotEmpty()) {
                            IconButton(onClick = { viewModel.phone.value = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "清空")
                            }
                        }
                    }
                )
            }

            // 验证码输入框 + 获取验证码按钮
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "验证码",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { viewModel.code.value = it.filter { c -> c.isDigit() }.take(6) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("请输入验证码") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        trailingIcon = {
                            if (code.isNotEmpty()) {
                                IconButton(onClick = { viewModel.code.value = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "清空")
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FetchCodeButton(
                        countdown = countdown,
                        sendingCode = sendingCode,
                        enabled = phone.length == 11,
                        onClick = { viewModel.sendCode(phone) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 登录按钮
            Button(
                onClick = { viewModel.login(phone, code) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading && phone.length == 11 && code.isNotBlank()
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp).width(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("登录", fontWeight = FontWeight.Bold)
                }
            }

            // 账号密码登录入口（回退到 WebView 登录）
            TextButton(onClick = { onNav(Route.LoginByBrowser(enable = route.enable)) }) {
                Text("使用账号密码登录", fontSize = 13.sp)
            }
        }
    }
}

/**
 * 获取验证码按钮：倒计时 > 0 时显示倒计时并禁用，否则显示"获取验证码"
 */
@Composable
private fun FetchCodeButton(
    countdown: Int,
    sendingCode: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val canClick = enabled && countdown == 0 && !sendingCode
    OutlinedButton(
        onClick = onClick,
        enabled = canClick,
        modifier = Modifier.height(56.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (sendingCode) {
                CircularProgressIndicator(
                    modifier = Modifier.height(18.dp).width(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(if (countdown > 0) "${countdown}s" else "获取验证码", fontSize = 13.sp)
            }
        }
    }
}
