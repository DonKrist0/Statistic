package com.example.mystatistic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "games")
data class GameEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platform: String? = null,        // e.g. Switch, PS5, PC
    val genre: String? = null,
    val title: String,
    val status: Status = Status.PLANNED, // PLANNED / PLAYING / DONE / DROPPED
    val rating: String,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val notes: String? = null
) {
    enum class Status { PLANNED, PLAYING, DONE, DROPPED }
}
