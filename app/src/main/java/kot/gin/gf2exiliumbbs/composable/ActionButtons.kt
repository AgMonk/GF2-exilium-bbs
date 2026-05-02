package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.viewModel.MessageViewModel

@Composable
fun MessageActionButton(onNav: (Route) -> Unit) {
    val viewModel: MessageViewModel = viewModel()
    val unreadCount by viewModel.unreadCount.observeAsState(0)
    IconButton(onClick = { onNav(Route.Message) }) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(imageVector = Icons.Filled.Mail, contentDescription = "提醒消息")
            if (unreadCount > 0) {
                Badge(modifier = Modifier.offset(4.dp, (-4).dp)) {
                    Text(text = unreadCount.toString())
                }
            }
        }
    }
}