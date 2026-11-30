package com.semenova.vkandroidproject.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.semenova.vkandroidproject.domain.AppItem

@Database(entities = [AppItemDbModel::class],
    version = 1,
    exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}