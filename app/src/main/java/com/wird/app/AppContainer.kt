package com.wird.app.data

import android.content.Context
import androidx.room.Room
import com.wird.app.reminders.Reminders

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val prefs = WirdPrefs(appContext)
    private val db: WirdDatabase = Room.databaseBuilder(appContext, WirdDatabase::class.java, "wird_tasks.db")
        .fallbackToDestructiveMigration()
        .build()
    val taskDao: TaskDao = db.taskDao()

    init {
        Reminders.ensureChannel(appContext)
    }
}
