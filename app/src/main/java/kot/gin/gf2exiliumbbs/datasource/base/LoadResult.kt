package kot.gin.gf2exiliumbbs.datasource.base


sealed class LoadResult<K, V> {
    data class Error<K, V>(val throwable: Throwable) : LoadResult<K, V>()
    data class Success<K, V>(val key: K, val value: V) : LoadResult<K, V>()
}