package com.example.mystatistic.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.mystatistic.data.dao.AuthorDao
import com.example.mystatistic.data.dao.BookDao
import com.example.mystatistic.data.dao.GameDao
import com.example.mystatistic.data.model.BookEntry
import com.example.mystatistic.data.model.GameEntry
import com.example.mystatistic.data.model.Author

@Database(
    entities = [BookEntry::class, GameEntry::class, Author::class],
    version = 8,
    exportSchema = false
)
@TypeConverters(LocalDateConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun gameDao(): GameDao
    abstract fun authorDao(): AuthorDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "tracker.db"
            )
                .fallbackToDestructiveMigration() // ок для прототипа
                .build().also { INSTANCE = it }
        }

        fun closeAndClear() { synchronized(this) {
            INSTANCE?.close()
            INSTANCE = null
        } }
    }
}