package com.habittracker.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.habittracker.app.data.local.database.entity.HabitCompletionEntity
import com.habittracker.app.data.local.database.entity.HabitEntity
import com.habittracker.app.data.local.database.entity.ReminderTimeEntity
import com.habittracker.app.data.local.database.typeconverters.Converters

@Database(
    entities = [HabitEntity::class, ReminderTimeEntity::class, HabitCompletionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun reminderDao(): ReminderDao
    abstract fun completionDao(): CompletionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "habit_tracker.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun clearInstance() {
            INSTANCE = null
        }
    }
}
