package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kot.gin.gf2exiliumbbs.composable.TodoComp

/**
 * 话题详情
 */
@Composable
fun ThemeRoute(route: Route.Theme, onNav: (Route) -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TodoComp("话题: ${route.themeId}")
        }
    }
}