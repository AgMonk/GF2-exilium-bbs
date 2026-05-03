package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.toastDev
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.OpenLinkActionButton
import kot.gin.gf2exiliumbbs.composable.RefreshActionButton
import kot.gin.gf2exiliumbbs.composable.SearchActionButton
import kot.gin.gf2exiliumbbs.composable.TodoComp
import kot.gin.gf2exiliumbbs.viewModel.CategoryViewModel
import java.time.ZoneId

@Composable
fun CategoryRoute(route: Route.Category, onNav: (Route) -> Unit) {
    if (route.categoryId == 100) {
        FollowedTopics(onNav = onNav)
    } else {
        CategoryTopics(route.categoryId, onNav = onNav)
    }
}

@Composable
private fun FollowedTopics(onNav: (Route) -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TodoComp("关注主题")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryTopics(categoryId: Int, onNav: (Route) -> Unit) {
    val viewModel: CategoryViewModel = viewModel()
    val categories by viewModel.categoryDataSource.also { it.firstQuery() }.data.observeAsState(listOf())
    val toppedTopics by viewModel.findToppedTopicDataSource(categoryId).also { it.firstQuery() }.data.observeAsState(listOf())

    fun openTopic(topicId: Int) = onNav(Route.Topic(topicId))

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(categories.firstOrNull { it.id == categoryId }?.name ?: "版面名称") },
                //  右侧菜单按钮
                actions = {
                    OpenLinkActionButton(onNav = onNav)
                    MessageActionButton(onNav = onNav)
                    SearchActionButton(onNav = onNav)
                    RefreshActionButton {
                        toastDev("刷新页面")
                    }
                }
            )
        })
    { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            // 置顶贴
            items(toppedTopics) {
                Card(
                    border = BorderStroke(2.dp, CardDefaults.cardColors().disabledContentColor),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .padding(2.dp)
                        .fillMaxWidth()
                        .clickable {
                            openTopic(it.topicId)
                        }
                ) {
                    Row(modifier = Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(it.type)
                        Column {
                            // 标题
                            Text(it.title, fontWeight = FontWeight.Bold, fontSize = 22.sp, maxLines = 2)
                            // 时间
                            Text(
                                it.createDateTime.withZoneSameInstant(ZoneId.systemDefault()).format(SIMPLE_DATE_TIME_FORMATTER),
                                modifier = Modifier.graphicsLayer { alpha = 0.7f })

                        }
                    }
                }
            }

            // todo 常规贴
        }
    }
}
