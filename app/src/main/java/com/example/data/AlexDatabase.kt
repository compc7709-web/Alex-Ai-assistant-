package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ReminderEntity::class, PreferenceEntity::class, LogEntity::class, com.example.brain.model.LessonEntity::class], version = 2, exportSchema = false)
abstract class AlexDatabase : RoomDatabase() {
    abstract fun alexDao(): AlexDao

    companion object {
        @Volatile
        private var INSTANCE: AlexDatabase? = null

        fun getDatabase(context: Context): AlexDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlexDatabase::class.java,
                    "alex_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
