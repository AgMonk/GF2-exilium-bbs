package kot.gin.gf2exiliumbbs.viewModel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiGroupE
import kot.gin.gf2exiliumbbs.database.entity.CustomEmojiItemE
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.network.response.CustomEmojiGroupJson
import kot.gin.gf2exiliumbbs.utils.getClipText
import kot.gin.retrofit.common.jackson.utils.JacksonUtils
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.response.publish.UploadSignature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CustomEmojiViewModel : ViewModel() {
    val tag = "CustomEmojiViewModel"
    private val mapper = JacksonUtils.defaultMapper()
    val loading = MutableLiveData(false)
    val uploadLoading = MutableLiveData(false)
    val updateLoading = MutableLiveData(false)
    val presetList = MutableLiveData<List<PresetUrl>>(emptyList())

    val groupList: LiveData<List<CustomEmojiGroupE>> = App.INSTANCE.database.customEmojiGroupEDao().listLiveData()

    val allEnabledEmojis: LiveData<List<CustomEmojiItemE>> = App.INSTANCE.database.customEmojiItemEDao().listAllEnable()

    fun getEmojisByGroupId(groupId: Long): LiveData<List<CustomEmojiItemE>> =
        App.INSTANCE.database.customEmojiItemEDao().listByGroupIdLiveData(groupId)

    /**
     * 预设订阅地址
     */
    class PresetUrl(var url: String = "", var name: String = "")

    companion object {
        /** 预设订阅分组地址列表 */
        const val PRESET_URL = "https://gitee.com/AgMonk/GF2-exilium-bbs/raw/master/emojiGroups/custom-emoji-group-urls.json"
    }

    // ========== 分组管理 ==========

    fun createGroup(name: String, prefix: String, subscribeUrl: String? = null, isSubscribed: Boolean = false) {
        viewModelScope.launch {
            try {
                loading.postValue(true)
                val group = CustomEmojiGroupE(
                    name = name, prefix = prefix, subscribeUrl = subscribeUrl, isSubscribed = isSubscribed
                )
                val groupId = App.INSTANCE.database.customEmojiGroupEDao().insert(group)
                dLog("创建自定义表情分组成功: $name, id: $groupId", tag) // 订阅模式下直接触发一次更新（拉取 name 与表情列表）
                if (isSubscribed && !subscribeUrl.isNullOrBlank()) {
                    subscribeUpdate(groupId, subscribeUrl)
                }
            } catch (e: Exception) {
                dLog("创建自定义表情分组失败: ${e.message}", tag)
                toast("创建分组失败: ${e.message}", tag)
            } finally {
                loading.postValue(false)
            }
        }
    }

    fun deleteGroup(groupId: Long) {
        viewModelScope.launch {
            try {
                App.INSTANCE.database.customEmojiGroupEDao().deleteById(groupId) // 外键 CASCADE 会自动删除关联的 emoji items
                dLog("删除自定义表情分组: $groupId", tag)
            } catch (e: Exception) {
                dLog("删除自定义表情分组失败: ${e.message}", tag)
                toast("删除分组失败: ${e.message}", tag)
            }
        }
    }

    fun toggleEnable(groupId: Long, enable: Boolean) {
        viewModelScope.launch {
            App.INSTANCE.database.customEmojiGroupEDao().updateEnableById(groupId, enable)
        }
    }

    // ========== 表情管理 ==========

    fun addEmojiItem(groupId: Long, name: String, imageUrl: String) {
        viewModelScope.launch {
            try {
                val item = CustomEmojiItemE(
                    imageUrl = imageUrl, name = name, groupId = groupId
                )
                App.INSTANCE.database.customEmojiItemEDao().insert(item)
                dLog("添加自定义表情成功: $name", tag)
            } catch (e: Exception) {
                dLog("添加自定义表情失败: ${e.message}", tag)
                toast("添加表情失败: ${e.message}", tag)
            }
        }
    }

    fun deleteEmojiItem(itemId: Long) {
        viewModelScope.launch {
            try {
                App.INSTANCE.database.customEmojiItemEDao().deleteById(itemId)
                dLog("删除自定义表情: $itemId", tag)
            } catch (e: Exception) {
                dLog("删除自定义表情失败: ${e.message}", tag)
                toast("删除表情失败: ${e.message}", tag)
            }
        }
    }

    fun updateEmojiName(itemId: Long, name: String) {
        viewModelScope.launch {
            try {
                App.INSTANCE.database.customEmojiItemEDao().updateName(itemId, name)
                dLog("更新表情名称: $itemId -> $name", tag)
            } catch (e: Exception) {
                dLog("更新表情名称失败: ${e.message}", tag)
                toast("更新名称失败: ${e.message}", tag)
            }
        }
    }

    // ========== 图片上传 ==========

    /**
     * 上传图片并添加到指定分组
     * @param groupId 分组ID
     * @param name 表情名称
     * @param uri 图片URI
     * @param prefix 分组文件名前缀
     */
    fun uploadAndAddEmoji(groupId: Long, name: String, uri: Uri, prefix: String) {
        viewModelScope.launch {
            try {
                uploadLoading.postValue(true)
                val contentResolver = App.INSTANCE.contentResolver

                // 获取文件扩展名，仅支持jpg/png/gif
                val ext = try {
                    val type = contentResolver.getType(uri) ?: "image/png"
                    when {
                        type.contains("gif") -> "gif"
                        type.contains("png") -> "png"
                        type.contains("jpeg") || type.contains("jpg") -> "jpg"
                        else -> {
                            toast("仅支持 JPG/PNG/GIF 格式图片", tag)
                            return@launch
                        }
                    }
                } catch (e: Exception) {
                    toast("无法识别图片格式", tag)
                    return@launch
                }

                // 生成文件名: {前缀}__{毫秒时间戳}.ext
                val timestamp = System.currentTimeMillis()
                val fileName = "${prefix}__${timestamp}.$ext"

                // 复制到临时目录
                val tempDir = getTempDir()
                val tempFile = File(tempDir, fileName)
                tempFile.parentFile?.mkdirs()
                contentResolver.openInputStream(uri)?.buffered()?.copyTo(tempFile.outputStream())

                // 获取上传签名
                val signature = getValidSignature()

                // 执行上传
                dLog("开始上传自定义表情: $fileName", tag)
                Repo.get().publishApi.upload(signature.host, signature.buildBody(tempFile)).awaitSuspends()

                // 构造图片URL
                val imageUrl = "${signature.cdnHost}/prod/$fileName"
                dLog("自定义表情上传成功: $imageUrl", tag)

                // 删除临时文件
                tempFile.delete()

                // 保存到数据库
                addEmojiItem(groupId, name, imageUrl)
                toast("表情上传成功", tag)
            } catch (e: Exception) {
                dLog("上传自定义表情失败: ${e.message}", tag)
                val msg = if (e is GF2Exception) "${e.code} - ${e.message}" else e.message ?: "未知错误"
                toast("上传失败: $msg", tag)
            } finally {
                uploadLoading.postValue(false)
            }
        }
    }

    private var uploadSignature: UploadSignature? = null

    private suspend fun getValidSignature(): UploadSignature {
        val signature = uploadSignature
        if (signature != null) {
            return signature
        }
        val newSignature = (Repo.get().publishApi.uploadSignature().awaitSuspend() ?: throw GF2Exception(-1, "获取上传签名失败"))
        uploadSignature = newSignature
        return newSignature
    }

    private fun getTempDir(): File = File(App.INSTANCE.cacheDir, "custom_emoji_upload_temp").also { it.mkdirs() }

    // ========== 订阅更新 ==========

    /**
     * 加载预设订阅分组地址列表
     */
    fun loadPresetList() {
        viewModelScope.launch {
            try {
                val body = withContext(Dispatchers.IO) {
                    java.net.URL(PRESET_URL).readText()
                }
                val type = mapper.typeFactory.constructCollectionType(List::class.java, PresetUrl::class.java)
                val list: List<PresetUrl> = mapper.readValue(body, type)
                presetList.postValue(list)
                dLog("加载预设订阅列表成功, 共 ${list.size} 项", tag)
            } catch (e: Exception) {
                dLog("加载预设订阅列表失败: ${e.message}", tag)
            }
        }
    }

    /**
     * 订阅更新指定分组
     * 最小间隔4小时
     */
    fun subscribeUpdate(groupId: Long, url: String, force: Boolean = false) {
        viewModelScope.launch {
            try {
                updateLoading.postValue(true)
                val groupDao = App.INSTANCE.database.customEmojiGroupEDao()
                val group = groupDao.getById(groupId) ?: return@launch

                if (!force) {
                    val lastUpdate = group.lastSubscribeUpdateTime ?: 0L
                    val now = System.currentTimeMillis()
                    if (now - lastUpdate < 4 * 60 * 60 * 1000) {
                        toast("更新间隔必须在4小时以上，请稍后再试", tag)
                        return@launch
                    }
                }

                val now = System.currentTimeMillis()

                // 获取订阅数据
                val body = withContext(Dispatchers.IO) {
                    java.net.URL(url).readText()
                }

                // 解析JSON
                val groupJson = mapper.readValue(body, CustomEmojiGroupJson::class.java)
                // 订阅分组名称：读取顶层 name 字段并更新分组名
                if (groupJson.name.isNotBlank()) {
                    groupDao.updateName(groupId, groupJson.name)
                }
                val items = groupJson.emojis.map {
                    CustomEmojiItemE(imageUrl = it.imageUrl, name = it.name, groupId = groupId)
                }
                if (items.isNotEmpty()) {
                    val itemDao = App.INSTANCE.database.customEmojiItemEDao()
                    itemDao.deleteByGroupId(groupId)
                    itemDao.insertAll(items)
                }

                // 更新订阅时间
                groupDao.updateSubscribeTime(groupId, now)

                toast("订阅更新完成", tag)
            } catch (e: Exception) {
                dLog("订阅更新失败: ${e.message}", tag)
                toast("订阅更新失败: ${e.message}", tag)
            } finally {
                updateLoading.postValue(false)
            }
        }
    }

    // ========== 分享功能 ==========

    /**
     * 导出分组信息为JSON字符串
     */
    suspend fun exportGroupToJson(groupId: Long): String? {
        try {
            val group = App.INSTANCE.database.customEmojiGroupEDao().getById(groupId) ?: return null
            val items = App.INSTANCE.database.customEmojiItemEDao().listByGroupId(groupId)
            val groupJson = CustomEmojiGroupJson().apply {
                name = group.name
                prefix = group.prefix
                emojis = items.map {
                    kot.gin.gf2exiliumbbs.network.response.Emoji().apply {
                        name = it.name
                        imageUrl = it.imageUrl
                    }
                }
            }
            return mapper.writeValueAsString(groupJson)
        } catch (e: Exception) {
            dLog("导出分组JSON失败: ${e.message}", tag)
            return null
        }
    }

    /**
     * 从剪贴板导入分组
     */
    fun importGroupFromClipboard() {
        viewModelScope.launch {
            try {
                loading.postValue(true)
                val json = withContext(Dispatchers.Main) {
                    App.INSTANCE.getClipText()
                } ?: run {
                    toast("剪贴板为空", tag)
                    return@launch
                }
                val groupJson = mapper.readValue(json as String, CustomEmojiGroupJson::class.java)
                if (groupJson.name.isBlank() || groupJson.prefix.isBlank()) {
                    toast("JSON格式不正确：缺少 name 或 prefix", tag)
                    return@launch
                }
                val group = CustomEmojiGroupE(name = groupJson.name, prefix = groupJson.prefix)
                val groupId = App.INSTANCE.database.customEmojiGroupEDao().insert(group)

                val items = groupJson.emojis.map {
                    CustomEmojiItemE(imageUrl = it.imageUrl, name = it.name, groupId = groupId)
                }
                if (items.isNotEmpty()) {
                    App.INSTANCE.database.customEmojiItemEDao().insertAll(items)
                }
                toast("导入成功：${groupJson.name}（${items.size} 个表情）", tag)
            } catch (e: Exception) {
                dLog("导入分组失败: ${e.message}", tag)
                toast("导入失败：${e.message}", tag)
            } finally {
                loading.postValue(false)
            }
        }
    }
}