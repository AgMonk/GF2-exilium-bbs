package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.index.TopicCategory

/**
 * 可发布主题的版面分类
 * @param id 版面ID
 * @param name 版面名称
 * @param topicLevel 发帖等级要求
 * @param commentLevel 回帖等级要求
 * @param isUnreal 是否为虚版
 * @param viewNum 查看数
 * @param canMove 是否可移动帖子
 * @param canMoveIn 是否可移入帖子
 * @param sort 排序
 * @param img 版面图标
 * @param imgC 版面图标(彩色)
 * @param hide 是否隐藏
 * @param discoverPage 是否在发现页显示
 * @param showFirst 是否置顶显示
 */
@Entity
data class GF2PublishCategory(
    @PrimaryKey
    val id: Int,
    val name: String = "",
    val topicLevel: List<Int> = listOf(),
    val commentLevel: List<Int> = listOf(),
    val isUnreal: Boolean = false,
    val viewNum: Int = 0,
    val canMove: Boolean = false,
    val canMoveIn: Boolean = false,
    val sort: Int = 0,
    val img: String = "",
    val imgC: String = "",
    val hide: Boolean = false,
    val discoverPage: Boolean = false,
    val showFirst: Boolean = false
) {
    /**
     * 从TopicCategory构造GF2PublishCategory
     */
    constructor(category: TopicCategory) : this(
        id = category.id,
        name = category.name,
        topicLevel = category.topicLevel,
        commentLevel = category.commentLevel,
        isUnreal = category.isUnreal,
        viewNum = category.viewNum,
        canMove = category.canMove,
        canMoveIn = category.canMoveIn,
        sort = category.sort,
        img = category.img,
        imgC = category.imgC,
        hide = category.hide,
        discoverPage = category.discoverPage,
        showFirst = category.showFirst
    )
}
