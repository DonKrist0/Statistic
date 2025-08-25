package com.example.mystatistic.data.dao

import androidx.room.*
import com.example.mystatistic.data.model.Author
import kotlinx.coroutines.flow.Flow

@Dao
interface AuthorDao {
    @Query("SELECT * FROM authors ORDER BY name ASC")
    fun observeAll(): Flow<List<Author>>

    @Query("SELECT * FROM authors WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): Author?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: Author): Long
}