package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kot.gin.gf2exiliumbbs.composable.TodoComp

/**
 * 攻略主题列表
 */
@Composable
fun StrategyTopicRoute(route: Route.StrategyTopic, onNav: (Route) -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TodoComp("攻略主题列表: ${route.classifyId}")
        }
    }
}