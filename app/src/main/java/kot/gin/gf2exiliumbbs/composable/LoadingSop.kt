package kot.gin.gf2exiliumbbs.composable

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import kot.gin.gf2exiliumbbs.R

@Composable
fun LoadingSop(size: Dp = 32.dp) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(R.drawable.loading)
            .build(),
        contentDescription = "Loading动画",
        modifier = Modifier.size(size)
    )
}

@Composable
fun LoadingCircular(size: Dp = 64.dp) {
    CircularProgressIndicator(modifier = Modifier.size(size))
}