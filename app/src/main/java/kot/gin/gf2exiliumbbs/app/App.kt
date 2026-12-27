package kot.gin.gf2exiliumbbs.app

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.net.toUri
import androidx.room.Room
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.util.DebugLogger
import com.tencent.mmkv.MMKV
import kot.gin.gf2exiliumbbs.database.GF2Database
import kot.gin.gf2exiliumbbs.mmkv.MMKVPreference
import kot.gin.gf2exiliumbbs.routes.Route
import kot.gin.gf2exiliumbbs.routes.Route.Companion.toRoute
import kot.gin.gf2exiliumbbs.utils.getClipText
import kot.gin.retrofit.callback.GF2Callback
import kot.gin.retrofit.exception.GF2Exception
import kot.gin.retrofit.repository.GF2Call
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class App : Application(), SingletonImageLoader.Factory {
    lateinit var versionName: String
    var versionCode: Long = 0L
    lateinit var database: GF2Database
    lateinit var emojiImageLoader: ImageLoader

    override fun onCreate() {
        super.onCreate()
        MMKV.initialize(this)
        INSTANCE = this

        // 为emoji图片单数创建ImageLoader
        emojiImageLoader = ImageLoader.Builder(this)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        OkHttpClient.Builder()
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(30, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS)
                            .build()
                    )
                )
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    add(AnimatedImageDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCache {
                DiskCache.Builder()
                    .directory(this.dataDir.resolve("emoji_cache").toOkioPath())
                    .maxSizeBytes(MMKVPreference.emojiCacheSizeMB.toLong() * 1024 * 1024)
                    .build()
            }
            .logger(DebugLogger())
            .build()

        // 删除旧数据库
        //        this.deleteDatabase("GF2Database")
        // 初始化数据库
        this.database =
            Room.databaseBuilder(this, GF2Database::class.java, GF2Database::class.java.simpleName)
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build()

        // 获取当前应用版本
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        this.versionName = packageInfo.versionName ?: ""
        this.versionCode = if (android.os.Build.VERSION.SDK_INT >= 28) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }

        dLog("当前应用版本: $versionName")

    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(okHttpClient))
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    add(AnimatedImageDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(MMKVPreference.imageCacheSizeMB.toLong() * 1024 * 1024)
                    .build()
            }
            .logger(DebugLogger())
            .build()
    }

    companion object {
        lateinit var INSTANCE: App
        private val mainHandler = Handler(Looper.getMainLooper())
        const val DEFAULT_TAG = "GF2-APP"

        val SIMPLE_DATE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yy-MM-dd HH:mm")

        /**
         * debug日志，将简单类名作为TAG
         */
        fun Any.dLog(msg: String, tag: String? = null) {
            Log.d(tag ?: this.javaClass.simpleName ?: DEFAULT_TAG, msg)
        }

        /**
         * info日志，将简单类名作为TAG
         */
        fun Any.iLog(msg: String, tag: String? = null) {
            Log.i(tag ?: this.javaClass.simpleName ?: DEFAULT_TAG, msg)
        }

        fun Any.toast(message: String, tag: String? = null) {
            dLog(message, tag)
            mainHandler.post {
                Toast.makeText(INSTANCE, message, Toast.LENGTH_SHORT).show()
            }
        }

        /**
         * 尝试打开剪贴板中的内部链接
         */
        fun openInnerUrl(found: (Route) -> Unit) {
            INSTANCE.getClipText()?.toRoute()?.let { found(it) } ?: toast("剪贴板中未发现可打开链接")
        }

        fun Any.toastDev(message: String, tag: String? = null) =
            toast("待开发功能: $message", "TODO-DEV")

        /**
         * 将 Retrofit Call 转换为 suspend 函数
         *
         * 使用示例：
         * val result = api.loginPwd(form).awaitSuspend()
         */
        suspend fun <T> GF2Call<T>.awaitSuspend(): T? {
            return suspendCancellableCoroutine { continuation ->
                continuation.invokeOnCancellation {
                    cancel()
                }

                enqueue(object : GF2Callback<T>() {
                    override fun handleException(exception: GF2Exception) {
                        continuation.resumeWithException(exception)
                    }

                    override fun onSuccess(data: T?) {
                        continuation.resume(data)
                    }
                })
            }
        }

        suspend fun <T> Call<T>.awaitSuspends(): T? {
            return suspendCancellableCoroutine { continuation ->
                continuation.invokeOnCancellation {
                    cancel()
                }

                enqueue(object : Callback<T> {
                    override fun onFailure(call: Call<T>, t: Throwable) {
                        continuation.resumeWithException(t)
                    }

                    override fun onResponse(p0: Call<T?>, p1: Response<T?>) {
                        continuation.resume(p1.body())
                    }
                })
            }
        }

        fun openUrl(url: String, context: Context) {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            context.startActivity(intent)
        }

        fun Context.onClickLink(url: String, onNav: (Route) -> Unit) {
            url.toRoute()?.let { onNav(it) } ?: this.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        }
    }
}