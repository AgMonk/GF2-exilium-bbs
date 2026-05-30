package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.enums.StrategyModuleType
import kot.gin.retrofit.response.strategy.StrategyGroup

/**
 * 攻略分组实体
 * @param id 分组ID
 * @param title 分组标题
 * @param type 正文类型
 */
@Entity
data class GF2StrategyGroup(
    @PrimaryKey val id: Int,
    val title: String,
    val type: StrategyModuleType = StrategyModuleType.SINGLE,
    val sort: Int,
) {
    /**
     * 从 StrategyGroup 构造
     */
    constructor(index: Int, strategyGroup: StrategyGroup) : this(
        id = strategyGroup.id,
        title = strategyGroup.title,
        type = strategyGroup.type,
        sort = index,
    )
}
