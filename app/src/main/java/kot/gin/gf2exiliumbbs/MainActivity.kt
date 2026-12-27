package kot.gin.gf2exiliumbbs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.routes.AccountRoute
import kot.gin.gf2exiliumbbs.routes.AppReleaseRoute
import kot.gin.gf2exiliumbbs.routes.CategoryRoute
import kot.gin.gf2exiliumbbs.routes.CommentRoute
import kot.gin.gf2exiliumbbs.routes.GameDataRoute
import kot.gin.gf2exiliumbbs.routes.HeroListRoute
import kot.gin.gf2exiliumbbs.routes.HomeRoute
import kot.gin.gf2exiliumbbs.routes.ImagePreview
import kot.gin.gf2exiliumbbs.routes.LoginByBrowserRoute
import kot.gin.gf2exiliumbbs.routes.LoginByCodeRoute
import kot.gin.gf2exiliumbbs.routes.MessageRoute
import kot.gin.gf2exiliumbbs.routes.PrivacySettingsRoute
import kot.gin.gf2exiliumbbs.routes.ProfileRoute
import kot.gin.gf2exiliumbbs.routes.PublishRoute
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.routes.SearchRoute
import kot.gin.gf2exiliumbbs.routes.StrategyCollectionRoute
import kot.gin.gf2exiliumbbs.routes.ThemeCenterRoute
import kot.gin.gf2exiliumbbs.routes.ThemeRoute
import kot.gin.gf2exiliumbbs.routes.TopicHistoryRoute
import kot.gin.gf2exiliumbbs.routes.TopicRoute
import kot.gin.gf2exiliumbbs.routes.UserCenterRoute
import kot.gin.gf2exiliumbbs.ui.theme.AppTheme
import kot.gin.gf2exiliumbbs.viewModel.LaunchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                // 路由返回栈, 默认为 Home
                val backStack = rememberNavBackStack(Route.Home)
                // 导航到某个页面
                val onNav: (route: Route) -> Unit = fun(route) {
                    backStack.add(route)
                }
                // 返回
                val onBack: (route: Route) -> Unit = fun(route: Route) {
                    // 如果当前页面就是要返回的页面，则删除，防止执行回调前手动退出后回调重复退出
                    if (backStack.lastOrNull() == route) backStack.removeLastOrNull()
                }

                //                 开发测试
                //                backStack.add(Route.Publish(PublishType.COMMENT_NEW, topicId = 127193))
                //                backStack.add(Route.UserCenter(10909))
                //                backStack.add(Route.UserCenter(11798))
                //                backStack.add(Route.UserCenter(0))
//                backStack.add(Route.Topic(129079))

                // 测试特定路由
                //                onNav(Route.Login)
                val launchViewModel = viewModel<LaunchViewModel>()
                val completed by launchViewModel.completed.observeAsState(false)
                val loading by launchViewModel.loading.observeAsState(false)
                val wait by launchViewModel.wait.observeAsState(false)
                val logFlow by launchViewModel.logFlow.collectAsState()

                // 配置路由
                if (!completed || wait) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column {
                            LoadingSop(100.dp)
                            LazyColumn {
                                items(items = logFlow) { Text(it) }
                            }
                            // 手动关闭信息流
                            if (!loading && wait)
                                Button(onClick = { launchViewModel.wait.postValue(false) }) { Text("确认") }
                        }
                    }
                } else NavDisplay(
                    entryDecorators = listOf(
                        // Add the default decorators for managing scenes and saving state
                        rememberSaveableStateHolderNavEntryDecorator(),
                        // Then add the view model store decorator
                        rememberViewModelStoreNavEntryDecorator()
                    ),
                    backStack = backStack,
                    entryProvider = entryProvider {
                        entry<Route.Home> { HomeRoute(onNav = onNav) }
                        entry<Route.Search> { SearchRoute(onNav = onNav) }
                        entry<Route.UserCenter> { UserCenterRoute(it, onNav = onNav) }
                        entry<Route.Account> { AccountRoute(onNav = onNav) }
                        entry<Route.LoginByBrowser> { LoginByBrowserRoute(route = it, onBack = { onBack(it) }) }
                        entry<Route.LoginByCode> { LoginByCodeRoute(route = it, onBack = { onBack(it) }, onNav = onNav) }
                        entry<Route.Message> { MessageRoute(onNav = onNav) }
                        entry<Route.AppRelease> { AppReleaseRoute(onBack = { onBack(it) }) }
                        entry<Route.Topic> { TopicRoute(it, onNav = onNav) }
                        entry<Route.Comment> { CommentRoute(it, onNav = onNav) }
                        entry<Route.Category> { CategoryRoute(it, onNav = onNav) }
                        entry<Route.Theme> { ThemeRoute(it, onNav = onNav) }
                        entry<Route.ThemeCenter> { ThemeCenterRoute(it, onNav = onNav) }
                        entry<Route.GameData> { GameDataRoute(it, onNav = onNav) }
                        entry<Route.Profile> { ProfileRoute(onNav = onNav) }
                        entry<Route.PrivacySettings> { PrivacySettingsRoute(onNav = onNav) }
                        entry<Route.Publish> { PublishRoute(it, onNav = onNav, onBack = { onBack(it) }) }
                        entry<Route.ImagePreview> { ImagePreview(it, onNav = onNav) }
                        entry<Route.HeroList> { HeroListRoute(it, onNav = onNav) }
                        entry<Route.TopicHistory> { TopicHistoryRoute(it, onNav = onNav) }
                        entry<Route.StrategyCollection> { StrategyCollectionRoute(it, onNav = onNav) }
                    },
                    // 前进动画：新页面从右侧滑入，当前页面向左侧滑出
                    transitionSpec = {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween()
                        ) togetherWith slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween()
                        )
                    },
                    // 后退操作预测动画
                    predictivePopTransitionSpec = {
                        slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = tween()
                        ) togetherWith slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween()
                        )
                    },
                )
            }
        }
    }
}