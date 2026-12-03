/**
 * Copyright © 2019-2020 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // A library has no app of its own, so this is the test APK's context.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("org.imaginativeworld.oopsnointernet.test", appContext.packageName)
    }
}
