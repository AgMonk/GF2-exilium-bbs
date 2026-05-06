package kot.gin.gf2exiliumbbs.composable

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import kot.gin.gf2exiliumbbs.MainActivity
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.viewModel.MessageViewModel

@Composable
fun MessageActionButton(onNav: (Route) -> Unit) {
    val viewModel: MessageViewModel = viewModel(viewModelStoreOwner = LocalActivity.current as MainActivity)
    viewModel.autoRefresh.postValue(true)
    val unreadCount by viewModel.unreadCount.observeAsState()
    IconButton(onClick = { onNav(Route.Message) }) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(imageVector = Icons.Filled.Mail, contentDescription = "提醒消息")
            val total = unreadCount?.total ?: 0
            if (total > 0) {
                Badge(modifier = Modifier.offset(4.dp, (-4).dp)) {
                    Text(text = total.toString())
                }
            }
        }
    }
}

@Composable
fun SearchActionButton(onNav: (Route) -> Unit) {
    IconButton(onClick = { onNav(Route.Search) }) {
        Icon(imageVector = Icons.Filled.Search, contentDescription = "搜索")
    }
}

@Composable
fun OpenLinkActionButton(onNav: (Route) -> Unit) {
    IconButton(onClick = { App.toastDev("打开链接") }) {
        Icon(imageVector = Icons.Filled.Link, contentDescription = "打开链接")
    }
}

@Composable
fun RefreshActionButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = Icons.Filled.Refresh, contentDescription = "刷新")
    }
}

@Composable
fun NewActionButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = Icons.Filled.Add, contentDescription = "新增")
    }
}