package kot.gin.gf2exiliumbbs.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.viewModel.GameDataViewModel
import kot.gin.retrofit.response.game.HeroInfo

/**
 * 角色列表（编辑公开角色）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroListRoute(route: Route.HeroList, onNav: (Route) -> Unit) {
    val viewModel = viewModel { GameDataViewModel(0) }
    val gameData by viewModel.gameData.observeAsState()
    val heroList by viewModel.heroList.observeAsState()
    val loading by viewModel.heroLoading.observeAsState(false)
    val submitting by viewModel.submitting.observeAsState(false)

    // 已选择的角色 ID 列表，保持勾选顺序 - 从gameData初始化
    val selectedIds = remember { mutableStateListOf<Int>() }

    // 从gameData初始化已选角色
    LaunchedEffect(gameData) {
        gameData?.heroList?.map { it.id }?.let { ids ->
            selectedIds.clear()
            selectedIds.addAll(ids)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadGameData()
        viewModel.loadHeroList()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("编辑公开角色") },
                navigationIcon = {
                    IconButton(onClick = { onNav(Route.GameData()) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    // 清空按钮
                    TextButton(
                        onClick = { selectedIds.clear() },
                        enabled = selectedIds.isNotEmpty()
                    ) {
                        Text("清空")
                    }
                    TextButton(
                        onClick = {
                            viewModel.submitHeroSeq(selectedIds.toList()) {
                                // 保存成功后刷新游戏数据和角色列表
                                viewModel.loadGameData()
                                viewModel.loadHeroList()
                            }
                        },
                        enabled = !submitting
                    ) {
                        if (submitting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Text("保存")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (loading) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingSop(80.dp)
            }
        } else if (heroList.isNullOrEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("暂无角色数据", fontSize = 16.sp)
            }
        } else {
            // 使用单个 LazyVerticalGrid，避免嵌套滚动问题
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // 标题项 - 跨3列
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(3) }) {
                    Text(
                        text = "所有角色",
                        modifier = Modifier.padding(8.dp, 8.dp, 8.dp, 4.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 角色卡片
                items(heroList!!) { hero ->
                    val isSelected = hero.heroId in selectedIds
                    val orderIndex = if (isSelected) selectedIds.indexOf(hero.heroId) + 1 else null
                    HeroCard(
                        hero = hero,
                        isSelected = isSelected,
                        orderIndex = orderIndex,
                        onToggle = {
                            if (isSelected) {
                                selectedIds.remove(hero.heroId)
                            } else {
                                selectedIds.add(hero.heroId)
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * 角色卡片组件
 */
@Composable
private fun HeroCard(
    hero: HeroInfo,
    isSelected: Boolean,
    orderIndex: Int?,
    onToggle: () -> Unit
) {
    val imageUrl = if (hero.skin.isNotEmpty()) hero.skin else hero.showPic

    Card(
        modifier = Modifier
            .height(180.dp)
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 角色图片
            if (imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = hero.name,
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentScale = ContentScale.FillBounds
                )
            }

            // 右上角圆点
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(24.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    // 选中状态：红色背景 + 序号
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .then(
                                Modifier.background(Color.Red)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = orderIndex?.toString() ?: "",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // 未选中状态：灰色圆点
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .then(
                                androidx.compose.ui.Modifier.background(
                                    Color.Gray.copy(alpha = 0.5f)
                                )
                            )
                    )
                }
            }

            // 底部信息
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 角色等级 + 椎体（对齐游戏数据界面格式）
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Lv.${hero.heroLevel}",
                        fontSize = 14.sp,
                        color = Color.Black,
                    )
                    if (hero.heroGrade > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "✦${hero.heroGrade}",
                            color = Color(0xFFFFD700),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
