package kot.gin.gf2exiliumbbs.routes.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kot.gin.gf2exiliumbbs.viewModel.ExchangeViewModel
import kot.gin.gf2exiliumbbs.viewModel.SignInViewModel
import kot.gin.gf2exiliumbbs.viewModel.TaskViewModel
import kot.gin.retrofit.response.exchangeableItem.ExchangeableItem
import kot.gin.retrofit.response.task.ScoreLog
import kot.gin.retrofit.response.task.SignInHistory
import kot.gin.retrofit.response.task.SignInMonth
import kot.gin.retrofit.response.task.SignInRewardDay
import kot.gin.retrofit.response.user.UserDetail
import kot.gin.retrofit.utils.DateTimeUtils.Companion.DEFAULT_DATE_TIME_FORMATTER
import kot.gin.retrofit.utils.secToZdt
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime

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
                onNav(Route.LoginByCode())
            }) {
                Text("验证码登录")
            }
            TextButton(onClick = {
                onNav(Route.LoginByBrowser())
            }) {
                Text("账号密码登录")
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
                    TabInfo(text = "签到") { CheckInTabContent() },
                    TabInfo(text = "任务") { TaskTabContent() },
                    TabInfo(text = "兑换") { ExchangeTabContent() },
                    TabInfo(text = "已签到") { SignInHistoryTabContent() },
                    TabInfo(text = "积分") { HistoryTabContent() }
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
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "积分: ${userDetail.score}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "$exp/$nextLevelExp",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }


        }
    }
}

/**
 * 签到标签页内容
 */
@Composable
private fun CheckInTabContent() {
    val viewModel: SignInViewModel = viewModel()
    val isTodaySigned by viewModel.isTodaySigned.observeAsState(false)
    val canRepair by viewModel.canRepair.observeAsState(false)
    val loadingCalendar by viewModel.loadingCalendar.observeAsState(false)
    val loadingSignIn by viewModel.loadingSignIn.observeAsState(false)
    val loadingRepair by viewModel.loadingRepair.observeAsState(false)
    val monthData by viewModel.monthDataValue.observeAsState(null)
    val limitedData by viewModel.limitedDataValue.observeAsState(null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 标题和签到/补签按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "本月签到日历",
                style = MaterialTheme.typography.titleLarge
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 补签按钮（消耗积分，次数有限）
                if (canRepair) {
                    Button(
                        onClick = { viewModel.repair() },
                        enabled = !loadingRepair
                    ) {
                        if (loadingRepair) {
                            LoadingSop(size = 32.dp)
                        } else {
                            Text("补签")
                        }
                    }
                }

                Button(
                    onClick = { viewModel.signIn() },
                    enabled = !loadingSignIn && !isTodaySigned,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    if (loadingSignIn) {
                        LoadingSop(size = 32.dp)
                    } else {
                        Text(if (isTodaySigned) "已签到" else "签到")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 显示加载状态或日历（普通 + 限定双日历）
        if (loadingCalendar && monthData == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingSop(size = 160.dp)
            }
        } else {
            SignInGrid(monthData, limitedData)
        }
    }
}

/**
 * 签到日历网格（普通日历 + 可选的限定活动日历）
 */
@Composable
private fun SignInGrid(month: SignInMonth?, limited: SignInMonth?) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // 普通签到日历
        signInMonthItems(month)

        // 限定签到活动日历
        if (limited != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "限定签到",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            signInMonthItems(limited)
        }
    }
}

/**
 * 单个月历的星期标题、空白填充与日期格子
 */
private fun LazyGridScope.signInMonthItems(month: SignInMonth?) {
    val beijingZone = ZoneId.of("Asia/Shanghai")
    val nowBeijing = ZonedDateTime.now(beijingZone)
    // 优先使用服务端返回的年月，缺省时使用当前北京时间
    val currentMonth =
        if (month != null && month.year > 0 && month.month > 0) YearMonth.of(month.year, month.month)
        else YearMonth.from(nowBeijing)
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.atDay(1)
    // ISO标准：周一=1, 周日=7。调整为：周一=0, 周日=6
    val dayOfWeekOffset = (firstDayOfMonth.dayOfWeek.value - 1) % 7

    // 星期标题
    val weekDays = listOf("一", "二", "三", "四", "五", "六", "日")
    items(weekDays.size) { index ->
        Box(
            modifier = Modifier.aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = weekDays[index],
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // 空白填充（月初前的空白天数）
    items(dayOfWeekOffset) {
        Box(modifier = Modifier.aspectRatio(1f))
    }

    // 日期格子
    items(daysInMonth) { index ->
        val day = index + 1
        // 使用北京时间判断是否为今天
        val isToday = day == nowBeijing.dayOfMonth && currentMonth == YearMonth.from(nowBeijing)

        // 该日奖励与签到/补签状态直接来自服务端
        val reward = month?.days?.firstOrNull { it.day == day }

        SignInDayCell(day = day, reward = reward, isToday = isToday)
    }
}

/**
 * 签到日历日期格子：展示当日奖励图标与签到/补签状态
 */
@Composable
private fun SignInDayCell(
    day: Int,
    reward: SignInRewardDay?,
    isToday: Boolean
) {
    val isSigned = reward?.isSigned == true
    val isRepair = reward?.isRepair == true

    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp)),
        border = if (isToday) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // 背景图片（无论是否已签到都显示）
            if (reward?.itemPic?.isNotEmpty() == true) {
                AsyncImage(
                    model = reward.itemPic,
                    contentDescription = reward.itemName,
                    modifier = Modifier.fillMaxSize(),
                    alpha = if (isSigned || isRepair) 0.5f else 1.0f // 已签到/补签50%，未签到100%
                )
            }

            // 半透明遮罩（仅已签到/补签用黑色）
            if (isSigned || isRepair) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                )
            }

            // 内容层
            if (isSigned || isRepair) {
                // 已签到/补签：居中显示日期和文字
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 日期数字
                    Text(
                        text = day.toString(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White
                        )
                    )

                    // 签到状态文字
                    Text(
                        text = if (isRepair) "已补签" else "已签到",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            } else {
                // 未签到：左上角显示日期，右下角显示奖励数量

                // 日期数字（左上角，带小遮罩）
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = day.toString(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White
                        )
                    )
                }

                // 奖励数量（右下角，带小遮罩，>=1000 显示 x1k 缩写）
                if (reward != null && reward.itemCount > 0) {
                    val countText = if (reward.itemCount >= 1000) {
                        "x${reward.itemCount / 1000}k"
                    } else {
                        "x${reward.itemCount}"
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .background(
                                Color.Black.copy(alpha = 0.6f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * 任务标签页内容
 */
@Composable
private fun TaskTabContent() {
    val viewModel: TaskViewModel = viewModel()
    val taskData by viewModel.taskData.observeAsState(null)
    val loading by viewModel.loading.observeAsState(false)

    if (loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LoadingSop(size = 160.dp)
        }
    } else if (taskData == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("暂无任务数据")
        }
    } else {
        // 使用 Column 包裹两个 LazyColumn
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 日常任务列表


            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp, top = 16.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "日常任务",
                            style = MaterialTheme.typography.titleLarge
                        )

                        IconButton(onClick = { viewModel.refreshTasks() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "刷新"
                            )
                        }
                    }
                }
                taskData?.dailyTask?.forEach { task ->
                    item {
                        TaskCard(
                            title = task.taskName,
                            content = task.taskContext,
                            progress = task.completeCount,
                            target = task.maxCompleteCount,
                            isCompleted = task.completed
                        )
                    }
                }
                item {
                    Text(
                        text = "更多任务",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp, top = 16.dp, bottom = 8.dp)
                    )
                }
                taskData?.moreTask?.forEach { task ->
                    item {
                        TaskCard(
                            title = task.taskName,
                            content = task.taskContext,
                            progress = task.completeCount,
                            target = task.maxCompleteCount,
                            isCompleted = task.completed
                        )
                    }
                }
            }
        }
    }
}

/**
 * 任务卡片组件
 */
@Composable
private fun TaskCard(
    title: String,
    content: String,
    progress: Int,
    target: Int,
    isCompleted: Boolean
) {
    // 根据任务进度确定背景颜色
    val backgroundColor = when {
        isCompleted -> Color.Green  // 已完成：绿色
        progress > 0 -> Color.Yellow // 进行中：黄色
        else -> Color.Red  // 未开始：红色
    }.copy(alpha = 0.3f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // 任务标题和完成状态
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                // 完成标记
                if (isCompleted) {
                    Text(
                        text = "✓ 已完成",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 任务内容
            if (content.isNotEmpty()) {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // 任务进度（数字）
            Text(
                text = "进度: $progress/$target",
                style = MaterialTheme.typography.bodySmall,
                color = if (isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/**
 * 兑换标签页内容
 */
@Composable
private fun ExchangeTabContent() {
    val viewModel: ExchangeViewModel = viewModel()
    val exchangeableItems by viewModel.exchangeableItems.observeAsState(emptyList())
    val loading by viewModel.loading.observeAsState(false)

    if (loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LoadingSop(size = 160.dp)
        }
    } else if (exchangeableItems.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("暂无可兑换道具")
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(exchangeableItems.size) { index ->
                val item = exchangeableItems[index]
                ExchangeableItemCard(
                    item = item,
                    onExchange = { viewModel.exchangeItem(item.exchangeId) }
                )
            }
        }
    }
}

/**
 * 可兑换道具卡片组件
 */
@Composable
private fun ExchangeableItemCard(
    item: ExchangeableItem,
    onExchange: () -> Unit
) {
    // 在卡片内部管理兑换状态
    var isExchanging by remember { mutableStateOf(false) }

    // 从道具信息中复制已兑换数量，并在本地管理
    var exchangeCount by remember { mutableIntStateOf(item.exchangeCount) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 道具图片
            if (item.itemPic.isNotEmpty()) {
                AsyncImage(
                    model = item.itemPic,
                    contentDescription = item.itemName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("无图")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 道具名称和数量
            Text(
                text = "${item.itemName} x ${item.itemCount}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )

            // 单价（消耗积分）
            Text(
                text = "${item.useScore}积分",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp)
            )

            // 已兑换次数和可兑换最大次数
            Text(
                text = "$exchangeCount/${item.maxExchangeCount}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )

            // 兑换周期
            Text(
                text = item.cycle.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 兑换按钮
            Button(
                onClick = {
                    isExchanging = true
                    onExchange()
                    // 兑换成功后，本地更新已兑换数量
                    exchangeCount++
                    isExchanging = false
                },
                enabled = !isExchanging && exchangeCount < item.maxExchangeCount,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isExchanging) {
                    LoadingSop(size = 16.dp)
                } else {
                    Text(
                        text = if (exchangeCount >= item.maxExchangeCount) "已达上限" else "兑换",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * 签到历史标签页内容 - 签到领取记录
 */
@Composable
private fun SignInHistoryTabContent() {
    val viewModel: TaskViewModel = viewModel()
    val signInHistoryPagingItems = viewModel.signInHistoryFlow.collectAsLazyPagingItems()

    // 使用 LazyColumn 显示签到领取记录
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(signInHistoryPagingItems.itemCount) { index ->
            val record = signInHistoryPagingItems[index]
            if (record != null) {
                SignInHistoryCard(record = record)
            }
        }

        // 加载状态
        if (signInHistoryPagingItems.loadState.append is LoadState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSop(size = 32.dp)
                }
            }
        }

        // 初始加载状态
        if (signInHistoryPagingItems.loadState.refresh is LoadState.Loading && signInHistoryPagingItems.itemCount == 0) {
            item {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSop(size = 160.dp)
                }
            }
        }

        // 空数据状态
        if (signInHistoryPagingItems.loadState.refresh is LoadState.NotLoading && signInHistoryPagingItems.itemCount == 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("暂无签到领取记录")
                }
            }
        }
    }
}

/**
 * 签到领取记录卡片组件
 */
@Composable
private fun SignInHistoryCard(record: SignInHistory.Item) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // 奖励内容
            Text(
                text = record.rewardItems,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 领取时间 (Unix秒级时间戳)
            Text(
                text = DEFAULT_DATE_TIME_FORMATTER.format(record.createTime.secToZdt()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 历史标签页内容 - 积分历史
 */
@Composable
private fun HistoryTabContent() {
    val viewModel: TaskViewModel = viewModel()
    val scoreLogPagingItems = viewModel.scoreLogFlow.collectAsLazyPagingItems()

    // 使用 LazyColumn 显示积分历史
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(scoreLogPagingItems.itemCount) { index ->
            val scoreLog = scoreLogPagingItems[index]
            if (scoreLog != null) {
                ScoreLogCard(scoreLog = scoreLog)
            }
        }

        // 加载状态
        if (scoreLogPagingItems.loadState.append is LoadState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSop(size = 32.dp)
                }
            }
        }

        // 初始加载状态
        if (scoreLogPagingItems.loadState.refresh is LoadState.Loading && scoreLogPagingItems.itemCount == 0) {
            item {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSop(size = 160.dp)
                }
            }
        }

        // 空数据状态
        if (scoreLogPagingItems.loadState.refresh is LoadState.NotLoading && scoreLogPagingItems.itemCount == 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("暂无积分历史记录")
                }
            }
        }
    }
}

/**
 * 积分历史记录卡片组件
 */
@Composable
private fun ScoreLogCard(scoreLog: ScoreLog) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 原因
                Text(
                    text = scoreLog.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 时间
                Text(
                    text = DEFAULT_DATE_TIME_FORMATTER.format(scoreLog.logDateTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 积分变动量
            Text(
                text = "${if (scoreLog.score > 0) "+" else ""}${scoreLog.score}",
                style = MaterialTheme.typography.titleMedium,
                color = if (scoreLog.score > 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}
