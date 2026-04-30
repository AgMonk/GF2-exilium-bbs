package kot.gin.gf2exiliumbbs.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast

class App : Application() {
    override fun onCreate() {
        super.onCreate()








        INSTANCE = this
    }

    companion object {
        lateinit var INSTANCE: App
        private val mainHandler = Handler(Looper.getMainLooper())

        /**
         * debug日志，将简单类名作为TAG
         */
        fun Any.dLog(msg: String, tag: String? = null) {
            Log.d(tag ?: this.javaClass.simpleName, msg)
        }

        /**
         * info日志，将简单类名作为TAG
         */
        fun Any.iLog(msg: String, tag: String? = null) {
            Log.i(tag ?: this.javaClass.simpleName, msg)
        }

        fun Any.toast(message: String, tag: String? = null) {
            dLog(message, tag)
            mainHandler.post {
                Toast.makeText(INSTANCE, message, Toast.LENGTH_SHORT).show()
            }
        }

    }
}