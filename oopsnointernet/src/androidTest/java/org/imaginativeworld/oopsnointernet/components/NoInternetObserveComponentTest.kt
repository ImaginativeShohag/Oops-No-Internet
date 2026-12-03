/**
 * Copyright © 2026 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet.components

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.imaginativeworld.oopsnointernet.utils.NoInternetUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * These tests need a device with a working Internet connection.
 */
@RunWith(AndroidJUnit4::class)
class NoInternetObserveComponentTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private class RecordingListener : NoInternetObserveComponent.NoInternetObserverListener {
        val starts = AtomicInteger()
        val connected = CountDownLatch(1)

        override fun onStart() {
            starts.incrementAndGet()
        }

        override fun onConnected() {
            connected.countDown()
        }

        override fun onDisconnected(isAirplaneModeOn: Boolean) = Unit

        override fun onStop() = Unit
    }

    private fun newLifecycle(): LifecycleRegistry {
        val owner = object : LifecycleOwner {
            override lateinit var lifecycle: LifecycleRegistry
        }
        owner.lifecycle = LifecycleRegistry.createUnsafe(owner)
        return owner.lifecycle
    }

    @Test
    fun validatedConnectionIsReported() {
        assertTrue(NoInternetUtils.hasValidatedConnection(context))
    }

    @Test
    fun activeInternetConnectionIsReported() {
        assertTrue(NoInternetUtils.hasActiveInternetConnection())
    }

    @Test
    fun repeatedStartDoesNotLeakNetworkCallbacks() {
        val lifecycle = newLifecycle()
        val listener = RecordingListener()
        val component = NoInternetObserveComponent(context, lifecycle, listener)

        // Android throws TooManyRequestsException after about 100 callbacks per app.
        repeat(150) { component.start() }

        assertEquals(150, listener.starts.get())
        assertTrue(listener.connected.await(5, TimeUnit.SECONDS))

        component.stop()
    }

    @Test
    fun destroyReleasesTheObserverAndIgnoresLaterStarts() {
        val lifecycle = newLifecycle()
        val listener = RecordingListener()
        NoInternetObserveComponent(context, lifecycle, listener)

        lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        assertEquals(1, listener.starts.get())
        assertEquals(1, lifecycle.observerCount)

        lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        assertEquals(0, lifecycle.observerCount)
    }

    @Test
    fun startAfterDestroyIsIgnored() {
        val lifecycle = newLifecycle()
        val listener = RecordingListener()
        val component = NoInternetObserveComponent(context, lifecycle, listener)

        lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        lifecycle.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        component.start()

        assertEquals(1, listener.starts.get())
    }
}
