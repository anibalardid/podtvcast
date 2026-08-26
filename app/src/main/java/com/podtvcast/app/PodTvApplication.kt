package com.podtvcast.app

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.podtvcast.app.work.RefreshWorker

class PodTvApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Coil 3 singleton with network support (coil-network-okhttp on classpath).
        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context).build()
        }
        // Periodic background refresh of subscribed feeds.
        RefreshWorker.schedule(this)
    }
}
