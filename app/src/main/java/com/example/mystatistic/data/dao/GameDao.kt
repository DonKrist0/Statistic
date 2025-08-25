package com.example.mystatistic.data.dao

import androidx.room.*
import com.example.mystatistic.data.model.GameEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY id DESC")
    fun observeAll(): Flow<List<GameEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GameEntry)

    @Update
    suspend fun update(entity: GameEntry)

    @Delete
    suspend fun delete(item: GameEntry)
}