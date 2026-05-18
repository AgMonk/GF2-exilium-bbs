package kot.gin.gf2exiliumbbs.database.converter

import androidx.room.TypeConverter
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * 类型转换器
 */
class MyTypeConverter {
    companion object {
        @TypeConverter
        @JvmStatic
        fun zdtToLong(zdt: ZonedDateTime?): Long? = zdt?.toEpochSecond()

        @TypeConverter
        @JvmStatic
        fun longToZdt(time: Long?): ZonedDateTime? =
            time?.let { ZonedDateTime.ofInstant(Instant.ofEpochSecond(it), ZoneId.systemDefault()) }

        @TypeConverter
        @JvmStatic
        fun intListToString(list: List<Int>?): String? = list?.joinToString(",")

        @TypeConverter
        @JvmStatic
        fun stringToIntList(data: String?): List<Int> =
            data?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
    }
}