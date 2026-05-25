package kot.gin.gf2exiliumbbs.viewModel

import kot.gin.gf2exiliumbbs.enums.UploadStatus
import kot.gin.gf2exiliumbbs.utils.ImageSourceInfo
import java.io.File

/**
 * 图片上传任务
 * @property file 需要上传的图片文件
 * @property fileSizeBytes 文件大小（字节），在复制文件时记录，防止文件删除后无法显示
 * @property status 上传状态
 * @property imageUrl 上传成功后的图片URL
 * @property errorMessage 上传失败时的错误信息
 * @property isExistingImage 是否为已存在的图片（用于编辑时）
 * @property sourceInfo 图片来源识别结果
 */
data class ImageUploadTask(
    val file: File? = null,
    var status: UploadStatus = UploadStatus.QUEUED,
    var imageUrl: String? = null,
    var errorMessage: String? = null,
    var isExistingImage: Boolean = false,
    val sourceInfo: ImageSourceInfo? = null
) {
    val fileSizeBytes: Long
        get() = if (isExistingImage) 0 else file?.length() ?: 0

    /**
     * 获取显示用的文件名
     */
    val displayName: String
        get() = if (isExistingImage) imageUrl ?: file?.name ?: "" else file?.name ?: ""

    /**
     * 获取文件大小（KB）
     */
    val fileSizeKB: Long
        get() = if (isExistingImage) 0 else fileSizeBytes / 1024

    companion object {
        /**
         * 创建已存在图片的上传任务（用于编辑时）
         */
        fun fromExistingImage(imageUrl: String): ImageUploadTask {
            return ImageUploadTask(
                status = UploadStatus.SUCCESS,
                imageUrl = imageUrl,
                isExistingImage = true
            )
        }
    }
}
