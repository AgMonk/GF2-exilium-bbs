package kot.gin.gf2exiliumbbs.viewModel

import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.datasource.PublishCategoryDataSource
import kot.gin.gf2exiliumbbs.enums.UploadStatus
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.publish.CommentForm
import kot.gin.retrofit.response.publish.UploadSignature
import kot.gin.retrofit.utils.DateTimeUtils.Companion.DEFAULT_DATE_TIME_FORMATTER
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.ZonedDateTime

/**
 * 发布
 * @property content 表单变量：正文
 */
class PublishViewModel : ViewModel() {
    val tag = PublishViewModel::class.simpleName
    val content = MutableLiveData<String>()

    val loading = MutableLiveData(false)

    // 图片上传独立的loading状态（保留以兼容旧代码）
    val uploading = MutableLiveData(false)

    // 图片上传任务列表
    val uploadTasks = MutableLiveData<List<ImageUploadTask>>(listOf())

    val publishCategoryDataSource = PublishCategoryDataSource(viewModelScope)

    // 上传签名缓存
    private var uploadSignature: UploadSignature? = null

    // 标记是否正在处理队列
    private var isProcessingQueue = false

    init {
        // 观察上传任务列表，当没有正在上传的任务，且有队列任务时，执行第一个队列任务
        uploadTasks.observeForever { tasks ->
            if (!tasks.any { it.status == UploadStatus.UPLOADING }) {
                val task = tasks.firstOrNull { it.status == UploadStatus.QUEUED } ?: return@observeForever

                //todo 执行上传

            }
        }
    }


    // 临时目录路径常量
    companion object {
        const val TEMP_DIR_NAME = "image_upload_temp"

        fun getTempDir(): File = File(App.INSTANCE.cacheDir, TEMP_DIR_NAME).also { it.mkdirs() }
    }

    private fun api() = Repo.get().publishApi

    suspend fun commentReply(topicId: Int, commentId: Int = 0, commentSubId: Int = 0) {
        if (loading.value == true) {
            toast("正在发布中, 请勿重复操作")
            return
        }
        try {
            loading.postValue(true)
            val content = content.value?.takeIf { it.isNotEmpty() } ?: throw GF2Exception(-401, "正文不能为空")
            dLog("正在发布回复, topicId: $topicId, commentId: $commentId, commentSubId: $commentSubId")
            api().commentReply(CommentForm(topicId, content, commentId, commentSubId)).awaitSuspend()
            toast("回复成功", tag)
        } catch (e: Exception) {
            if (e is GF2Exception) {
                toast("回复失败: ${e.code} , ${e.message}", tag)
            } else {
                toast("回复失败: ${e.message}", tag)
            }
        } finally {
            loading.postValue(false)
        }
    }

    /**
     * 检查上传签名是否有效（不存在或已过期）
     */
    private fun isSignatureExpired(): Boolean {
        val signature = uploadSignature ?: return true
        // 检查签名是否过期（提前2分钟刷新以避免边界问题）
        return signature.expireDateTime.isBefore(ZonedDateTime.now().plusMinutes(2))
    }

    /**
     * 获取有效的上传签名，如果签名不存在或已过期则重新请求
     */
    private suspend fun getValidSignature(): UploadSignature {
        if (isSignatureExpired()) {
            dLog("上传签名已过期或不存在，重新请求签名", tag)
            val signature = (api().uploadSignature().awaitSuspend() ?: throw GF2Exception(-1, "获取上传签名失败"))
            dLog("获取到新的上传签名，过期时间: ${DEFAULT_DATE_TIME_FORMATTER.format(signature.expireDateTime)}", tag)
            uploadSignature = signature
        }
        return uploadSignature!!
    }

    /**
     * 添加图片到上传队列
     * @param imageFile 要上传的图片文件
     */
    fun addImageToQueue(imageFile: File) {
        val task = ImageUploadTask(file = imageFile)
        val currentList = uploadTasks.value?.toMutableList() ?: mutableListOf()
        currentList.add(task)
        uploadTasks.postValue(currentList)
        dLog("添加图片到上传队列: ${imageFile.name}", tag)

        // 触发队列处理
        processUploadQueue()
    }

    /**
     * 批量添加图片到上传队列
     * @param imageFiles 要上传的图片文件列表
     */
    fun addImagesToQueue(imageFiles: List<File>) {
        for (file in imageFiles) {
            addImageToQueue(file)
        }
    }

    /**
     * 处理上传队列
     */
    private fun processUploadQueue() {
        if (isProcessingQueue) {
            return
        }

        viewModelScope.launch {
            isProcessingQueue = true

            while (true) {
                // 执行上传
                executeUploadTask(uploadTasks.value?.find { it.status == UploadStatus.QUEUED } ?: break)
            }

            isProcessingQueue = false
            dLog("上传队列处理完成", tag)
        }
    }

    /**
     * 执行单个上传任务
     */
    private suspend fun executeUploadTask(task: ImageUploadTask) {
        try {
            // 更新状态为上传中
            task.status = UploadStatus.UPLOADING
            updateUploadTasksList()
            uploading.postValue(true)

            dLog("开始上传图片: ${task.file.name}, 大小: ${task.file.length() / 1024} KB", tag)

            // 获取有效的上传签名
            val signature = getValidSignature()

            // 使用API提供的便捷方法构造请求并执行上传
            dLog("执行上传请求到: ${signature.host}", tag)
            api().upload(signature.host, signature.buildBody(task.file)).awaitSuspends()

            // 上传成功后，根据API注释构造图片URL
            // 格式: https://community-cdn.exiliumgf.com/prod/文件名
            val imageUrl = "${signature.cdnHost}/prod/${task.file.name}"
            task.imageUrl = imageUrl
            task.status = UploadStatus.SUCCESS

            toast("图片上传成功: ${task.displayName}", tag)

        } catch (e: Exception) {
            dLog("图片上传失败: ${task.file.name}, 错误: ${e.message}", tag)
            task.status = UploadStatus.FAILED
            task.errorMessage = if (e is GF2Exception) {
                "${e.code} - ${e.message}"
            } else {
                e.message ?: "未知错误"
            }
            toast("图片上传失败: ${task.displayName} - ${task.errorMessage}", tag)
        } finally {
            uploading.postValue(false)
            updateUploadTasksList()
        }
    }

    /**
     * 更新上传任务列表（触发LiveData更新）
     */
    private fun updateUploadTasksList() {
        val currentList = uploadTasks.value?.toList() ?: listOf()
        uploadTasks.postValue(currentList)
    }

    /**
     * 移除指定的上传任务
     * @param index 任务索引
     */
    fun removeUploadTask(index: Int) {
        val currentList = uploadTasks.value?.toMutableList() ?: return
        if (index >= 0 && index < currentList.size) {
            val task = currentList[index]
            // 只允许移除未上传或失败的任务
            if (task.status == UploadStatus.QUEUED || task.status == UploadStatus.FAILED) {
                currentList.removeAt(index)
                uploadTasks.postValue(currentList)
                dLog("移除上传任务: ${task.displayName}", tag)
            } else {
                toast("无法移除正在上传或已成功上传的任务", tag)
            }
        }
    }

    /**
     * 重试失败的上传任务
     * @param index 任务索引
     */
    fun retryFailedTask(index: Int) {
        val currentList = uploadTasks.value?.toMutableList() ?: return
        if (index >= 0 && index < currentList.size) {
            val task = currentList[index]
            if (task.status == UploadStatus.FAILED) {
                task.status = UploadStatus.QUEUED
                task.errorMessage = null
                uploadTasks.postValue(currentList)
                dLog("重试上传任务: ${task.displayName}", tag)
                processUploadQueue()
            }
        }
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
                val tasks = copiedFiles.map {
                    ImageUploadTask(it)
                }
                val currentList = uploadTasks.value?.toMutableList() ?: mutableListOf()
                currentList.addAll(tasks)
                uploadTasks.postValue(currentList)
                dLog("已添加${copiedFiles.size}张图片到上传任务列表", tag)

                viewModelScope.launch {
                    delay(500)
                    processUploadQueue()
                }
            }
        } catch (e: Exception) {
            dLog("处理图片选择失败: ${e.message}", tag)
            toast("处理图片失败: ${e.message}", tag)
            e.printStackTrace()
        }
//        }
    }

}