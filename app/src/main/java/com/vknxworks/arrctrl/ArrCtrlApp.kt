package com.vknxworks.arrctrl

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vknxworks.arrctrl.ui.lock.AppLock
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.vknxworks.arrctrl.data.net.ServerCallFactory
import com.vknxworks.arrctrl.data.notify.NotifySchedule
import com.vknxworks.arrctrl.data.notify.Notifications
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ArrCtrlApp : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.finishReset()
        Notifications.ensureChannels(this)
        // The app lock: locks after the chosen time away ("Lock again").
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                AppLock.onForeground(container.vault.enabled, container.settings.settings.value.lockTimeout.millis)
            }

            override fun onStop(owner: LifecycleOwner) {
                AppLock.onBackground(container.vault.enabled, container.settings.settings.value.lockTimeout.millis)
            }
        })
        // The home screen widgets are gone: stop the refresh jobs an earlier version scheduled and delete
        // the titles and download names it had saved for them.
        container.appScope.launch {
            runCatching {
                val work = androidx.work.WorkManager.getInstance(this@ArrCtrlApp)
                work.cancelUniqueWork("arrctrl-widgets")
                work.cancelUniqueWork("arrctrl-widgets-now")
            }
            runCatching {
                java.io.File(filesDir, "widgets.json").delete()
                java.io.File(filesDir, "widgets.json.tmp").delete()
            }
        }
        // What an earlier version left readable is encrypted now, also when no check will come.
        container.appScope.launch(kotlinx.coroutines.Dispatchers.IO) { runCatching { container.seen.sealOld() } }
        // Keep background checks, ongoing updates and the registration with ntfy in line with the settings.
        container.appScope.launch {
            container.settings.changes
                .map { listOf(it.notifyEnabled, it.notifyInterval, it.notifyOngoing, it.pushEnabled) to it }
                .distinctUntilChanged { a, b -> a.first == b.first }
                .collect { (_, s) -> runCatching { NotifySchedule.apply(this@ArrCtrlApp, s) } }
        }
    }

    /** Posters and fanart come from your own servers, through the same clients (keys, pinned certificates) as everything else. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { ServerCallFactory(container.http, container.servers) })) }
            .build()
}
