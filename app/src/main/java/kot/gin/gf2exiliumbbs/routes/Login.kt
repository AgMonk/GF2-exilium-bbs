package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.iLog
import kot.gin.gf2exiliumbbs.viewModel.AccountViewModel

@Composable
fun LoginRoute(onNav: (Route) -> Unit) {
    val accountViewModel: AccountViewModel = viewModel()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Text("登录")
            Button(onClick = {
                accountViewModel.login {
                    iLog("登录成功")
                }
            }) { }
        }
    }
}