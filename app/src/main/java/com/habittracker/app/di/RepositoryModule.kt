package com.habittracker.app.di

import android.content.Context
import com.habittracker.app.data.local.database.CompletionDao
import com.habittracker.app.data.local.database.HabitDao
import com.habittracker.app.data.local.database.ReminderDao
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.data.repository.HabitRepositoryImpl
import com.habittracker.app.data.repository.SettingsRepository
import com.habittracker.app.data.repository.SettingsRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideHabitRepository(
        habitDao: HabitDao,
        reminderDao: ReminderDao,
        completionDao: CompletionDao
    ): HabitRepository =
        HabitRepositoryImpl(habitDao, reminderDao, completionDao)

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository =
        SettingsRepositoryImpl(context)
}
