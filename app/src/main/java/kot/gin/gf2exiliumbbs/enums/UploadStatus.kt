package kot.gin.gf2exiliumbbs.enums

/**
 * 图片上传状态
 */
enum class UploadStatus(val description: String) {
    QUEUED("排队中"),
    UPLOADING("上传中"),
    SUCCESS("已上传"),
    FAILED("上传失败");
}
