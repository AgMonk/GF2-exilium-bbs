package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StackedBarChart
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.composable.Avatar
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.TabInfo
import kot.gin.gf2exiliumbbs.composable.TabRowPager
import kot.gin.gf2exiliumbbs.utils.copyText
import kot.gin.gf2exiliumbbs.viewModel.GameDataViewModel
import kot.gin.retrofit.response.game.GameData
import kot.gin.retrofit.response.game.Hero

/**
 * 游戏数据页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDataRoute(route: Route.GameData, onNav: (Route) -> Unit) {
    val userId = route.userId ?: 0
    val viewModel = viewModel { GameDataViewModel(userId) }
    val gameData by viewModel.gameData.observeAsState()
    val loading by viewModel.loading.observeAsState(false)
    val context = LocalContext.current
    val account by viewModel.account.observeAsState()
    val isCurrentUser = userId == account?.uid || userId == 0

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("游戏数据") },
                actions = {
                    if (isCurrentUser) {
                        // 跳转隐私修改
                        IconButton(onClick = {
                            onNav(Route.PrivacySettings)
                        }) {
                            Icon(Icons.Filled.PrivacyTip, contentDescription = "隐私设置")
                        }
                        // 跳转角色列表
                        IconButton(onClick = {
                            onNav(Route.HeroList)
                        }) {
                            Icon(Icons.Filled.PersonPin, contentDescription = "角色列表")
                        }
                    }
                    MessageActionButton(onNav = onNav)
                    // 复制链接按钮
                    IconButton(onClick = {
                        val link = "https://gf2-bbs.exiliumgf.com/m/otherData?id=${route.userId}"
                        context.copyText(link, "链接已复制")
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "复制链接")
                    }
                    // 刷新按钮
                    IconButton(onClick = {
                        viewModel.loadGameData()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }

                }
            )
        }
    ) { innerPadding ->
        if (loading) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingSop(size = 120.dp)
            }
        } else if (gameData != null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // 顶部账号信息
                gameData?.let { data ->
                    AccountInfoCard(data = data, onNav = onNav)

                    Spacer(modifier = Modifier.height(8.dp))

                    // 根据show字段动态生成标签页
                    val userInfo = data.userInfo
                    val tabList = mutableListOf<TabInfo>()

                    if (userInfo.showBase) {
                        tabList.add(TabInfo(text = "统计", iconVector = Icons.Filled.StackedBarChart) {
                            BaseInfoTab(data = data)
                        })
                    }

                    if (userInfo.showHero) {
                        tabList.add(TabInfo(text = "角色", iconVector = Icons.Filled.PersonPin) {
                            HeroListTab(data = data)
                        })
                    }

                    if (userInfo.showStage) {
                        tabList.add(TabInfo(text = "战绩", iconVector = Icons.Filled.Stars) {
                            StageInfoTab(data = data)
                        })
                    }

                    if (userInfo.showTheme) {
                        tabList.add(TabInfo(text = "活动", iconVector = Icons.Filled.CalendarMonth) {
                            ThemeEventTab(data = data)
                        })
                    }

                    // 使用TabRowPager显示标签页
                    if (tabList.isNotEmpty()) {
                        TabRowPager(
                            modifier = Modifier.weight(1f),
                            tabList = tabList
                        )
                    }
                }
            }
        }
    }
}

/**
 * 账号信息卡片
 */
@Composable
private fun AccountInfoCard(data: GameData, onNav: (Route) -> Unit) {
    val context = LocalContext.current
    val userInfo = data.userInfo

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 头像
            Avatar(
                size = 64.dp,
                avatar = userInfo.avatar
            )

            // 用户信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {

                    // 昵称
                    Text(
                        text = userInfo.nickName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    // 等级
                    Text(
                        text = "Lv.${userInfo.level}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    // UID - 点击复制
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable {
                                context.copyText(userInfo.gameUid.toString(), "UID已复制")
                            }
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                            )
                    ) {
                        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "复制UID",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${userInfo.gameUid}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier

                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }


                // 班组名
                if (userInfo.guildName.isNotEmpty()) {
                    Text(
                        text = "班组: ${userInfo.guildName}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 基础信息标签页
 */
@Composable
private fun BaseInfoTab(data: GameData) {
    val baseInfo = data.baseInfo

    //todo 额外添加一些统计信息

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InfoItem(label = "主线关卡", value = baseInfo.mainStage)
        InfoItem(label = "活跃天数", value = "${baseInfo.activeDays}天")
        InfoItem(label = "角色数量", value = "${baseInfo.heroCount}个")
        InfoItem(label = "武器数量", value = "${baseInfo.weaponCount}个")
        InfoItem(label = "皮肤数量", value = "${baseInfo.skinCount}个")
        InfoItem(label = "成就数量", value = "${baseInfo.achievementCount}个")
    }
}

/**
 * 持有角色标签页
 */
@Composable
private fun HeroListTab(data: GameData) {
    val heroes = data.heroList

    if (heroes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("暂无角色数据", fontSize = 16.sp)
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(heroes.size) { index ->
                HeroCard(hero = heroes[index])
            }
        }
    }
}

/**
 * 角色卡片组件
 */
@Composable
private fun HeroCard(hero: Hero) {
    // 按照 skin > showPic 优先级显示角色图片
    val imageUrl = if (hero.skin.isNotEmpty()) hero.skin else hero.showPic

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 角色图片
            if (imageUrl.isNotEmpty()) {
                coil3.compose.AsyncImage(
                    model = imageUrl,
                    contentDescription = hero.name,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 底部信息层叠显示
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    //                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 角色等级
                Text(
                    text = "Lv.${hero.lv}",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * 战绩标签页（占位）
 */
@Composable
private fun StageInfoTab(data: GameData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("战绩功能开发中", fontSize = 16.sp)
    }
}

/**
 * 活动参与标签页（占位）
 */
@Composable
private fun ThemeEventTab(data: GameData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("活动参与功能开发中", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("共${data.themeInfo.size}个活动", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * 信息项组件
 */
@Composable
private fun InfoItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}