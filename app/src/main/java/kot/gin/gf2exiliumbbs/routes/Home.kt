package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.R
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.release.GithubRelease
import kot.gin.gf2exiliumbbs.release.RELEASE_STARTUP_CHECK_INTERVAL_MILLIS
import kot.gin.gf2exiliumbbs.release.ReleaseRepository
import kot.gin.gf2exiliumbbs.routes.home.Community
import kot.gin.gf2exiliumbbs.routes.home.Daily
import kot.gin.gf2exiliumbbs.routes.home.Setting
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel
import kotlinx.coroutines.launch


/**
 * 页面状态
 * @param name 页面名称（底部导航按钮名称）
 * @param icon 底部导航栏icon
 * @param content 页面正文内容
 * @constructor
 */
private data class PageState(
    val name: String, val icon: @Composable () -> Unit, val content: @Composable () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoute(onNav: (Route) -> Unit) {
    val states = listOf(
        PageState("日常", { Icon(Icons.Rounded.DateRange, contentDescription = null) }, { Daily(onNav = onNav) }),
        PageState("社区", { Icon(Icons.Rounded.Home, contentDescription = null) }, { Community(onNav = onNav) }),
        PageState("设置", { Icon(Icons.Rounded.Settings, contentDescription = null) }, { Setting(onNav = onNav) }),
    )
    // 选中的index
    var selectedIndex by remember { mutableIntStateOf(1) }
    // 分页器状态
    val pagerState = rememberPagerState(pageCount = { states.size }, initialPage = selectedIndex)
    val coroutineScope = rememberCoroutineScope()
    // 监控当前页的变化，切换页面时同步修改  selectedIndex 的值，无论是通过手势操作还是点击按钮均会触发
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            selectedIndex = page
        }
    }
    // 启动静默检查新版本：冷启动只查一次，距上次检查 ≥24h 才发请求。
    // 只查 GitHub 正式版 Release；失败静默（不 toast、不重试），不做下载/安装。
    var pendingRelease by remember { mutableStateOf<GithubRelease?>(null) }
    LaunchedEffect(Unit) {
        if (!MMKVPreference.checkReleaseOnStartup) return@LaunchedEffect
        val now = System.currentTimeMillis()
        val last = MMKVPreference.lastReleaseCheckAt
        if (last > 0 && now - last < RELEASE_STARTUP_CHECK_INTERVAL_MILLIS) return@LaunchedEffect
        // 先记时刻再请求：断网/超时也算「查过了」，避免每次冷启动都白等超时
        MMKVPreference.lastReleaseCheckAt = now
        pendingRelease = ReleaseRepository.checkOnStartup(App.INSTANCE.versionName)
    }

    // 界面
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    ModalNavigationDrawer(
        drawerContent = { DrawerContent(onNav = onNav) }, drawerState = drawerState
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(), topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(text = stringResource(R.string.app_name)) },
                    //  右侧菜单按钮
                    actions = {
                        OpenLinkActionButton(onNav = onNav)
                        MessageActionButton(onNav = onNav)
                        SearchActionButton(onNav = onNav)
                    },
                    // 左侧菜单按钮，控制抽屉开关
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch { drawerState.apply { if (isClosed) open() else close() } }
                        }) {
                            Icon(imageVector = Icons.Filled.Person, contentDescription = "用户按钮")
                        }
                    })
            },
            // 底部导航栏
            bottomBar = {
                NavigationBar {
                    states.forEachIndexed { index, state ->
                        NavigationBarItem(
                            // 按钮名称
                            label = { Text(state.name) },
                            // 按钮是否已选中，根据按钮序号与 selectedIndex 是否一致来决定
                            selected = selectedIndex == index,
                            // 点击按钮时的操作，通过 pagerState 切换页面
                            onClick = { coroutineScope.launch { pagerState.scrollToPage(index) } },
                            // 按钮的icon
                            icon = state.icon,
                        )
                    }
                }
            }) { innerPadding ->
            // 横向分页器
            HorizontalPager(
                state = pagerState, modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxHeight(), verticalAlignment = Alignment.Top
            ) {
                // 根据当前页数，展示对应页的正文内容
                    page ->
                states[page].content()
            }
        }
    }

    pendingRelease?.let { release ->
        AlertDialog(
            onDismissRequest = { pendingRelease = null },
            title = { Text("发现新版本") },
            text = {
                Text(
                    buildString {
                        append(release.tagName.orEmpty())
                        release.body?.takeIf { it.isNotBlank() }?.let {
                            append("\n\n")
                            append(it)
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRelease = null
                        onNav(Route.AppRelease)
                    },
                ) { Text("查看") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRelease = null }) { Text("稍后") }
            },
        )
    }
}

/**
 * 左侧抽屉内容：用户头像、个人中心，账号管理、提醒消息
 */
@Composable
private fun DrawerContent(onNav: (Route) -> Unit) {
    val accountViewModel: AccountViewModel = viewModel()
    fun routeUserCenter(userId: Int) = onNav(Route.UserCenter(userId))
        fun routeLogin() = onNav(Route.LoginByBrowser(true))
        fun routeLoginByCode() = onNav(Route.LoginByCode(true))
        fun routeAccount() = onNav(Route.Account)
    // 当前账号
    val account by accountViewModel.account.observeAsState()
    // 当前用户详情
    val user by accountViewModel.userDetail.observeAsState()
    // 用户反馈弹窗
    var feedbackVisible by remember { mutableStateOf(false) }

    ModalDrawerSheet(modifier = Modifier.requiredWidth(240.dp), content = {
        // 纵向排列
        Column {
            //  当前用户头像和昵称
            Box(modifier = Modifier.fillMaxWidth()) {
                if (account != null && user != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                routeUserCenter(account!!.uid)
                            }) {
                        AsyncImage(
                            model = user!!.avatar, contentDescription = null, modifier = Modifier
                                .clip(CircleShape)
                                .size(120.dp)
                        )
                        Text(user!!.nickName, modifier = Modifier.padding(16.dp))
                    }
                } else {
                    // 无用户信息 显示占位头像 点击验证码登录，并提供账号密码登录入口
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier
                            .fillMaxWidth()
                            .clickable { routeLoginByCode() }) {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = "占位头像", modifier = Modifier.size(120.dp))
                        Text("点击登录", modifier = Modifier.padding(16.dp))
                        Text(
                            text = "使用账号密码登录",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.clickable { routeLogin() }
                        )
                    }
                }
            }
        }
        // 横向分割线
        HorizontalDivider(Modifier.height(2.dp))

        NavigationDrawerItem(icon = {
            Icon(
                imageVector = Icons.Filled.AccountBox, contentDescription = "账号管理"
            )
        }, label = { Text("账号管理") }, selected = false, onClick = { routeAccount() })
        // 登录后显示
        if (account != null) {
            NavigationDrawerItem(
                icon = { Icon(imageVector = Icons.Filled.Person, contentDescription = "个人中心") },
                label = { Text("个人中心") },
                selected = false,
                onClick = { routeUserCenter(account!!.uid) })
            NavigationDrawerItem(icon = {
                Icon(
                    imageVector = Icons.Filled.EditNote, contentDescription = "个人资料"
                )
            }, label = { Text("个人资料") }, selected = false, onClick = {
                onNav(Route.Profile)
            })
            NavigationDrawerItem(icon = {
                Icon(
                    imageVector = Icons.Filled.PrivacyTip, contentDescription = "隐私设置"
                )
            }, label = { Text("隐私设置") }, selected = false, onClick = {
                onNav(Route.PrivacySettings)
            })
            NavigationDrawerItem(icon = {
                Icon(
                    imageVector = Icons.Filled.Feedback, contentDescription = "用户反馈"
                )
            }, label = { Text("用户反馈") }, selected = false, onClick = {
                feedbackVisible = true
            })
        }
        // 用户反馈弹窗
        if (feedbackVisible) {
            FeedbackDialog(onDismiss = { feedbackVisible = false })
        }
    })
}