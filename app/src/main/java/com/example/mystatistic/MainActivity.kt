package com.example.mystatistic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.mystatistic.ui.components.AddBookDialog
import com.example.mystatistic.ui.components.AddGameDialog
import com.example.mystatistic.ui.components.GameEditorDialog
import com.example.mystatistic.ui.screens.BooksScreen
import com.example.mystatistic.ui.screens.GamesScreen
import com.example.mystatistic.ui.theme.MyStatisticTheme
import com.example.mystatistic.data.model.BookEntry
import com.example.mystatistic.data.model.GameEntry
import com.example.mystatistic.viewmodel.BooksViewModel
import com.example.mystatistic.viewmodel.GamesViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MyStatisticTheme {
        val booksVm: BooksViewModel = viewModel()
        val gamesVm: GamesViewModel = viewModel()

        var tab by remember { mutableStateOf(0) }
        var showAdd by remember { mutableStateOf(false) }

        val context = androidx.compose.ui.platform.LocalContext.current
        val scope = rememberCoroutineScope()

        val exportLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { uri ->
            if (uri != null) scope.launch {
                val ok = com.example.mystatistic.data.backup.BackupManager(context).exportTo(uri)
                Toast.makeText(context, if (ok) "Экспорт завершён" else "Ошибка экспорта", Toast.LENGTH_SHORT).show()
            }
        }

        val importLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) scope.launch {
                val ok = com.example.mystatistic.data.backup.BackupManager(context).importFrom(uri)
                Toast.makeText(context, if (ok) "Импорт завершён" else "Ошибка импорта", Toast.LENGTH_SHORT).show()
            }
        }

        Scaffold(
            topBar = {
                var menu by remember { mutableStateOf(false) }
                CenterAlignedTopAppBar(
                    title = { Text("Личный трекер") },
                    actions = {
                        IconButton(onClick = { menu = true }) { Text("⋮") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("Экспорт .db") },
                                onClick = { menu = false; exportLauncher.launch("tracker.db") }
                            )
                            DropdownMenuItem(
                                text = { Text("Импорт .db") },
                                onClick = { menu = false; importLauncher.launch(arrayOf("application/octet-stream", "*/*")) }
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAdd = true }) { Text("+") }
            }
        ) { padding ->
            Surface(Modifier.fillMaxSize().padding(padding)) {
                Column {
                    TabRow(selectedTabIndex = tab) {
                        Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Книги") })
                        Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Игры") })
                    }
                    when (tab) {
                        0 -> BooksScreen(booksVm)
                        else -> GamesScreen(gamesVm)
                    }
                    if (showAdd) {
                        when (tab) {
                            0 -> {
                                val authors by booksVm.authors.collectAsStateWithLifecycle()
                                AddBookDialog(
                                    authors = authors,
                                    onDismiss = { showAdd = false },
                                    onSave = { title, authorName, notes -> booksVm.saveBook(title, authorName, notes) }
                                )
                            }
                            1 -> GameEditorDialog(
                                initial = null,
                                onDismiss = { showAdd = false },
                                onSave = { gamesVm.save(it) },
                                onDelete = { gamesVm.delete(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}