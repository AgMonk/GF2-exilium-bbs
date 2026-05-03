package kot.gin.gf2exiliumbbs.datasource.base

import androidx.lifecycle.MutableLiveData
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * 数据源，适用于一些相对静态的，无参或参数固定的数据的查询
 * @param P 数据源参数类型
 * @param D 数据源数据类型
 * @property param 数据源参数
 * @property data 数据源数据
 * @property status 加载状态
 * @property scope 协程作用域, 建议使用 ViewModelScope
 */
abstract class DataSource<P, D>(val scope: CoroutineScope, val param: P? = null) {
    val data = MutableLiveData<D>()
    val status = MutableLiveData(LoadStatus.PREPARED)
    val throwable = MutableLiveData<Throwable>()

    /**
     * 加载方法
     */
    abstract suspend fun load(param: P?): LoadResult<P, D?>

    /**
     * 仅在状态为 PREPARED 时执行一次查询
     */
    final fun firstQuery() {
        if (status.value == LoadStatus.PREPARED) {
            this.query()
        }
    }

    /**
     * 执行查询方法
     */
    final fun query() {
        val tag = this.javaClass.simpleName
        if (status.value == LoadStatus.LOADING) {
            dLog("正在加载中，不能重复执行...", tag)
            return
        }
        status.postValue(LoadStatus.LOADING)
        scope.launch {
            dLog("开始加载...", tag)
            when (val result = load(param)) {
                is LoadResult.Error -> {
                    status.postValue(LoadStatus.ERROR)
                    throwable.postValue(result.throwable)
                    dLog("加载失败: ${result.throwable.message}", tag)
                }

                is LoadResult.Success -> {
                    status.postValue(LoadStatus.SUCCESS)
                    data.postValue(result.value)
                    dLog("加载成功...", tag)
                }
            }
        }

    }
}