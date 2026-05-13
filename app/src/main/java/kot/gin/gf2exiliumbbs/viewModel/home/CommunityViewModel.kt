package kot.gin.gf2exiliumbbs.viewModel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.datasource.BannerDataSource
import kot.gin.gf2exiliumbbs.datasource.CategoryDataSource
import kot.gin.gf2exiliumbbs.datasource.HotThemeDataSource
import kot.gin.gf2exiliumbbs.datasource.UserRecommendDataSource

/**
 * 首页-社区Tab使用的ViewModel
 */
class CommunityViewModel : ViewModel() {
    val bannerDataSource = BannerDataSource(viewModelScope)
    val categoryDataSource = CategoryDataSource(viewModelScope)
    val hotThemeDataSource = HotThemeDataSource(viewModelScope)
    val userRecommendDataSource = UserRecommendDataSource(viewModelScope)

    //todo 话题列表
    //todo 攻略列表

}