/**
 * Copyright © 2020 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet.sample

import android.app.Application
import timber.log.Timber

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
