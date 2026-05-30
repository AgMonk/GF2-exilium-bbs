package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.gf2exiliumbbs.routes.Route.Companion.toRoute
import kot.gin.retrofit.enums.StrategyModuleType
import kot.gin.retrofit.response.strategy.StrategyModuleDetail

/**
 * 攻略模块详情实体
 * @param id 详情ID，当 contentType = LIST 时，应使用该ID查询 [kot.gin.retrofit.api.StrategyApi.strategyCollection] 获取主题列表
 * @param moduleId 模块ID
 * @param name 详情名称
 * @param content 当 contentType = SINGLE 时，本字段为跳转链接尝试用 [kot.gin.gf2exiliumbbs.routes.Route.Companion.toRoute] 打开
 * @param imgUrl 详情图片URL
 * @param contentType 详情内容类型
 */
@Entity
data class GF2StrategyDetail(
    @PrimaryKey val id: Int,
    val moduleId: Int,
    val name: String,
    val content: String,
    val imgUrl: String,
    val contentType: StrategyModuleType,
) {
    constructor(moduleId: Int, strategyDetail: StrategyModuleDetail) : this(
        id = strategyDetail.id,
        moduleId = moduleId,
        name = strategyDetail.name,
        content = strategyDetail.content,
        imgUrl = strategyDetail.imgUrl,
        contentType = strategyDetail.contentType,
    )
}
