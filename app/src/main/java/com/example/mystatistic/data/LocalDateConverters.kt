package com.example.mystatistic.data

import androidx.room.TypeConverter
import java.time.LocalDate

class LocalDateConverters {
    @TypeConverter
    fun fromIso(value: String?): LocalDate? = value?.let(LocalDate::parse) // "2015-08-26" -> LocalDate

    @TypeConverter
    fun toIso(date: LocalDate?): String? = date?.toString() // LocalDate -> "2015-08-26"
}