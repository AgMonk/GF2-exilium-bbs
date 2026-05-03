package kot.gin.gf2exiliumbbs.viewModel.home

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.index.BannerInfo
import kot.gin.retrofit.response.index.TopicCategory
import kotlinx.coroutines.launch

/**
 * 首页-社区Tab使用的ViewModel
 * @property banners 轮播图
 * @property categories 版面信息
 */
class CommunityViewModel : ViewModel() {
    val banners = MutableLiveData<List<BannerInfo>>(listOf())
    val loadingBanners = MutableLiveData(false)
    val categories = MutableLiveData<List<TopicCategory>>(listOf())
    val loadingCategories = MutableLiveData(false)

    init {
        listBanner()
        listCategory()
    }

    fun listBanner() {
        viewModelScope.launch {
            try {
                loadingBanners.postValue(true)
                banners.postValue(Repo.anon().indexApi.banner().awaitSuspend()?.bannerList)
            } catch (e: GF2Exception) {
                toast("获取轮播图失败: ${e.code} , ${e.message}")
            } finally {
                loadingBanners.postValue(false)
            }
        }
    }

    fun listCategory() {
        viewModelScope.launch {
            try {
                loadingCategories.postValue(true)
                categories.postValue(Repo.anon().indexApi.categoryList().awaitSuspend()?.list)
            } catch (e: GF2Exception) {
                toast("获取版面信息失败: ${e.code} , ${e.message}")
            } finally {
                loadingCategories.postValue(false)
            }
        }
    }

    //todo 话题列表
    //todo 推荐关注
    //todo 攻略列表

}