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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel

@Composable
fun LoginRoute(onBack: () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        TabRowPager(
            listOf(
                TabInfo("密码登录") { Password(onBack = onBack) },
                TabInfo("验证码登录") { VerifyCode(onBack = onBack) },
            ),
            tabsAtBottom = true, modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun Password(onBack: () -> Unit) {
    val accountViewModel: AccountViewModel = viewModel()
    val username by accountViewModel.username.observeAsState("")
    val password by accountViewModel.password.observeAsState("")
    val loading by accountViewModel.loading.observeAsState(false)
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 用户名输入框
        TextField(
            value = username,
            onValueChange = { accountViewModel.username.postValue(it) },
            label = { Text("手机 或 邮箱") },
            // 软键盘右下角按钮为“下一个”
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
        )
        Spacer(Modifier.height(4.dp))
        // 密码输入框
        TextField(
            value = password,
            onValueChange = { accountViewModel.password.postValue(it) },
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
                accountViewModel.loginPwd {
                    toast("登录成功")
                    onBack()
                }
            }) {
                Text("登录")
            }
        }
    }
}

@Composable
private fun VerifyCode(onBack: () -> Unit) {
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
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // 用户名输入框
            TextField(
                value = username,
                onValueChange = { accountViewModel.username.postValue(it) },
                label = { Text("手机") },
                keyboardOptions = KeyboardOptions.Default.copy(
                    // 软键盘右下角按钮为“下一个”
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Phone
                )
            )
            Spacer(Modifier.height(4.dp))
            // 密码输入框
            TextField(
                value = verifyCode,
                onValueChange = { accountViewModel.verifyCode.postValue(it) },
                label = { Text("验证码") })

            Spacer(Modifier.height(16.dp))

            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
            } else {
                Row {
                    Button(enabled = username.isNotEmpty() && verifyCode.isNotEmpty(), onClick = {
                        accountViewModel.loginCode {
                            toast("登录成功")
                            onBack()
                        }
                    }) {
                        Text("登录")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(enabled = codeCanFetchCountDown <= 0, onClick = {
                        accountViewModel.fetchCode {
                            toast("获取验证码成功")
                        }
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