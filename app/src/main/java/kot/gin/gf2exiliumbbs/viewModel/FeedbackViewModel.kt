package kot.gin.gf2exiliumbbs.viewModel

import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kot.gin.gf2exiliumbbs.app.App
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspend
import kot.gin.gf2exiliumbbs.app.App.Companion.awaitSuspends
import kot.gin.gf2exiliumbbs.app.App.Companion.dLog
import kot.gin.gf2exiliumbbs.app.App.Companion.toast
import kot.gin.gf2exiliumbbs.network.Repo
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.parameter.user.FeedbackForm
import kot.gin.retrofit.response.publish.UploadSignature
import kotlinx.coroutines.launch
import java.io.File
import java.time.ZonedDateTime

/**
 * 用户反馈ViewModel
 */
class FeedbackViewModel : ViewModel() {

    // 上传签名缓存
    private var uploadSignature: UploadSignature? = null

    /**
     * 提交用户反馈
     * @param type 问题类型
     * @param content 反馈内容, 不少于10个字
     * @param contactInfo 联系方式(手机号或邮箱), 可选
     * @param pictureList 反馈截图地址列表
     * @param onResult 结果回调
     */
    fun submit(
        type: kot.gin.retrofit.enums.FeedbackType,
        content: String,
        contactInfo: String?,
        pictureList: List<String>,
        onResult: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                dLog("提交用户反馈: type=${type.value}")
                Repo.get().userApi.feedback(
                    FeedbackForm(
                        type = type,
                        content = content.trim(),
                        contactInfo = contactInfo?.trim()?.takeIf { it.isNotEmpty() },
                        pictureList = pictureList,
                    )
                ).awaitSuspend()
                toast("反馈提交成功")
                onResult(true)
            } catch (e: GF2Exception) {
                dLog("反馈提交失败: ${e.message}")
                toast("反馈提交失败: ${e.code} - ${e.message}")
                onResult(false)
            } catch (e: Exception) {
                dLog("反馈提交失败: ${e.message}")
                toast("反馈提交失败: ${e.message}")
                onResult(false)
            }
        }
    }

    /**
     * 选择并上传一张反馈截图
     * @param uri 图片URI
     * @return 上传成功返回图片地址, 失败返回null
     */
    suspend fun uploadImage(uri: Uri): String? {
        return try {
            val resolver = App.INSTANCE.contentResolver
            val cursor = resolver.query(uri, null, null, null, null) ?: return null
            cursor.use {
                if (!it.moveToFirst()) return null
                val nameIndex = it.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                val originalName = if (nameIndex >= 0) it.getString(nameIndex) ?: return null else return null
                val ext = originalName.substringAfterLast(".").lowercase()
                // 非图片文件则跳过
                if (!listOf("jpg", "jpeg", "png", "webp").contains(ext)) {
                    toast("仅支持 jpg/png/webp 图片")
                    return null
                }

                val timestamp = System.currentTimeMillis()
                // 复制到临时目录
                val tempFile = File(PublishViewModel.getTempDir(), "$timestamp/$originalName")
                tempFile.parentFile?.mkdirs()
                resolver.openInputStream(uri)?.buffered()?.copyTo(tempFile.outputStream())

                dLog("开始上传反馈截图: $originalName, 大小: ${tempFile.length() / 1024} KB")

                // 获取有效上传签名
                val signature = getValidSignature()
                // 避免文件名冲突, 附加时间戳
                val filename = "feedback_${timestamp}_${originalName}"
                Repo.get().publishApi.upload(signature.host, signature.buildBody(tempFile, filename)).awaitSuspends()

                val imageUrl = "${signature.cdnHost}/prod/$filename"
                dLog("反馈截图上传成功: $imageUrl")
                imageUrl
            }
        } catch (e: Exception) {
            val message = if (e is GF2Exception) "${e.code} - ${e.message}" else e.message ?: "未知错误"
            dLog("反馈截图上传失败: ${e.message}")
            toast("截图上传失败: $message")
            null
        }
    }

    /**
     * 获取有效的上传签名 (带过期检查, 2分钟缓冲)
     */
    private suspend fun getValidSignature(): UploadSignature {
        val signature = uploadSignature
        if (signature != null && signature.expireDateTime.isBefore(ZonedDateTime.now().plusMinutes(2))) {
            return signature
        }

        dLog("上传签名已过期或不存在，重新请求签名")
        val newSignature = (Repo.get().publishApi.uploadSignature().awaitSuspend() ?: throw GF2Exception(-1, "获取上传签名失败"))
        uploadSignature = newSignature
        return newSignature
    }

    companion object {
        val TAG = FeedbackViewModel::class.simpleName
    }
}
