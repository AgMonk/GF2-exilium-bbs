package kot.gin.gf2exiliumbbs.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kot.gin.retrofit.response.theme.ThemeInfo

@Entity
data class GF2HotTheme(
    @PrimaryKey
    val id: Int,
    val name: String = ""
) {
    constructor(theme: ThemeInfo) : this(
        id = theme.id,
        name = theme.name
    )
}