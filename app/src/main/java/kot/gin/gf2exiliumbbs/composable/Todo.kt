package kot.gin.gf2exiliumbbs.composable

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun TodoComp(name: String) {
    Text(text = "待开发页面：$name")
}