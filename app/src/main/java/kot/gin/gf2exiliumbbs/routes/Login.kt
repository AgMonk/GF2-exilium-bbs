package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginRoute(route: Route.Login, onBack: () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        TabRowPager(
            listOf(
                TabInfo("密码登录") { Password(onBack = onBack, enable = route.enable) },
                TabInfo("验证码登录") { VerifyCode(onBack = onBack, enable = route.enable) },
            ),
            tabsAtBottom = true, modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun Password(onBack: () -> Unit, enable: Boolean) {
    val accountViewModel: AccountViewModel = viewModel()
    val username by accountViewModel.username.observeAsState("")
    val password by accountViewModel.password.observeAsState("")
    val loading by accountViewModel.loading.observeAsState(false)
    val coroutineScope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 用户名输入框
        UsernameField("手机 或 邮箱")
        Spacer(Modifier.height(4.dp))
        // 密码输入框
        TextField(
            value = password,
            onValueChange = { accountViewModel.password.postValue(it) },
            trailingIcon = {
                if (password.isNotEmpty()) {
                    IconButton(onClick = {
                        accountViewModel.password.postValue("")
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "清空")
                    }
                }
            },
            // 适配密码管理器
            modifier = Modifier.semantics {
                contentType = ContentType.Password
            },
            // 密码替换为 * 号
            visualTransformation = PasswordVisualTransformation(),
            // 软键盘为密码键盘
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password),
            label = { Text("密码") })
        Spacer(Modifier.height(16.dp))
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp))
        } else {
            Button(enabled = username.isNotEmpty() && password.isNotEmpty(), onClick = {
                coroutineScope.launch {
                    if (accountViewModel.loginPwd(enable)) {
                        onBack()
                    }
                }
            }) {
                Text("登录")
            }
        }
    }
}

@Composable
private fun VerifyCode(onBack: () -> Unit, enable: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val accountViewModel: AccountViewModel = viewModel()
        val username by accountViewModel.username.observeAsState("")
        val verifyCode by accountViewModel.verifyCode.observeAsState("")
        val loading by accountViewModel.loading.observeAsState(false)
        val codeFetching by accountViewModel.codeFetching.observeAsState(false)
        val codeCanFetchCountDown by accountViewModel.codeCanFetchCountDown.observeAsState(0)
        val coroutineScope = rememberCoroutineScope()
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // 用户名输入框
            UsernameField("手机")
            Spacer(Modifier.height(4.dp))
            // 验证码输入框
            TextField(
                value = verifyCode,
                onValueChange = { accountViewModel.verifyCode.postValue(it) },
                trailingIcon = {
                    if (verifyCode.isNotEmpty()) {
                        IconButton(onClick = {
                            accountViewModel.verifyCode.postValue("")
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "清空")
                        }
                    }
                },
                label = { Text("验证码") })
            Spacer(Modifier.height(16.dp))
            if (loading) {
                // Loading动画
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
            } else {
                // 登录和验证码按钮
                Row {
                    Button(enabled = username.isNotEmpty() && verifyCode.isNotEmpty(), onClick = {
                        coroutineScope.launch {
                            if (accountViewModel.loginCode(enable)) {
                                onBack()
                            }
                        }
                    }) {
                        Text("登录")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(enabled = codeCanFetchCountDown <= 0, onClick = {
                        coroutineScope.launch { accountViewModel.fetchCode() }
                    }) {
                        if (codeFetching) {
                            Text("获取中...")
                        } else if (codeCanFetchCountDown > 0)
                            Text(codeCanFetchCountDown.toString())
                        else {
                            Text("获取验证码")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UsernameField(label: String) {
    val accountViewModel: AccountViewModel = viewModel()
    val username by accountViewModel.username.observeAsState("")

    // 用户名输入框
    TextField(
        value = username,
        onValueChange = { accountViewModel.username.postValue(it) },
        label = { Text(label) },
        trailingIcon = {
            if (username.isNotEmpty()) {
                IconButton(onClick = { accountViewModel.username.postValue("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "清空")
                }
            }
        },
        keyboardOptions = KeyboardOptions.Default.copy(
            // 软键盘右下角按钮为“下一个”
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Phone
        ),
        // 适配密码管理器
        modifier = Modifier.semantics {
            contentType = ContentType.Username
        }
    )
}