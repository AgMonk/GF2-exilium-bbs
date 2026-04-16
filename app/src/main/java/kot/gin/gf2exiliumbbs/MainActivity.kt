package kot.gin.gf2exiliumbbs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.ui.theme.GF2exiliumbbsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GF2exiliumbbsTheme {
                // 路由返回栈, 默认为 Home
                val backStack = rememberNavBackStack(Route.Home)
                // 配置路由
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    NavDisplay(
                        modifier = modifier,
                        backStack = backStack,
                        entryProvider = entryProvider {
                            entry<Route.Home> { Greeting("Android1") }
                            entry<Route.Configuration> { Greeting("Configuration") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}