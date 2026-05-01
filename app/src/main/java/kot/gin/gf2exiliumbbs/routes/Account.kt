package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kot.gin.retrofit.response.login.AuthToken
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountRoute(onNav: (Route) -> Unit) {
    val accountViewModel: AccountViewModel = viewModel()

    val accounts by accountViewModel.accounts.observeAsState(listOf())

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "账号管理") },
                // 右侧操作按钮
                actions = {
                    IconButton(onClick = { onNav(Route.Login(false)) }) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "添加新账号")
                    }
                }
            )
        }

    ) { innerPadding ->

        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            accounts.forEach { account ->
                item { AccountRow(account) }
            }
        }

        // 账号列表
    }

    // todo 账号详情弹窗
}

@Composable
private fun AccountRow(account: GF2Account) {
    // 信息脱敏，用户名如果是手机，将手机第3-7位替换成同等长度*, 如果是邮箱将@前的3位替换成同等长度*
    val username = if (account.username.startsWith("1")) {
        val phone = account.username
        "${phone.substring(0, 3)}****${phone.substring(7, phone.length)}"
    } else if (account.username.contains("@")) {
        // 从@位置替换前面3位为*号，如果长度不足则全部替换
        val email = account.username
        val end = email.indexOf("@")
        val start = 0.coerceAtLeast(end - 4)
        val replacement = "*".repeat(end - start)
        "${email.substring(0, start)}$replacement${email.substring(end, email.length)}"
    } else {
        account.username
    }

    val hasPwd = account.password.isNotEmpty()
    val isEnable = account.enable
    val expireDateTime = AuthToken.fromToken(account.token)?.expireDateTime
    // 有效期剩余小时数
    val expireHours = if (expireDateTime != null) {
        val hours = ZonedDateTime.now().until(expireDateTime, java.time.temporal.ChronoUnit.HOURS)
        if (hours > 0) hours else 0
    } else {
        0
    }

    Card(
        border = BorderStroke(2.dp, CardDefaults.cardColors().disabledContentColor),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.padding(2.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 4.dp)
                .clickable(onClick = {
                    //todo 打开弹窗
                    toastDev("打开弹窗")
                })
        ) {
            Text("$username (uid: ${account.uid})")
            // 图标
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isEnable) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = "是否为当前账号")
                    Spacer(Modifier.width(5.dp))
                }
                if (hasPwd) {
                    Icon(imageVector = Icons.Filled.Password, contentDescription = "是否带密码")
                    Spacer(Modifier.width(5.dp))
                }
                if (expireHours > 0) {
                    Icon(imageVector = Icons.Filled.Timer, contentDescription = "有效期剩余小时数")
                    Text(text = "${expireHours}H")
                    Spacer(Modifier.width(5.dp))
                } else {
                    Icon(imageVector = Icons.Filled.TimerOff, contentDescription = "Token已过期")
                }
            }
        }
    }
}