package com.habittracker.app.data.local.database.typeconverters

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

object Converters {

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun localDateToString(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun fromDayOfWeekMask(value: Int?): Int? = value

    @TypeConverter
    fun dayOfWeekMaskToInt(value: Int?): Int? = value
}
