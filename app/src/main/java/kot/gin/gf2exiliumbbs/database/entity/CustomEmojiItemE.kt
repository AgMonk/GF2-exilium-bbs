package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 自定义表情项
 * @param id 表情ID（自增）
 * @param imageUrl 图片URL地址
 * @param name 名称
 * @param groupId 所属分组ID（关联 CustomEmojiGroupE.id）
 */
@Entity(
    foreignKeys = [
        ForeignKey(
            entity = CustomEmojiGroupE::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"])]
)
data class CustomEmojiItemE(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imageUrl: String,
    val name: String,
    val groupId: Long,
)