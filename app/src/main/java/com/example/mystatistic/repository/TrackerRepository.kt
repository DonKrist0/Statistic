package com.example.mystatistic.repository

import com.example.mystatistic.data.dao.*
import com.example.mystatistic.data.model.Author
import com.example.mystatistic.data.model.BookEntry
import com.example.mystatistic.data.model.GameEntry

class TrackerRepository(
    private val bookDao: BookDao,
    private val gameDao: GameDao,
    private val authorDao: AuthorDao
) {
    // Books
    val booksWithAuthors = bookDao.observeAllWithAuthor()
    suspend fun addBook(item: BookEntry) = bookDao.insert(item)
    suspend fun deleteBook(item: BookEntry) = bookDao.delete(item)

    // Authors
    val authors = authorDao.observeAll()
    suspend fun ensureAuthorId(name: String): Long {
        val t = name.trim()
        authorDao.findByName(t)?.let { return it.id }
        val id = authorDao.insert(Author(name = t))
        return if (id > 0) id else authorDao.findByName(t)!!.id
    }

    // Games
    val games = gameDao.observeAll()
    suspend fun addGame(item: GameEntry) = gameDao.insert(item)
    suspend fun updateGame(e: GameEntry) = gameDao.update(e)
    suspend fun deleteGame(item: GameEntry) = gameDao.delete(item)
}
