package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import kot.gin.gf2exiliumbbs.composable.TodoComp
import kot.gin.gf2exiliumbbs.viewModel.CategoryViewModel

@Composable
fun CategoryRoute(route: Route.Category, onNav: (Route) -> Unit) {
    if (route.categoryId == 100) {
        FollowedTopics()
    } else {
        CategoryTopics(route.categoryId)
    }
}

@Composable
private fun FollowedTopics() {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TodoComp("关注主题")
        }
    }
}

@Composable
private fun CategoryTopics(categoryId: Int) {
    val viewModel: CategoryViewModel = viewModel()
    val ds = viewModel.findToppedTopicDataSource(categoryId)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TodoComp("版面主题: $categoryId")
        }
    }
}