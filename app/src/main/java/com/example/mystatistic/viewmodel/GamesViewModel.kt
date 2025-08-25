package com.example.mystatistic.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mystatistic.data.AppDatabase
import com.example.mystatistic.data.model.GameEntry
import com.example.mystatistic.repository.TrackerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GamesViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val repo = TrackerRepository(db.bookDao(), db.gameDao(), db.authorDao())

    val items = repo.games.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(item: GameEntry) { viewModelScope.launch { repo.addGame(item) } }
    fun delete(item: GameEntry) { viewModelScope.launch { repo.deleteGame(item) } }
    fun save(game: GameEntry) { // insert или update по id
        viewModelScope.launch {
            if (game.id == 0L) repo.addGame(game) else repo.updateGame(game)
        }
    }
}