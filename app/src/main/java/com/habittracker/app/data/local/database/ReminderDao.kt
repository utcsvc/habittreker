package com.habittracker.app.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habittracker.app.data.local.database.entity.ReminderTimeEntity
import kotlin.coroutines.suspendFunction

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminder_times WHERE habitId = :habitId ORDER BY hour ASC, minute ASC")
    suspend fun getByHabit(habitId: Long): List<ReminderTimeEntity>

    @Query("SELECT * FROM reminder_times WHERE id = :id")
    suspend fun getById(id: Long): ReminderTimeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderTimeEntity): Long

    @Update
    suspend fun update(reminder: ReminderTimeEntity)

    @Delete
    suspend fun delete(reminder: ReminderTimeEntity)

    @Query("DELETE FROM reminder_times WHERE habitId = :habitId")
    suspend fun deleteByHabit(habitId: Long)
}
