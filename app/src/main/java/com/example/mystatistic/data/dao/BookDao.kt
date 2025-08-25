package com.example.mystatistic.data.dao

import androidx.room.*
import com.example.mystatistic.data.model.BookEntry
import com.example.mystatistic.data.model.BookWithAuthor
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Transaction
    @Query("SELECT * FROM books ORDER BY id DESC")
    fun observeAllWithAuthor(): Flow<List<BookWithAuthor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BookEntry)

    @Update suspend fun update(item: BookEntry)
    @Delete suspend fun delete(item: BookEntry)
}