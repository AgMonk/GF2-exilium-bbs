package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.composable.MessageActionButton
import kot.gin.gf2exiliumbbs.composable.SimpleDateTime
import kot.gin.gf2exiliumbbs.composable.ZebraBox
import kot.gin.gf2exiliumbbs.viewModel.StrategyCollectionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyCollectionRoute(route: Route.StrategyCollection, onNav: (Route) -> Unit) {
    val viewModel: StrategyCollectionViewModel = viewModel { StrategyCollectionViewModel(route.id) }
    val collectionData by viewModel.collectionData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (collectionData?.imgUrl?.isNotEmpty() == true) {
                            AsyncImage(
                                model = collectionData!!.imgUrl,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(collectionData?.name ?: "攻略集")
                    }
                },
                actions = {
                    MessageActionButton(onNav = onNav)
                    IconButton(onClick = {
                        viewModel.loadData()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingSop(64.dp)
            }
        } else {
            val posts = collectionData?.postList ?: listOf()
            LazyColumn(
                modifier = Modifier.padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(posts.size) { index ->
                    val post = posts[index]
                    ZebraBox(
                        index = index,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onNav(Route.Topic(post.id))
                            },
                        content = {
                            Column(Modifier.padding(4.dp)) {
                                Row {
                                    Text(post.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                }
                                if (post.content.isNotEmpty()) Text(
                                    post.content,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.graphicsLayer { alpha = 0.6f }
                                )

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${post.userName}")
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("浏览 ${post.viewNumber}")
                                        post.publishDateTime?.also { SimpleDateTime(it) }
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

