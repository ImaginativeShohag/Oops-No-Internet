/**
 * Copyright © 2019-2026 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import android.widget.Toast
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object NoInternetUtils {

    private const val TAG = "NoInternetUtils"
    private const val CONNECT_TIMEOUT_MILLIS = 1500

    // Covers the TLS handshake as well, which takes over a second on slow networks.
    private const val READ_TIMEOUT_MILLIS = 10_000

    /**
     * Check if the device is connected with the Internet.
     */
    @JvmStatic
    fun isConnectedToInternet(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetworkInfo

        return activeNetwork?.isConnected == true
    }

    /**
     * Check if the device is in airplane mode.
     */
    @JvmStatic
    fun isAirplaneModeOn(context: Context): Boolean = Settings.Global.getInt(
        context.contentResolver,
        Settings.Global.AIRPLANE_MODE_ON,
        0,
    ) != 0

    /**
     * Check if Android has validated that the active network reaches the Internet.
     *
     * Android validates each network with its own connectivity check, so this needs no extra
     * request and keeps working where the vendor replaces Google's check with a local one.
     */
    @JvmStatic
    fun hasValidatedConnection(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = connectivityManager.getNetworkCapabilities(
            connectivityManager.activeNetwork,
        ) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Ping google.com to check if the internet connection is active.
     * It must be called from a background thread.
     */
    @JvmStatic
    fun hasActiveInternetConnection(): Boolean {
        var urlConnection: HttpURLConnection? = null
        try {
            urlConnection = URL("https://www.google.com").openConnection() as HttpURLConnection

            urlConnection.setRequestProperty("User-Agent", "Test")
            urlConnection.setRequestProperty("Connection", "close")
            urlConnection.connectTimeout = CONNECT_TIMEOUT_MILLIS
            // Without a read timeout, a connection that stops responding blocks forever.
            urlConnection.readTimeout = READ_TIMEOUT_MILLIS
            urlConnection.connect()

            // Google answers 204, not 200, when the request asks to close the connection.
            return urlConnection.responseCode in HttpURLConnection.HTTP_OK..299
        } catch (e: IOException) {
            LogUtils.e(TAG, "hasActiveInternetConnection(): $e")
        } finally {
            urlConnection?.disconnect()
        }
        return false
    }

    /**
     * Open the system settings.
     */
    @JvmStatic
    fun turnOnMobileData(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "It cannot open settings!", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Open the wifi settings.
     */
    @JvmStatic
    fun turnOnWifi(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "It cannot open settings!", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Open the airplane mode settings.
     */
    @JvmStatic
    fun turnOffAirplaneMode(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "It cannot open settings!", Toast.LENGTH_LONG).show()
        }
    }
}
