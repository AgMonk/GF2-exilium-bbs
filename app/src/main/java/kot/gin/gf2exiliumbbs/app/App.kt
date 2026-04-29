package kot.gin.gf2exiliumbbs.app

import android.app.Application
import android.util.Log

class App : Application() {


    companion object {
        /**
         * debug日志，将简单类名作为TAG
         */
        fun Any.dLog(msg: String) {
            Log.d(this.javaClass.simpleName, msg)
        }

        /**
         * info日志，将简单类名作为TAG
         */
        fun Any.iLog(msg: String) {
            Log.i(this.javaClass.simpleName, msg)
        }
    }
}