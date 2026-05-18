package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.index.TopicCategory

/**
 * GF2版面分类信息
 * @param id 分类ID
 * @param name 分类名称
 * @param topicLevel 分类主题等级
 * @param commentLevel 分类评论等级
 * @param isUnreal 分类是否为虚拟分类
 * @param viewNum 分类浏览量
 * @param canMove 分类是否可移动
 * @param canMoveIn 分类是否可移动进
 * @param sort 分类排序
 * @param img 分类图片
 * @param imgC 分类图片
 * @param hide 分类是否隐藏
 * @param discoverPage 分类是否为发现页分类
 * @param showFirst 分类是否显示在首页
 */
@Entity
data class GF2TopicCategory(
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
     * 从TopicCategory构造GF2TopicCategory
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
