package com.macave.app

import android.app.Application
import com.macave.app.data.AppDatabase

class MaCaveApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.get(this) }
}
