package kot.gin.gf2exiliumbbs.network.utils

import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.network.interceptor.GF2LogInterceptor
import kot.gin.gf2exiliumbbs.network.response.ResmushResult
import kot.gin.retrofit.common.jackson.utils.JacksonUtils
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/**
 * 使用公开API获取压缩的图片
 */
class ResmushUtils {

    companion object {
        const val TAG = "Resmush-It"
        const val API_URL = "https://api.resmush.it/ws.php"

        /**
         * 获取缩略图
         * @param url 图片地址
         * @param quality 压缩质量
         *
         */
        suspend fun thumbnail(
            url: String,
            quality: Int = 30,
            userAgent: String = "GF2-Exilium-BBS",
            referer: String = "https://gf2-bbs.exiliumgf.com/"
        ): ResmushResult? {
            val url = API_URL.toHttpUrl().newBuilder()
                .addQueryParameter("img", url)
                .addQueryParameter("qlty", quality.toString())
                .build()

            val cli = OkHttpClient().newBuilder()
                .addInterceptor(GF2LogInterceptor())
                .build()

            val call = cli.newCall(
                Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", userAgent)
                    .addHeader("Referer", referer)
                    .build()
            )
            // 使用 suspendCancellableCoroutine 将异步回调转换为挂起函数
            return suspendCancellableCoroutine { continuation ->
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        e.printStackTrace()
                        continuation.resumeWith(Result.failure(e))
                    }

                    override fun onResponse(call: Call, response: Response) {
                        try {
                            val result = JacksonUtils.defaultMapper().readValue(response.body.string(), ResmushResult::class.java)
                            dLog("获取缩略图: $url -> ${result.dest}", TAG)
                            dLog("size: ${result.srcSize?.div(1014)} -> ${result.destSize?.div(1014)}", TAG)
                            continuation.resumeWith(Result.success(result))
                        } catch (e: Exception) {
                            continuation.resumeWith(Result.failure(e))
                        }
                    }
                })

                // 当协程被取消时，也取消网络请求
                continuation.invokeOnCancellation {
                    call.cancel()
                }
            }
        }
    }
}