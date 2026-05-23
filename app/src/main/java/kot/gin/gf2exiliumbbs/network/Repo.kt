package kot.gin.gf2exiliumbbs.network

import kot.gin.gf2exiliumbbs.app.App.Companion.INSTANCE
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2Account
import kot.gin.gf2exiliumbbs.network.interceptor.GF2LogInterceptor
import kot.gin.retrofit.repository.GF2BbsApiRepository
import kot.gin.retrofit.response.login.AuthToken

/**
 * 获取网页请求API
 */
class Repo {

    companion object {
        /**
         * 获取匿名网页请求API
         */
        fun anon() = GF2BbsApiRepository(logInterceptor = GF2LogInterceptor())
        private val interceptor = GF2LogInterceptor()

        /**
         * 获取当前账号的网页请求API
         * @param targetAccount 目标账号，如果为null则使用当前账号
         */
        fun get(targetAccount: GF2Account? = null): GF2BbsApiRepository {
            val anon = anon()
            // 查询是否有启用状态的账号 如果不存在则返回匿名repo
            val dao = INSTANCE.database.accountDao()
            val account = targetAccount ?: dao.findEnable()
            if (account == null) {
                dLog("当前无启用账号, 使用匿名访问")
                return anon
            }
            // 账号存在，获取token，如果Token无效则返回匿名repo
            val token = account.token
            val authToken = AuthToken.fromToken(token)
            if (authToken == null) {
                toast("当前用户Token无效, 请重新登录: ${account.username}")
                return anon
            }
            if (authToken.isExpired) {
                // token 已过期
                toast("当前用户Token已过期, 请重新登录: ${account.username}")
                return anon
            }
            return GF2BbsApiRepository(token = account.token, logInterceptor = interceptor)
        }

    }
}