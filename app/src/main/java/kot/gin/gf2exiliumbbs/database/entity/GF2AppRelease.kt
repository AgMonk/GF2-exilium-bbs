package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.gitee.response.RepoRelease
import java.time.ZonedDateTime

/**
 * GF2应用版本发布信息
 * @param id 发布ID
 * @param tagName 标签名称（版本号）
 * @param body 发布说明
 * @param preRelease 是否为预览版
 * @param createdAt 创建时间
 * @param url APK下载链接（从assets中取第一个以apk结尾的url）
 * @param filename APK文件名（与url对应的asset.name）
 * @param updateTime 更新时间（本地数据库记录更新时间）
 */
@Entity
data class GF2AppRelease(
    @PrimaryKey
    val id: Int,
    val tagName: String = "",
    val body: String = "",
    val preRelease: Boolean = false,
    val createdAt: ZonedDateTime = ZonedDateTime.now(),
    val url: String = "",
    val filename: String = "",
    val updateTime: ZonedDateTime = ZonedDateTime.now()
) {
    /**
     * 从RepoRelease构造GF2AppRelease
     */
    constructor(release: RepoRelease) : this(
        id = release.id,
        tagName = release.tagName,
        body = release.body,
        preRelease = release.preRelease,
        createdAt = release.createdAt,
        url = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }?.url ?: "",
        filename = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }?.name ?: "",
        updateTime = ZonedDateTime.now()
    )
}
