package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kot.gin.retrofit.response.user.UserDetail

/**
 * TabPage-日常
 */
@Composable
fun Daily(onNav: (Route) -> Unit) {
    val accountViewModel: AccountViewModel = viewModel()
    val userDetail by accountViewModel.userDetail.observeAsState()
    if (userDetail == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("请先登录")
            Spacer(modifier = Modifier.height(8.dp))
            Text("点击下方按钮登录")
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = {
                onNav(Route.Login())
            }) {
                Text("登录")
            }
        }
    } else {

        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部用户信息区域
            UserDailyInfoSection(userDetail!!)

            // 下方四个标签页：签到、任务、兑换、历史
            TabRowPager(
                modifier = Modifier.weight(1f),
                tabList = listOf(
                    TabInfo(text = "签到") { page ->
                        CheckInTabContent()
                    },
                    TabInfo(text = "任务") { page ->
                        TaskTabContent()
                    },
                    TabInfo(text = "兑换") { page ->
                        ExchangeTabContent()
                    },
                    TabInfo(text = "历史") { page ->
                        HistoryTabContent()
                    }
                )
            )
        }
    }
}

/**
 * 顶部用户日常信息区域
 */
@Composable
private fun UserDailyInfoSection(userDetail: UserDetail) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // 头像
            Avatar(size = 64.dp, avatar = userDetail.avatar, frame = userDetail.avatarFrame)

            // 用户信息
            Column(modifier = Modifier.weight(1f)) {
                // 昵称和等级
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = userDetail.nickName,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Lv.${userDetail.level}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 经验值和进度条
                // UserDetail仅提供当前经验值，最大经验值需要根据等级计算
                val exp = userDetail.exp
                // 估算下一级所需经验：简单算法为 level * 100
                val nextLevelExp = userDetail.nextLvExp
                val progress = if (nextLevelExp > 0) exp.toFloat() / nextLevelExp else 0f

                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$exp/$nextLevelExp",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }


        }
    }
}

/**
 * 签到标签页内容（占位符）
 */
@Composable
private fun CheckInTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("签到功能开发中...")
    }
}

/**
 * 任务标签页内容（占位符）
 */
@Composable
private fun TaskTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("任务功能开发中...")
    }
}

/**
 * 兑换标签页内容（占位符）
 */
@Composable
private fun ExchangeTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("兑换功能开发中...")
    }
}

/**
 * 历史标签页内容（占位符）
 */
@Composable
private fun HistoryTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("历史功能开发中...")
    }
}