/**
 * Copyright © 2020-2026 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkInfo
import android.net.NetworkRequest
import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.imaginativeworld.oopsnointernet.utils.LogUtils
import org.imaginativeworld.oopsnointernet.utils.NoInternetUtils
import kotlin.coroutines.CoroutineContext

class NoInternetObserveComponent(
    private val applicationContext: Context,
    private val lifecycle: Lifecycle,
    private val listener: NoInternetObserverListener,
) : LifecycleObserver {

    companion object {
        private const val TAG = "NoInternetObserveComponent"
    }

    // A failed job must not cancel the scope, or later checks would never run.
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentJob: Job? = null

    private var connectivityManager: ConnectivityManager =
        applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private var connectivityManagerCallback: ConnectivityManager.NetworkCallback? = null

    init {
        LogUtils.d(TAG, "init")

        // Add to the lifecycle owner observer list.
        lifecycle.addObserver(this)
    }

    private fun initReceivers() {
        LogUtils.d(TAG, "initReceivers")

        updateConnection()

        // A second start() without stop() keeps the registered callback. Registering another
        // would leak it, and Android limits each app to about 100 callbacks.
        if (connectivityManagerCallback != null) return

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.N -> {
                connectivityManager.registerDefaultNetworkCallback(
                    getConnectivityManagerCallback(),
                )
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP -> {
                val builder = NetworkRequest.Builder()
                    .addTransportType(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)
                    .addTransportType(android.net.NetworkCapabilities.TRANSPORT_WIFI)
                    .addTransportType(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)
                connectivityManager.registerNetworkCallback(
                    builder.build(),
                    getConnectivityManagerCallback(),
                )
            }
        }
    }

    private fun updateConnection() {
        LogUtils.d(TAG, "updateConnection")

        val activeNetwork: NetworkInfo? = connectivityManager.activeNetworkInfo
        if (activeNetwork?.isConnected == true) {
            LogUtils.d(TAG, "activeNetwork?.isConnected == true")

            listener.onConnected()
        } else {
            LogUtils.d(TAG, "activeNetwork?.isConnected != true")

            checkInternetAndInvokeListener()
        }
    }

    private fun getConnectivityManagerCallback(): ConnectivityManager.NetworkCallback {
        LogUtils.d(TAG, "getConnectivityManagerCallback")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            connectivityManagerCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    LogUtils.d(TAG, "onAvailable(): $network")

                    // The callback runs on a background thread, but the listener updates views.
                    launchJob(Dispatchers.Main) {
                        listener.onConnected()
                    }
                }

                override fun onLost(network: Network) {
                    LogUtils.d(TAG, "onLost(): $network")

                    checkInternetAndInvokeListener()
                }
            }

            return connectivityManagerCallback!!
        } else {
            throw IllegalAccessError("This should not happened")
        }
    }

    /**
     * Check if the device is connected to the internet.
     * It checks if the device is connected (by wifi or data connection etc.) to the internet,
     * and ping google to make sure the connection is active.
     */
    private fun checkInternetAndInvokeListener() {
        LogUtils.d(TAG, "checkInternetAndInvokeListener")

        launchJob(Dispatchers.IO) {
            // Trust Android's own validation first, so blocked google.com doesn't mean offline.
            val hasActiveConnection = NoInternetUtils.hasValidatedConnection(applicationContext) ||
                (
                    NoInternetUtils.isConnectedToInternet(applicationContext) &&
                        NoInternetUtils.hasActiveInternetConnection()
                    )

            // Report both results: this job may have replaced a pending onConnected.
            withContext(Dispatchers.Main) {
                if (hasActiveConnection) {
                    listener.onConnected()
                } else {
                    listener.onDisconnected(NoInternetUtils.isAirplaneModeOn(applicationContext))
                }
            }
        }
    }

    /**
     * Replace the running job, so that an outdated connection state never reaches the listener.
     */
    @Synchronized
    private fun launchJob(context: CoroutineContext, block: suspend CoroutineScope.() -> Unit) {
        currentJob?.cancel()
        currentJob = coroutineScope.launch(context, block = block)
    }

    /**
     * Start listening.
     */
    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun start() {
        LogUtils.d(TAG, "start")

        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.INITIALIZED)) {
            LogUtils.d(TAG, "start(): the lifecycle is destroyed")
            return
        }

        listener.onStart()

        initReceivers()
    }

    /**
     * Stop listening.
     */
    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    fun stop() {
        LogUtils.d(TAG, "stop")

        unregisterCallback()

        currentJob?.cancel()

        listener.onStop()
    }

    /**
     * Release the coroutine scope and the lifecycle observer.
     */
    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun destroy() {
        LogUtils.d(TAG, "destroy")

        unregisterCallback()

        coroutineScope.cancel()

        lifecycle.removeObserver(this)
    }

    private fun unregisterCallback() {
        connectivityManagerCallback?.let {
            try {
                connectivityManager.unregisterNetworkCallback(it)
            } catch (e: IllegalArgumentException) {
                // The callback is not registered.
            }
        }

        connectivityManagerCallback = null
    }

    interface NoInternetObserverListener {
        fun onStart()
        fun onConnected()
        fun onDisconnected(isAirplaneModeOn: Boolean)
        fun onStop()
    }
}
