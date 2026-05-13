package kot.gin.gf2exiliumbbs.viewModel

import kot.gin.gf2exiliumbbs.enums.UploadStatus
import java.io.File

/**
 * 图片上传任务
 * @property file 需要上传的图片文件
 * @property status 上传状态
 * @property imageUrl 上传成功后的图片URL
 * @property errorMessage 上传失败时的错误信息
 */
data class ImageUploadTask(
    val file: File,
    var status: UploadStatus = UploadStatus.QUEUED,
    var imageUrl: String? = null,
    var errorMessage: String? = null
) {
    /**
     * 获取显示用的文件名
     */
    val displayName: String
        get() = file.name

    /**
     * 获取文件大小（KB）
     */
    val fileSizeKB: Long
        get() = file.length() / 1024
}
