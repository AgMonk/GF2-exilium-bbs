package kot.gin.gf2exiliumbbs.viewModel

import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.database.entity.FavoriteImage
import kot.gin.gf2exiliumbbs.database.entity.GF2HotTheme
import kot.gin.gf2exiliumbbs.database.entity.GF2PublishCategory
import kot.gin.gf2exiliumbbs.database.entity.ReplyDraft
import kot.gin.gf2exiliumbbs.enums.UploadStatus
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.gf2exiliumbbs.utils.ImageSourceRecognizer
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.publish.CommentForm
import kot.gin.retrofit.parameter.publish.DraftForm
import kot.gin.retrofit.parameter.publish.DraftIdForm
import kot.gin.retrofit.parameter.publish.TopicPublishForm
import kot.gin.retrofit.parameter.vote.VoteAdd
import kot.gin.retrofit.response.draft.DraftDetail
import kot.gin.retrofit.response.draft.DraftInfo
import kot.gin.retrofit.response.publish.UploadSignature
import kot.gin.retrofit.response.topic.TopicDetail
import kot.gin.retrofit.utils.DateTimeUtils.Companion.DEFAULT_DATE_TIME_FORMATTER
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.ZonedDateTime

/**
 * 发布 ViewModel
 * 负责处理发布主题、回复评论、图片上传等功能
 *
 * @property tag 日志标签
 * @property loading 发布操作的加载状态
 * @property uploadTasks 图片上传任务列表
 * @property publishCategoryList 可发布版面分类列表
 * @property uploadSignature 上传签名缓存
 */
class PublishViewModel : ViewModel() {
    val tag = PublishViewModel::class.simpleName

    val content = MutableLiveData<String>()
    val loading = MutableLiveData(false)
    val uploadTasks = MutableStateFlow<List<ImageUploadTask>>(listOf())
    val publishCategoryList: LiveData<List<GF2PublishCategory>> = App.INSTANCE.database.gf2PublishCategoryDao().listLiveData()
    private var uploadSignature: UploadSignature? = null
    private fun api() = Repo.get().publishApi

    // 草稿相关
    val draftList = MutableLiveData<List<DraftInfo>>(emptyList())
    val currentDraftId = MutableLiveData<Int?>(null)
    val draftLoading = MutableLiveData(false)

    /**
     * 所有收藏图片列表（按使用次数降序、最后使用时间降序）
     */
    val favoriteImages: LiveData<List<FavoriteImage>> by lazy {
        App.INSTANCE.database.favoriteImageDao().listAllByUsage()
    }

    /**
     * 添加或更新收藏图片
     */
    fun addFavoriteImage(imageUrl: String) {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.favoriteImageDao()
                val existing = dao.findByImageUrl(imageUrl)
                if (existing != null) {
                    // 如果已存在，更新使用次数和时间
                    dao.updateUsage(imageUrl, System.currentTimeMillis())
                } else {
                    // 否则新增
                    dao.addOrUpdate(FavoriteImage(imageUrl, 1, System.currentTimeMillis()))
                }
                toast("已收藏图片", tag)
            } catch (e: Exception) {
                dLog("收藏图片失败: ${e.message}", tag)
                toast("收藏失败: ${e.message}", tag)
            }
        }
    }

    /**
     * 取消收藏图片
     */
    fun removeFavoriteImage(imageUrl: String) {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.favoriteImageDao()
                dao.delete(imageUrl)
                toast("已取消收藏", tag)
            } catch (e: Exception) {
                dLog("取消收藏失败: ${e.message}", tag)
                toast("取消收藏失败: ${e.message}", tag)
            }
        }
    }

    /**
     * 使用收藏图片（增加使用次数）
     */
    fun useFavoriteImage(imageUrl: String) {
        viewModelScope.launch {
            try {
                val dao = App.INSTANCE.database.favoriteImageDao()
                dao.updateUsage(imageUrl, System.currentTimeMillis())
            } catch (e: Exception) {
                dLog("更新收藏图片使用记录失败: ${e.message}", tag)
            }
        }
    }

    init {
        // 持续监控上传任务列表，自动处理队列
        viewModelScope.launch {
            uploadTasks.collect { tasks ->
                // 如果不存在正在上传的任务，且有排队中的任务
                if (!tasks.any { it.status == UploadStatus.UPLOADING }) {
                    val queuedIndex = tasks.indexOfFirst { it.status == UploadStatus.QUEUED }
                    if (queuedIndex != -1) {
                        dLog("发现排队任务，开始上传: ${tasks[queuedIndex].displayName}", tag)
                        executeUploadTask(queuedIndex)
                    }
                }
            }
        }
    }

    suspend fun topicPublish(param: TopicPublishForm) {
        if (loading.value == true) {
            toast("正在发布中, 请勿重复操作")
            return
        }
        try {
            loading.postValue(true)
            dLog("正在发布主题")
            // 将换行符替换为<br/>
            val processedParam = param.copy(content = param.content.replace("\n", "<br/>"))
            api().topicPublish(processedParam).awaitSuspend()
            toast("发布成功", tag)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("发布失败: ${e.code} , ${e.message}", tag)
            } else {
                toast("发布失败: ${e.message}", tag)
            }
            throw e
        } finally {
            loading.postValue(false)
        }
    }

    /**
     * 获取主题详情
     * @param topicId 主题ID
     * @return 主题详情
     */
    suspend fun loadTopicDetail(topicId: Int): TopicDetail? {
        loading.postValue(true)
        return try {
            dLog("正在加载主题详情: $topicId")
            val result = Repo.get().topicApi.detail(topicId).awaitSuspend()
            result
        } catch (e: Exception) {
            dLog("加载主题详情失败: ${e.message}", tag)
            if (e is GF2Exception) {
                toast("加载失败: ${e.code} , ${e.message}", tag)
            } else {
                toast("加载失败: ${e.message}", tag)
            }
            null
        } finally {
            loading.postValue(false)
        }
    }

    /**
     * 修改主题
     * @param param 主题发布表单
     */
    suspend fun topicUpdate(param: TopicPublishForm) {
        if (loading.value == true) {
            toast("正在提交中, 请勿重复操作")
            return
        }
        try {
            loading.postValue(true)
            dLog("正在修改主题: ${param.topicId}")
            // 将换行符替换为<br/>
            val processedContent = param.content.replace("\n", "<br/>")
            val processedParam = param.copy(content = processedContent)
            api().topicUpdate(processedParam).awaitSuspend()
            toast("修改成功", tag)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("修改失败: ${e.code} , ${e.message}", tag)
            } else {
                toast("修改失败: ${e.message}", tag)
            }
            throw e
        } finally {
            loading.postValue(false)
        }
    }

    /**
     * 发表评论
     * @param topicId 主题ID
     * @param commentId 评论ID
     * @param commentSubId 子评论ID
     */
    suspend fun commentReply(content: String, topicId: Int, commentId: Int = 0, commentSubId: Int = 0) {
        if (loading.value == true) {
            toast("正在发布中, 请勿重复操作")
            return
        }
        try {
            loading.postValue(true)
            dLog("正在发布回复, topicId: $topicId, commentId: $commentId, commentSubId: $commentSubId, content: $content")
            // 将换行符替换为<br/>
            val processedContent = content.replace("\n", "<br/>")
            api().commentReply(CommentForm(topicId, "<p>${processedContent}</p>", commentId, commentSubId)).awaitSuspend()
            toast("回复成功", tag)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("回复失败: ${e.code} , ${e.message}", tag)
            } else {
                toast("回复失败: ${e.message}", tag)
            }
            throw e
        } finally {
            loading.postValue(false)
        }
    }

    /**
     * 获取用户发布的主题列表
     * @param userId 用户ID，传0表示当前用户
     * @return 用户主题列表，按发布时间降序
     */
    suspend fun getUserTopics(userId: Int): List<kot.gin.retrofit.response.topic.TopicInfo> {
        return try {
            val result = Repo.get().topicApi.listByUser(userId = userId, lastTid = 0, pubTime = 0).awaitSuspend()
            result?.list ?: emptyList()
        } catch (e: Exception) {
            dLog("获取用户主题列表失败: ${e.message}", tag)
            emptyList()
        }
    }

    /**
     * 获取热门话题（从数据库）
     */
    val hotThemeLiveData: LiveData<List<GF2HotTheme>> = App.INSTANCE.database.gf2HotThemeDao().listLiveData()

    /**
     * 搜索话题
     * @param keyword 搜索关键词
     */
    suspend fun searchThemes(keyword: String): List<GF2HotTheme> {
        if (keyword.isBlank()) return emptyList()
        return try {
            val form = kot.gin.retrofit.parameter.theme.ThemeSearchForm(keyWord = keyword)
            val result = Repo.get().themeApi.themeSearch(form).awaitSuspend()
            result?.themeList?.map { GF2HotTheme(it) } ?: emptyList()
        } catch (e: Exception) {
            dLog("搜索话题失败: ${e.message}", tag)
            emptyList()
        }
    }

    /**
     * 获取有效的上传签名，如果签名不存在或已过期则重新请求
     */
    private suspend fun getValidSignature(): UploadSignature {
        val signature = uploadSignature
        if (signature != null && signature.expireDateTime.isBefore(ZonedDateTime.now().plusMinutes(2))) {
            return signature
        }

        dLog("上传签名已过期或不存在，重新请求签名", tag)
        val newSignature = (api().uploadSignature().awaitSuspend() ?: throw GF2Exception(-1, "获取上传签名失败"))
        dLog("获取到新的上传签名，过期时间: ${DEFAULT_DATE_TIME_FORMATTER.format(newSignature.expireDateTime)}", tag)
        uploadSignature = newSignature
        return newSignature
    }

    /**
     * 执行单个上传任务
     */
    private suspend fun executeUploadTask(index: Int) {
        val task = uploadTasks.value.getOrNull(index) ?: return
        val file = task.file ?: return
        try {

            // 更新状态为上传中
            updateTask(index) { task -> task.copy(status = UploadStatus.UPLOADING) }

            dLog("开始上传图片: ${file.name}, 大小: ${task.fileSizeKB} KB", tag)

            // 获取有效的上传签名
            val signature = getValidSignature()

            // 使用API提供的便捷方法构造请求并执行上传
            dLog("执行上传请求到: ${signature.host}", tag)
            api().upload(signature.host, signature.buildBody(file)).awaitSuspends()

            // 上传成功后，根据API注释构造图片URL
            // 格式: https://community-cdn.exiliumgf.com/prod/文件名
            val imageUrl = "${signature.cdnHost}/prod/${file.name}"
            toast("图片上传成功: ${task.displayName}", tag)
            //  更新状态为已完成, 写入图片URL
            updateTask(index) { task ->
                task.copy(status = UploadStatus.SUCCESS, imageUrl = imageUrl)
            }
        } catch (e: Exception) {
            dLog("图片上传失败: ${file.name}, 错误: ${e.message}", tag)
            val errorMessage = if (e is GF2Exception) {
                "${e.code} - ${e.message}"
            } else {
                e.message ?: "未知错误"
            }

            //  更新状态为失败, 写入错误信息
            updateTask(index) { task ->
                task.copy(status = UploadStatus.FAILED, errorMessage = errorMessage)
            }
            toast("图片上传失败: ${task.displayName} - $errorMessage", tag)
        }
    }

    /**
     * 更新指定任务的属性
     */
    private fun updateTask(index: Int, handler: (ImageUploadTask) -> ImageUploadTask) {
        uploadTasks.update { list ->
            list.mapIndexed { i, task ->
                if (i == index) {
                    handler(task)
                } else {
                    task
                }
            }
        }
    }

    /**
     * 添加已存在的图片到上传任务列表（用于编辑时）
     * @param imageUrl 图片URL
     */
    fun addExistingImage(imageUrl: String) {
        uploadTasks.update { currentList ->
            if (!currentList.any { it.imageUrl == imageUrl }) {
                // 创建一个特殊的任务，表示已上传的图片
                currentList + ImageUploadTask.fromExistingImage(imageUrl)
            } else {
                currentList
            }
        }
    }

    /**
     * 移除指定的上传任务
     * @param index 任务索引
     */
    fun removeUploadTask(index: Int) {
        uploadTasks.update { currentList ->
            if (index >= 0 && index < currentList.size) {
                val task = currentList[index]
                // 只允许移除未上传或失败的任务
                if (task.status == UploadStatus.QUEUED || task.status == UploadStatus.FAILED) {
                    dLog("移除上传任务: ${task.displayName}", tag)
                    currentList - task
                } else {
                    toast("无法移除正在上传或已成功上传的任务", tag)
                    currentList
                }
            } else {
                currentList
            }
        }
    }

    /**
     * 重试失败的上传任务
     * @param index 任务索引
     */
    fun retryFailedTask(index: Int) {
        // 更新状态为排队中
        updateTask(index) { task -> task.copy(status = UploadStatus.QUEUED) }
    }

    /**
     * 选择图片并复制到临时目录，然后添加到上传任务列表
     * @param uris 选中的图片URI列表
     */
    fun selectAndCopyImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        //        viewModelScope.launch {
        try {
            val copiedFiles = mutableListOf<File>()

            for (uri in uris) {
                try {
                    val contentResolver = App.INSTANCE.contentResolver
                    fun Cursor.readStringOrNull(column: String) = this.getStringOrNull(this.getColumnIndex(column))
                    val cursor = contentResolver.query(uri, null, null, null, null)?.also { it.moveToFirst() }!!
                    // 获取真实文件名
                    val originalName = cursor.readStringOrNull(MediaStore.MediaColumns.DISPLAY_NAME)!!
                    val ext = originalName.substringAfterLast(".").lowercase()
                    // 非图片文件则跳过
                    if (!listOf("jpg", "jpeg", "png", "gif", "webp").contains(ext)) continue

                    val timestamp = System.currentTimeMillis()
                    val tempFileName = "$timestamp/$originalName"
                    val tempFile = File(getTempDir(), tempFileName)

                    // 复制文件
                    tempFile.parentFile?.mkdirs()
                    contentResolver.openInputStream(uri)?.buffered()?.copyTo(tempFile.outputStream())

                    copiedFiles.add(tempFile)
                    dLog("图片已复制到临时目录: ${tempFile.absolutePath}, 原始文件名: $originalName", tag)
                } catch (e: Exception) {
                    dLog("复制图片失败: ${e.message}", tag)
                    e.printStackTrace()
                }
            }
            if (copiedFiles.isNotEmpty()) {
                uploadTasks.update { list ->
                    list + copiedFiles.map { file ->
                        val sourceInfo = ImageSourceRecognizer.recognize(file.name)
                        ImageUploadTask(file, sourceInfo = sourceInfo)
                    }
                }
                dLog("已添加${copiedFiles.size}张图片到上传任务列表", tag)
            }
        } catch (e: Exception) {
            dLog("处理图片选择失败: ${e.message}", tag)
            toast("处理图片失败: ${e.message}", tag)
            e.printStackTrace()
        }
        //        }
    }

    // 临时目录路径常量
    companion object {
        const val TEMP_DIR_NAME = "image_upload_temp"

        fun getTempDir(): File = File(App.INSTANCE.cacheDir, TEMP_DIR_NAME).also { it.mkdirs() }
    }

    // ========== 草稿管理功能 ==========

    /**
     * 获取草稿列表
     */
    suspend fun loadDraftList(): List<DraftInfo> {
        draftLoading.postValue(true)
        return try {
            val result = api().draftList().awaitSuspend()
            val list = result?.list ?: emptyList()
            draftList.postValue(list)
            list
        } catch (e: Exception) {
            dLog("加载草稿列表失败: ${e.message}", tag)
            emptyList()
        } finally {
            draftLoading.postValue(false)
        }
    }

    /**
     * 获取草稿详情
     */
    suspend fun loadDraftDetail(draftId: Int): DraftDetail? {
        draftLoading.postValue(true)
        return try {
            val result = api().draftDetail(DraftIdForm(draftId)).awaitSuspend()
            currentDraftId.postValue(draftId)
            result
        } catch (e: Exception) {
            dLog("加载草稿详情失败: ${e.message}", tag)
            null
        } finally {
            draftLoading.postValue(false)
        }
    }

    /**
     * 保存草稿
     * @param categoryId 分类ID
     * @param title 标题
     * @param content 内容
     * @param pictureList 图片列表
     * @param themeInfo 话题信息
     * @param declare 创作声明
     * @return 保存后的草稿ID
     */
    suspend fun saveDraft(
        categoryId: Int,
        title: String,
        content: String,
        pictureList: List<String> = emptyList(),
        themeInfo: List<kot.gin.retrofit.response.theme.ThemeInfo> = emptyList(),
        declare: kot.gin.retrofit.enums.TopicDeclare = kot.gin.retrofit.enums.TopicDeclare.FORBIDDEN,
        voteInfo: List<VoteAdd>? = null,
        hasAi: Boolean = false,
    ): Int? {
        draftLoading.postValue(true)
        return try {
            val draftId = currentDraftId.value
            val result = api().draftSave(
                DraftForm(
                    categoryId = categoryId,
                    draftId = draftId,
                    title = title,
                    content = content,
                    pictures = pictureList,
                    themeInfo = themeInfo,
                    declare = declare,
                    vote = voteInfo,
                    aiContent = hasAi,
                )
            ).awaitSuspend()

            val newDraftId = result?.draftId
            if (newDraftId != null) {
                currentDraftId.postValue(newDraftId)
                toast("草稿保存成功", tag)
            }
            newDraftId
        } catch (e: Exception) {
            dLog("保存草稿失败: ${e.message}", tag)
            if (e is GF2Exception) {
                toast("保存草稿失败: ${e.code} - ${e.message}", tag)
            } else {
                toast("保存草稿失败: ${e.message}", tag)
            }
            null
        } finally {
            draftLoading.postValue(false)
        }
    }

    /**
     * 删除草稿
     */
    suspend fun deleteDraft(draftId: Int): Boolean {
        draftLoading.postValue(true)
        return try {
            api().draftRemove(DraftIdForm(draftId)).awaitSuspend()
            if (currentDraftId.value == draftId) {
                currentDraftId.postValue(null)
            }
            toast("草稿删除成功", tag)
            true
        } catch (e: Exception) {
            dLog("删除草稿失败: ${e.message}", tag)
            if (e is GF2Exception) {
                toast("删除草稿失败: ${e.code} - ${e.message}", tag)
            } else {
                toast("删除草稿失败: ${e.message}", tag)
            }
            false
        } finally {
            draftLoading.postValue(false)
        }
    }

    /**
     * 清除当前草稿ID（例如发布成功后）
     */
    fun clearCurrentDraft() {
        currentDraftId.postValue(null)
    }

    // ========== 回复草稿管理功能 ==========

    /**
     * 生成回复草稿ID
     */
    fun generateReplyDraftId(topicId: Int, commentId: Int, commentSubId: Int): String {
        return ReplyDraft.generateDraftId(topicId, commentId, commentSubId)
    }

    /**
     * 保存回复草稿到本地数据库
     */
    fun saveReplyDraft(topicId: Int, commentId: Int, commentSubId: Int, content: String) {
        viewModelScope.launch {
            try {
                val draftId = generateReplyDraftId(topicId, commentId, commentSubId)
                val existingDraft = App.INSTANCE.database.replyDraftDao().findById(draftId)
                val currentTime = System.currentTimeMillis()

                val draft = ReplyDraft(
                    draftId = draftId,
                    topicId = topicId,
                    commentId = commentId,
                    commentSubId = commentSubId,
                    content = content,
                    createTime = existingDraft?.createTime ?: currentTime,
                    updateTime = currentTime
                )
                App.INSTANCE.database.replyDraftDao().insertOrUpdate(draft)
                toast("草稿已暂存", tag)
            } catch (e: Exception) {
                dLog("保存回复草稿失败: ${e.message}", tag)
            }
        }
    }

    /**
     * 加载回复草稿内容
     * @return 草稿内容，如果不存在返回 null
     */
    fun loadReplyDraftContent(topicId: Int, commentId: Int, commentSubId: Int): String? {
        val draftId = generateReplyDraftId(topicId, commentId, commentSubId)
        return try {
            App.INSTANCE.database.replyDraftDao().findById(draftId)?.content
        } catch (e: Exception) {
            dLog("加载回复草稿失败: ${e.message}", tag)
            null
        }
    }

    /**
     * 删除回复草稿
     */
    fun deleteReplyDraft(topicId: Int, commentId: Int, commentSubId: Int) {
        viewModelScope.launch {
            try {
                val draftId = generateReplyDraftId(topicId, commentId, commentSubId)
                App.INSTANCE.database.replyDraftDao().deleteById(draftId)
                dLog("已删除回复草稿: $draftId", tag)
            } catch (e: Exception) {
                dLog("删除回复草稿失败: ${e.message}", tag)
            }
        }
    }
}
