package kot.gin.gf2exiliumbbs.datasource

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kot.gin.gf2exiliumbbs.composable.LoadingSop
import kot.gin.gf2exiliumbbs.datasource.base.DataSource
import kot.gin.gf2exiliumbbs.datasource.base.LoadStatus
import kot.gin.retrofit.exception.GF2Exception

/**
 * 封装静态数据源的显示界面，提供加载动画、加载异常的显示界面，点击重新加载
 * @param ds 数据源
 * @param modifier 容器修饰器
 * @param content 显示内容
 */
@Composable
fun <D> DataSourceBox(
    ds: DataSource<*, D>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp)
        .height(120.dp),
    content: @Composable (data: D) -> Unit
) {
    ds.firstQuery()

    val status by ds.status.observeAsState(LoadStatus.PREPARED)
    val data by ds.data.observeAsState()
    if (status == LoadStatus.LOADING) {
        LoadingBox(modifier, ds)
    } else if (status == LoadStatus.ERROR) {
        ErrorBox(modifier, ds)
    } else if (data != null) {
        content(data!!)
    }
}

@Composable
fun <D> ErrorBox(modifier: Modifier, ds: DataSource<*, D>) {
    val throwable by ds.throwable.observeAsState()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clickable {
                ds.query()
            }
            .padding(4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = Icons.Filled.WarningAmber, contentDescription = "警告信息")
            throwable?.let {
                if (it is GF2Exception) {
                    Text("加载失败(${it.code}): ${it.message}")
                } else {
                    Text("${it.message}")
                }
            }
        }
    }
}

@Composable
fun <D> LoadingBox(modifier: Modifier, ds: DataSource<*, D>) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.clickable {
            ds.query()
        }
    ) { LoadingSop(80.dp) }
}
