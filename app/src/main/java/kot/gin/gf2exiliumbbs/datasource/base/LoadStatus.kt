package kot.gin.gf2exiliumbbs.datasource.base

/**
 * 加载状态
 */
enum class LoadStatus {
    /**
     * 准备中
     */
    PREPARED,

    /**
     * 加载中
     */
    LOADING,

    /**
     * 加载失败
     */
    ERROR,

    /**
     * 加载成功
     */
    SUCCESS,
}