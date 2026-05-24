package kot.gin.gf2exiliumbbs.mmkv

import com.tencent.mmkv.MMKV
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

@Suppress("UNCHECKED_CAST")
class MMKVDelegate<T : Any>(
    val key: String,
    val defaultValue: T,
    val encode: ((T) -> Any)? = null,
    val decode: ((Any) -> T?)? = null,
) : ReadWriteProperty<Any, T> {
    private val kv = MMKV.defaultMMKV()

    override fun getValue(thisRef: Any, property: KProperty<*>): T {
        val def = kvDecode(defaultValue)
        if (def != null) return def
        if (encode != null && decode != null) {
            val ss = encode(defaultValue)
            val vv = kvDecode(ss)?.let { decode(it) }
            if (vv != null) return vv
        }
        return defaultValue
    }

    private fun kvDecode(value: Any): T? {
        return when (value) {
            is String -> kv.decodeString(key).takeIf { !it.isNullOrEmpty() } as? T
            is Int -> kv.decodeInt(key).takeIf { it != 0 } as? T
            is Boolean -> kv.decodeBool(key).takeIf { !it } as? T
            is Long -> kv.decodeLong(key).takeIf { it != 0L } as? T
            is Float -> kv.decodeFloat(key).takeIf { it != 0.0f } as? T
            is Double -> kv.decodeDouble(key).takeIf { it != 0.0 } as? T
            is Enum<*> -> value.javaClass.enumConstants?.firstOrNull { it.name == kv.decodeString(key) } as? T
            else -> null
        }
    }

    override fun setValue(thisRef: Any, property: KProperty<*>, value: T) {
        if (!kvEncode(value)) {
            if (encode == null || !kvEncode(encode(value))) {
                throw IllegalArgumentException("不支持的类型: ${defaultValue.javaClass}")
            }
        }
    }

    private fun kvEncode(value: Any): Boolean {
        return when (value) {
            is String -> kv.encode(key, value)
            is Int -> kv.encode(key, value)
            is Boolean -> kv.encode(key, value)
            is Long -> kv.encode(key, value)
            is Float -> kv.encode(key, value)
            is Double -> kv.encode(key, value)
            is Enum<*> -> kv.encode(key, value.name)
            else -> false
        }
    }

    interface Encoder<T> {
        fun encode(data: T): Any
    }

    interface Decoder<T> {
        fun decode(any: Any): T
    }
}