package kot.gin.gf2exiliumbbs.viewModel

import kot.gin.gf2exiliumbbs.enums.UploadStatus
import java.io.File

/**
 * 图片上传任务
 * @property file 需要上传的图片文件
 * @property fileSizeBytes 文件大小（字节），在复制文件时记录，防止文件删除后无法显示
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
    val fileSizeBytes: Long = file.length()

    /**
     * 获取显示用的文件名
     */
    val displayName: String
        get() = file.name

    /**
     * 获取文件大小（KB）
     */
    val fileSizeKB: Long
        get() = fileSizeBytes / 1024
}
