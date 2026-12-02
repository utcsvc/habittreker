package com.habittracker.app.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habittracker.app.data.local.database.entity.HabitCompletionEntity
import kotlin.coroutines.suspendFunction

@Dao
interface CompletionDao {

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun getByHabitAndDate(habitId: Long, date: Long): HabitCompletionEntity?

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY date DESC")
    suspend fun getAllForHabit(habitId: Long): List<HabitCompletionEntity>

    @Query("SELECT date FROM completions WHERE habitId = :habitId AND completed = 1 ORDER BY date ASC")
    suspend fun getCompletedDates(habitId: Long): List<Long>

    @Query("SELECT * FROM completions WHERE date BETWEEN :from AND :to ORDER BY date ASC")
    suspend fun getBetween(from: Long, to: Long): List<HabitCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(completion: HabitCompletionEntity)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun delete(habitId: Long, date: Long)
}
