package kot.gin.gf2exiliumbbs.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.room.Room
import kot.gin.gf2exiliumbbs.database.GF2Database

class App : Application() {
    lateinit var database: GF2Database
    override fun onCreate() {
        super.onCreate()

        // 初始化数据库
        this.database =
            Room.databaseBuilder(this, GF2Database::class.java, GF2Database::class.java.simpleName)
                // todo 版本硬升级，正式版需移除
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build()



        INSTANCE = this
    }

    companion object {
        lateinit var INSTANCE: App
        private val mainHandler = Handler(Looper.getMainLooper())
        const val DEFAULT_TAG = "GF2-APP"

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

    }
}