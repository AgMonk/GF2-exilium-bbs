package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.strategy.StrategyModule

/**
 * 攻略模块实体
 * @param id 模块ID
 * @param name 模块名称
 * @param groupId 分组ID
 */
@Entity
data class GF2StrategyModule(
    @PrimaryKey val id: Int,
    val name: String,
    val groupId: Int,
) {
    constructor(groupId: Int, strategyGroup: StrategyModule) : this(
        id = strategyGroup.id,
        name = strategyGroup.name,
        groupId = groupId
    )
}
