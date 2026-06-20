package kot.gin.gf2exiliumbbs.network.interceptor

import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.retrofit.common.retrofit.interceptor.AbstractLogInterceptor
import okhttp3.HttpUrl
import okhttp3.Request
import okhttp3.Response
import java.lang.reflect.Method

class GF2LogInterceptor : AbstractLogInterceptor() {
    val tag = "GF2-Request-Log"
    override fun onBefore(method: Method?, url: HttpUrl, request: Request) {
        dLog("执行请求: $url", tag)
        dLog("请求参数: ${findRequestBodyString(request)}", tag)
    }

    override fun onAfter(
        method: Method?,
        url: HttpUrl,
        request: Request,
        response: Response,
        timeCost: Long
    ) {
        dLog("请求结束: $url, 耗时: $timeCost ms", tag)
    }
}