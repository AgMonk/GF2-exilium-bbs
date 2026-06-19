package kot.gin.gf2exiliumbbs.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.SIMPLE_DATE_TIME_FORMATTER
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.GF2AppRelease
import kot.gin.gf2exiliumbbs.database.entity.GF2Banner
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyDetail
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyGroup
import kot.gin.gf2exiliumbbs.database.entity.GF2StrategyModule
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.utils.isWifiConnected
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.login.LoginPwdForm
import kot.gin.retrofit.response.login.AuthToken
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.ZonedDateTime

/**
 * 启动脚本
 * @property completed 脚本是否执行完毕
 */
class LaunchViewModel : ViewModel() {
    val completed = MutableLiveData(false)
    val loading = MutableLiveData(false)
    val logFlow = MutableStateFlow(listOf<String>())
    val wait = MutableLiveData(false)
    val tag: String = "LaunchScript"

    init {
        launch()
    }

    private fun addLog(text: String, wait: Boolean? = null) {
        logFlow.update { it + text }
        dLog(text)
        if (wait == true) this.wait.postValue(true)
    }

    fun launch() {
        if (completed.value == true || loading.value == true) {
            dLog("APP已启动完成或正在启动", tag)
            return
        }
        loading.postValue(true)
        addLog("APP正在启动...")

        // 非挂起任务
        clearImageUploadTempDir()
        preloadImages()
        refreshCategoryList()
        refreshPublishCategoryList()
        refreshBannerList()
        refreshHotThemeList()
        refreshStrategyGroups()

        // 挂起任务
        viewModelScope.launch {
            tokenCheck()
            emojiUpdate()
            releaseCheck()
            customEmojiSubscribeUpdate()

            addLog("APP启动完成...")
            completed.postValue(true)
            loading.postValue(false)
            // 5秒自动关闭
            if (wait.value == true) {
                delay(5000)
                wait.postValue(false)
            }
        }
    }

    /**
     * 检查表情包更新
     */
    private suspend fun emojiUpdate() {
        try {
            addLog("查询表情包数据...")
            val list = EmojiViewModel.query()
            if (list.isNullOrEmpty()) throw GF2Exception(-1, "表情包响应结果为空")
            if (App.INSTANCE.database.emojiGroupEDao().count() == list.size) {
                addLog("表情包数据无更新...")
                return
            }
            val count = EmojiViewModel.update(list)
            addLog("表情包数据已更新, 总计 $count 组", true)
        } catch (e: Exception) {
            addLog("表情包更新异常: ${e.message}, 转为后台更新", true)
            emojiUpdateAsync()
            e.printStackTrace()
        }
    }

    fun emojiUpdateAsync() {
        viewModelScope.launch {
            try {
                val list = EmojiViewModel.query()
                if (list.isNullOrEmpty()) throw GF2Exception(-1, "表情包响应结果为空")
                val count = EmojiViewModel.update(list)
                toast("表情包数据已更新, 总计 $count 组")
            } catch (e: Exception) {
                dLog("表情包更新异常: ${e.message}, 30s后重试", tag)
                delay(30 * 1000)
                emojiUpdateAsync()
            }
        }
    }

    /**
     * 检查自定义表情包订阅更新
     */
    private suspend fun customEmojiSubscribeUpdate() {
        try {
            addLog("检查自定义表情包订阅更新...")
            val subscribedGroups = App.INSTANCE.database.customEmojiGroupEDao().listSubscribed()
            if (subscribedGroups.isEmpty()) {
                addLog("无自定义订阅分组, 跳过...")
                return
            }
            val now = System.currentTimeMillis()
            var updateCount = 0
            for (group in subscribedGroups) {
                val url = group.subscribeUrl ?: continue
                val lastUpdate = group.lastSubscribeUpdateTime ?: 0L
                if (now - lastUpdate < 4 * 60 * 60 * 1000) {
                    addLog("分组 ${group.name} 距上次更新不足4小时, 跳过...")
                    continue
                }
                try {
                    addLog("正在更新订阅分组: ${group.name}...")
                    val body = withContext(kotlinx.coroutines.Dispatchers.IO) {
                        java.net.URL(url).readText()
                    }
                    val jsonObject = org.json.JSONObject(body)
                    val jsonEmojis = jsonObject.optJSONArray("emojis") ?: org.json.JSONArray()
                    // 使用CustomEmojiItemE
                    val emojiItems = mutableListOf<kot.gin.gf2exiliumbbs.database.entity.CustomEmojiItemE>()
                    for (i in 0 until jsonEmojis.length()) {
                        val item = jsonEmojis.getJSONObject(i)
                        emojiItems.add(
                            kot.gin.gf2exiliumbbs.database.entity.CustomEmojiItemE(
                                imageUrl = item.getString("imageUrl"),
                                name = item.getString("name"),
                                groupId = group.id
                            )
                        )
                    }
                    App.INSTANCE.database.customEmojiItemEDao().deleteByGroupId(group.id)
                    if (emojiItems.isNotEmpty()) {
                        App.INSTANCE.database.customEmojiItemEDao().insertAll(emojiItems)
                    }
                    App.INSTANCE.database.customEmojiGroupEDao().updateSubscribeTime(group.id, now)
                    updateCount++
                    addLog("订阅分组 ${group.name} 更新完成")
                } catch (e: Exception) {
                    addLog("订阅分组 ${group.name} 更新失败: ${e.message}")
                }
            }
            if (updateCount > 0) {
                addLog("自定义表情包订阅更新完成, 更新了 $updateCount 个分组")
            }
        } catch (e: Exception) {
            addLog("自定义表情包订阅更新异常: ${e.message}")
            e.printStackTrace()
        }
    }


    /**
     * 检查版本更新
     */
    private suspend fun releaseCheck() {
        val thisVersion = App.INSTANCE.versionName
        addLog("APP当前版本: $thisVersion")

        try {
            // 直接查询全表，按更新时间降序取第一条记录
            val dao = App.INSTANCE.database.gf2AppReleaseDao()
            val latestRelease = dao.getLatest()

            if (latestRelease != null) {
                // 使用第一条记录的更新时间
                val updateTime = latestRelease.updateTime
                val now = ZonedDateTime.now()
                val hoursSinceUpdate = Duration.between(updateTime, now).toHours()

                addLog("距离上次更新已过 $hoursSinceUpdate 小时")

                // 如果超过4小时，才执行网络请求
                if (hoursSinceUpdate >= 4) {
                    addLog("超过4小时，开始检查版本更新...")
                    fetchAndUpdateReleases()
                } else {
                    addLog("未超过4小时，使用缓存数据")
                }
            } else {
                // 数据库中没有数据，首次获取
                addLog("数据库中无版本信息，开始检查版本更新...")
                fetchAndUpdateReleases()
            }

            // 检查是否有新版本
            checkForNewVersion(thisVersion)
        } catch (e: Exception) {
            addLog("版本检查异常: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * 从网络获取版本信息并更新数据库
     */
    private suspend fun fetchAndUpdateReleases() {
        try {
            val releases = ReleaseViewModel.fetchReleases()
            if (releases.isNullOrEmpty()) {
                addLog("未获取到版本列表...")
                return
            }

            // 转换为实体
            val entities = releases.map { GF2AppRelease(it) }
            val dao = App.INSTANCE.database.gf2AppReleaseDao()

            // 清空全表
            dao.clearAll()
            addLog("已清空数据库")

            // 插入新数据
            dao.insertOrUpdateAll(entities)
            addLog("已插入 ${entities.size} 个版本信息到数据库")
        } catch (e: Exception) {
            addLog("获取版本信息失败: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * 检查是否有新版本
     */
    private suspend fun checkForNewVersion(thisVersion: String) {
        try {
            val dao = App.INSTANCE.database.gf2AppReleaseDao()
            val latestRelease = dao.getLatest()

            if (latestRelease == null) {
                addLog("数据库中无版本信息...")
                return
            }

            val newVersion = latestRelease.tagName.replace("v", "", true)

            if (thisVersion < newVersion) {
                addLog("发现新版本: $newVersion", true)
            } else {
                addLog("当前版本为最新版本...")
            }
        } catch (e: Exception) {
            addLog("版本比较失败: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * 检查账号Token有效期, 如果提供了密码且Token临期，自动更新Token
     * 临期定义: 过期时间在当前时间33天内
     */
    private suspend fun tokenCheck() {
        val dao = App.INSTANCE.database.accountDao()
        val api = Repo.get().loginApi

        // 从账号列表中过滤出：有密码的，且Token过期时间小于指定小时数的
        dao.list().filter { it.password.isNotEmpty() }.filter { acc ->
            val authToken = AuthToken.fromToken(acc.token)
            if (authToken == null) {
                false
            } else {
                dLog("uid: ${acc.uid}, token过期时间: ${authToken.expireDateTime.format(SIMPLE_DATE_TIME_FORMATTER)}", tag)
                ZonedDateTime.now().plusDays(3).isAfter(authToken.expireDateTime)
            }
        }.forEach { acc ->
            val uid = acc.uid
            try {
                val res =
                    api.loginPwd(LoginPwdForm(acc.username, acc.password, acc.source)).awaitSuspend()?.account
                        ?: throw GF2Exception(
                            -1, "响应为空"
                        )
                dao.updateTokenByUid(uid, res.token)
                addLog("Token已自动更新, uid: $uid", true)
            } catch (e: Exception) {
                if (e is GF2Exception) {
                    toast("Token自动更新失败, uid: $uid: ${e.message}")
                } else {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 清空图片上传临时目录
     */
    private fun clearImageUploadTempDir() {
        viewModelScope.launch {
            try {
                dLog("检查图片上传临时目录...")
                val tempDir = PublishViewModel.getTempDir()
                if (tempDir.exists()) {
                    val fileCount = tempDir.walkTopDown().count { it.isFile }
                    tempDir.deleteRecursively()
                    dLog("已清空图片上传临时目录，删除 $fileCount 个文件")
                } else {
                    dLog("图片上传临时目录不存在，无需清理")
                }
            } catch (e: Exception) {
                dLog("清空图片上传临时目录失败: ${e.message}")
                dLog("清空图片上传临时目录失败: ${e.message}", tag)
            }
        }
    }

    /**
     * 预加载表情包图片到缓存
     * 仅在 WiFi 下执行，每加载一个图片都要重新判断网络状态
     */
    private fun preloadImages() {
        viewModelScope.launch {
            try {
                // 1. 检查 WiFi 连接状态
                if (!App.INSTANCE.isWifiConnected()) {
                    dLog("非WiFi环境，表情包预加载跳过", tag)
                    return@launch
                }

                dLog("开始预加载表情包图片...")

                // 2. 查询前三个已启用的表情包组
                val topGroups = App.INSTANCE.database.emojiGroupEDao().listTop(3)
                if (topGroups.isEmpty()) {
                    dLog("没有已启用的表情包组，预加载跳过", tag)
                    return@launch
                }

                // 3. 获取所有相关表情包图片
                val groupIds = topGroups.map { it.id }
                val emojiItems = App.INSTANCE.database.emojiItemEDao().listByGroupIds(groupIds)
                val imageUrls = emojiItems.map { it.url }

                if (imageUrls.isEmpty()) {
                    dLog("表情包图片列表为空，预加载跳过", tag)
                    return@launch
                }

                dLog("待预加载表情包图片数量: ${imageUrls.size}")

                // 4. 获取表情包专用 ImageLoader
                val imageLoader = App.INSTANCE.emojiImageLoader
                var successCount = 0
                var failCount = 0

                // 5. 逐个加载图片，每次加载前检查 WiFi 状态
                for (url in imageUrls) {
                    // 每次加载前检查 WiFi
                    if (!App.INSTANCE.isWifiConnected()) {
                        dLog("WiFi已断开，预加载暂停等待...", tag)
                        // 等待 WiFi 恢复
                        while (!App.INSTANCE.isWifiConnected()) {
                            delay(2000) // 每2秒检查一次
                        }
                        dLog("WiFi已恢复，继续预加载...", tag)
                    }

                    try {
                        val request = ImageRequest.Builder(App.INSTANCE)
                            .data(url)
                            .build()
                        imageLoader.execute(request)
                        successCount++
                    } catch (e: Exception) {
                        failCount++
                        dLog("表情包图片预加载失败: $url, 错误: ${e.message}", tag)
                    }
                }

                dLog("表情包图片预加载完成, 成功: $successCount, 失败: $failCount")
            } catch (e: Exception) {
                dLog("表情包图片预加载异常: ${e.message}")
                e.printStackTrace()
            }
        }

        // 加载指定的图片
        viewModelScope.launch {
            // 在这里添加需要预加载的图片URL列表
            val imageUrls = listOf(
                // 情报
                "https://community.cdn.sunborngame.com/prod/item/Item_Icon_Stamina.png",
            )
            // 预加载图片
            val imageLoader = SingletonImageLoader.get(App.INSTANCE)
            for (url in imageUrls) {
                val request = ImageRequest.Builder(App.INSTANCE)
                    .data(url)
                    .build()
                imageLoader.execute(request)
            }
        }
    }

    /**
     * 刷新版面分类数据
     */
    private fun refreshCategoryList() {
        viewModelScope.launch {
            dLog("开始刷新版面数据...")
            CategoryViewModel.fetchFromNetworkAndUpdateDatabase()
        }
    }

    /**
     * 刷新可发布版面数据
     */
    private fun refreshPublishCategoryList() {
        viewModelScope.launch {
            dLog("开始刷新可发布版面数据...")
            CategoryViewModel.fetchPublishCategoriesFromNetworkAndUpdateDatabase()
        }
    }

    /**
     * 刷新Banner数据
     */
    private fun refreshBannerList() {
        viewModelScope.launch {
            dLog("开始刷新Banner数据...")
            try {
                val banners = Repo.Companion.get().indexApi.banner().awaitSuspend()?.bannerList
                if (banners.isNullOrEmpty()) {
                    dLog("未获取到Banner数据...")
                    return@launch
                }
                val entities = banners.map { GF2Banner(it) }
                val dao = App.INSTANCE.database.gf2BannerDao()
                dao.clearAll()
                dao.insertOrUpdateAll(entities)
                dLog("已插入 ${entities.size} 条Banner数据到数据库")
            } catch (e: Exception) {
                dLog("Banner数据刷新失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    /**
     * 刷新热门话题数据
     */
    private fun refreshHotThemeList() {
        viewModelScope.launch {
            dLog("开始刷新热门话题数据...")
            try {
                val themes = Repo.Companion.get().themeApi.hotTheme().awaitSuspend()?.themeList
                if (themes.isNullOrEmpty()) {
                    dLog("未获取到热门话题数据...")
                    return@launch
                }
                val entities = themes.map { kot.gin.gf2exiliumbbs.database.entity.GF2HotTheme(it) }
                val dao = App.INSTANCE.database.gf2HotThemeDao()
                dao.clearAll()
                dao.insertOrUpdateAll(entities)
                dLog("已插入 ${entities.size} 条热门话题数据到数据库")
            } catch (e: Exception) {
                dLog("热门话题数据刷新失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    /**
     * 刷新攻略分组数据
     */
    private fun refreshStrategyGroups() {
        viewModelScope.launch {
            dLog("开始刷新攻略分组数据...")
            try {
                val result = Repo.get().strategyApi.strategy().awaitSuspend()
                val groups = result?.list
                if (groups.isNullOrEmpty()) {
                    dLog("未获取到攻略分组数据...")
                    return@launch
                }

                val groupEntities = mutableListOf<GF2StrategyGroup>()
                val moduleEntities = mutableListOf<GF2StrategyModule>()
                val detailEntities = mutableListOf<GF2StrategyDetail>()

                for ((index, group) in groups.withIndex()) {
                    groupEntities.add(GF2StrategyGroup(index, group))

                    for (module in group.modules) {
                        moduleEntities.add(GF2StrategyModule(group.id, module))
                        module.details?.forEach { detail ->
                            detailEntities.add(GF2StrategyDetail(module.id, detail))
                        }
                    }
                }

                val groupDao = App.INSTANCE.database.gf2StrategyGroupDao()
                val moduleDao = App.INSTANCE.database.gf2StrategyModuleDao()
                val detailDao = App.INSTANCE.database.gf2StrategyDetailDao()

                groupDao.clearAll()
                moduleDao.clearAll()
                detailDao.clearAll()

                groupDao.insertOrUpdateAll(groupEntities)
                moduleDao.insertOrUpdateAll(moduleEntities)
                detailDao.insertOrUpdateAll(detailEntities)

                dLog("已插入 ${groupEntities.size} 个攻略分组, ${moduleEntities.size} 个模块, ${detailEntities.size} 个详情到数据库")
            } catch (e: Exception) {
                dLog("攻略分组数据刷新失败: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}