package com.example.capstone.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TriviaEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {

    abstract fun triviaDao(): TriviaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "trivia_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}