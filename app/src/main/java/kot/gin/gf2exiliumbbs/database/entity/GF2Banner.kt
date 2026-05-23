package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.index.BannerInfo

@Entity
data class GF2Banner(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val imgAddr: String = "",
    val jumpType: BannerInfo.JumpType = BannerInfo.JumpType.INNER_LINK,
    val jumpAddr: String = "",
    val startTime: Long = 0,
    val endTime: Long = 0,
    val sort: Int = 0
) {
    constructor(banner: BannerInfo) : this(
        id = banner.id,
        imgAddr = banner.imgAddr,
        jumpType = banner.jumpType,
        jumpAddr = banner.jumpAddr,
        startTime = banner.startTime,
        endTime = banner.endTime,
        sort = banner.sort
    )
}