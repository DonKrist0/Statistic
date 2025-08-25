package com.example.mystatistic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "books")
data class BookEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val authorId: Long? = null,
    val status: Status = Status.PLANNED, // PLANNED / READING / DONE / DROPPED
    val rating: Int? = null,             // 1..5
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val notes: String? = null
) {
    enum class Status { PLANNED, READING, DONE, DROPPED }
}