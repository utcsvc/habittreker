package com.habittracker.app.di

import android.content.Context
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.CompletionDao
import com.habittracker.app.data.local.database.HabitDao
import com.habittracker.app.data.local.database.ReminderDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getDatabase(context)

    @Provides
    @Singleton
    fun provideHabitDao(db: AppDatabase): HabitDao = db.habitDao()

    @Provides
    @Singleton
    fun provideReminderDao(db: AppDatabase): ReminderDao = db.reminderDao()

    @Provides
    @Singleton
    fun provideCompletionDao(db: AppDatabase): CompletionDao = db.completionDao()
}
