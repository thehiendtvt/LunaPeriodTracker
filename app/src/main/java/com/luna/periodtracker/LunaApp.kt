package com.luna.periodtracker

import android.app.Application
import com.luna.periodtracker.data.db.AppDatabase

class LunaApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
