package kot.gin.gf2exiliumbbs.network.response

import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming
import java.util.Date

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
class ResmushResult {
    var clientType: String? = null
    var src: String? = null
    var dest: String? = null
    var srcSize: Int? = null
    var destSize: Int? = null
    var percent: Int? = null
    var output: String? = null
    var expires: Date? = null
    var generator: String? = null

    var error: Int? = null
    var errorLong: String? = null
}
