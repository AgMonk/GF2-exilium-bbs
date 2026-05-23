package kot.gin.gf2exiliumbbs.viewModel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.database.entity.GF2Banner
import kot.gin.gf2exiliumbbs.database.entity.GF2HotTheme
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyGroup
import kot.gin.gf2exiliumbbs.datasource.UserRecommendDataSource

/**
 * 首页-社区Tab使用的ViewModel
 */
class CommunityViewModel : ViewModel() {
    val bannerLiveData: LiveData<List<GF2Banner>> = App.INSTANCE.database.gf2BannerDao().listLiveData()
    val hotThemeLiveData: LiveData<List<GF2HotTheme>> = App.INSTANCE.database.gf2HotThemeDao().listLiveData()
    val userRecommendDataSource = UserRecommendDataSource(viewModelScope)
    val strategyGroupList: LiveData<List<GF2StrategyGroup>> = App.INSTANCE.database.gf2StrategyGroupDao().listLiveData()
}