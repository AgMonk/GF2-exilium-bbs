package kot.gin.gf2exiliumbbs.network

import kot.gin.gf2exiliumbbs.app.App.Companion.INSTANCE
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.iLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.network.interceptor.GF2LogInterceptor
import kot.gin.retrofit.callback.GF2Callback
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.repository.GF2BbsApiRepository
import kot.gin.retrofit.repository.async
import kot.gin.retrofit.response.login.AuthToken
import kot.gin.retrofit.response.login.LoginResult
import java.time.ZonedDateTime

/**
 * 获取网页请求API
 */
class Repo {

    companion object {
        /**
         * 获取匿名网页请求API
         */
        fun anon() = GF2BbsApiRepository(logInterceptor = GF2LogInterceptor())

        /**
         * 获取当前账号的网页请求API
         * @param targetAccount 目标账号，如果为null则使用当前账号
         */
        suspend fun get(targetAccount: GF2Account? = null): GF2BbsApiRepository {
            val anon = anon()
            val interceptor = GF2LogInterceptor()
            // 查询是否有启用状态的账号 如果不存在则返回匿名repo
            val dao = INSTANCE.database.accountDao()
            val account = targetAccount ?: dao.findEnable()
            if (account == null) {
                toast("当前无启用账号, 使用匿名访问")
                return anon
            }

            // 账号存在，获取token，如果Token无效则返回匿名repo
            val token = account.token
            val authToken = AuthToken.fromToken(token)
            if (authToken == null) {
                toast("当前用户Token无效, 请重新登录: ${account.username}")
                return anon
            }
            val username = account.username
            val password = account.password
            // 检查token有效期，如果未过期，则直接返回已登录repo
            if (!authToken.isExpired) {
                // 如果剩余时间小于1天，且密码非空，执行异步请求更新token
                if (password.isNotEmpty() && ZonedDateTime.now().minusDays(1).isAfter(authToken.expireDateTime)) {
                    fetchToken(username, password).async(object : GF2Callback<LoginResult.P>() {
                        override fun handleException(exception: GF2Exception) {
                            dLog("自动更新Token失败: ${exception.code} , ${exception.message}")
                        }

                        override fun onSuccess(data: LoginResult.P?) {
                            val result = data?.account ?: return
                            dao.updateTokenByUid(result.uid, result.token)
                            iLog("自动更新Token成功: ${result.uid}")
                        }
                    })
                }
                dLog("Token有效, 返回已登录repo")
                return GF2BbsApiRepository(token = account.token, logInterceptor = interceptor)
            } else {
                // token 已过期，如果密码为空则返回匿名repo
                if (password.isEmpty()) {
                    toast("当前用户Token已过期, 请重新登录: ${account.username}")
                    return anon
                }
                // 密码非空，执行同步请求更新token
                try {
                    val newToken = fetchToken(username, password).awaitSuspend()?.account?.token
                    if (newToken.isNullOrEmpty()) {
                        toast("自动更新Token失败, 请重新登录: ${account.username}")
                        return anon
                    }
                    // token获取成功，更新数据库，返回已登录repo
                    dao.updateTokenByUid(account.uid, newToken)
                    return GF2BbsApiRepository(token = newToken, logInterceptor = interceptor)
                } catch (e: Exception) {
                    dLog("自动更新Token失败: ${e.message}")
                    toast("自动更新Token失败, 请重新登录: ${account.username}")
                    return anon
                }
            }
        }

        fun fetchToken(username: String, password: String) =
            GF2BbsApiRepository(logInterceptor = GF2LogInterceptor()).loginApi
                .loginPwd(LoginPwdForm(username, password))
    }
}