package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.strategy.StrategyGroup

/**
 * 攻略分组实体
 * @param id 分组ID
 * @param name 分组名称
 * @param sort 分组排序
 * @param subStrategyIds 子分组ID列表
 * @param subStrategyNames 子分组名称列表
 */
@Entity(tableName = "GF2StrategyGroup")
data class GF2StrategyGroup(
    @PrimaryKey val id: Int,
    val name: String = "",
    val sort: Int = 0,
    val subStrategyIds: List<Int> = emptyList(),
    val subStrategyNames: List<String> = emptyList()
) {
    /**
     * 从 StrategyGroup 构造
     */
    constructor(strategyGroup: StrategyGroup) : this(
        id = strategyGroup.id,
        name = strategyGroup.name,
        sort = strategyGroup.sort,
        subStrategyIds = strategyGroup.subStrategy.map { it.id },
        subStrategyNames = strategyGroup.subStrategy.map { it.name }
    )

    /**
     * 获取子分组数量
     */
    val subStrategyCount: Int get() = subStrategyIds.size

    /**
     * 根据索引获取子分组ID
     */
    fun getSubStrategyId(index: Int): Int? = subStrategyIds.getOrNull(index)

    /**
     * 根据索引获取子分组名称
     */
    fun getSubStrategyName(index: Int): String? = subStrategyNames.getOrNull(index)
}
