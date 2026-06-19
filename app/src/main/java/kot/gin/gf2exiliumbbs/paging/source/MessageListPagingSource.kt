package kot.gin.gf2exiliumbbs.paging.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.enums.MessageType
import kot.gin.retrofit.response.message.MessageInfo

class MessageListPagingSource(
    val type: MessageType,
    val onAutoRead: (() -> Unit)? = null
) : PagingSource<Int, MessageInfo>() {
    override fun getRefreshKey(state: PagingState<Int, MessageInfo>) = null

    suspend fun api() = Repo.get().messageApi

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MessageInfo> {
        return try {
            // params.key：当前页码，首次加载为 null
            val currentPage = params.key ?: 1
            val size = 10
            // 读取自动已读偏好
            val autoRead = MMKVPreference.autoReadMessage
            // 发起网络请求
            val response = api().list(type = type, page = currentPage, size = size, isPc = if (autoRead) 1 else 0).awaitSuspend()
            val total = response?.total ?: 0
            val list = response?.list ?: emptyList()

            // 总页数
            val totalPage = total / size + if (total % size > 0) 1 else 0
            dLog("type = $type, total: $total, totalPage: $totalPage")

            // 自动已读开启时，首次加载成功后通知将未读数置0
            if (autoRead && currentPage == 1) {
                onAutoRead?.invoke()
            }

            // 返回加载结果
            LoadResult.Page(
                data = list, // 当前页数据
                prevKey = null,
                nextKey = if (currentPage < totalPage) currentPage + 1 else null // 下一页页码
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}