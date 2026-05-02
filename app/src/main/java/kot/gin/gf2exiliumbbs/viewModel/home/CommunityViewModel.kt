package kot.gin.gf2exiliumbbs.viewModel.home

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.index.BannerInfo
import kotlinx.coroutines.launch

class CommunityViewModel : ViewModel() {
    val banners = MutableLiveData<List<BannerInfo>>(listOf())
    val loadingBanners = MutableLiveData(false)

    init {
        viewModelScope.launch {
            listBanner()
        }
    }


    suspend fun listBanner() {
        try {
            loadingBanners.postValue(true)
            banners.postValue(Repo.anon().indexApi.banner().awaitSuspend()?.bannerList)
        } catch (e: GF2Exception) {
            toast("获取轮播图失败: ${e.code} , ${e.message}")
        } finally {
            loadingBanners.postValue(false)
        }
    }

    //todo 轮播图
    //todo 版面列表
    //todo 话题列表
    //todo 推荐关注
    //todo 攻略列表

}