package com.centralasia.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.centralasia.app.data.remote.NetworkModule

class CentralAsiaApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /** Coil shares the OkHttp client so image requests send a proper User-Agent. */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient(NetworkModule.okHttpClient)
            .crossfade(true)
            .build()
}
