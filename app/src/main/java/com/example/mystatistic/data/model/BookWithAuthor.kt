package com.example.mystatistic.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class BookWithAuthor(
    @Embedded val book: BookEntry,
    @Relation(parentColumn = "authorId", entityColumn = "id")
    val author: Author?
)