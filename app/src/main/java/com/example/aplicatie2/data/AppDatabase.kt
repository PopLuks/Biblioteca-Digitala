package com.example.aplicatie2.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Review::class, User::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reviewDao(): ReviewDao
    abstract fun userDao(): UserDao
}
