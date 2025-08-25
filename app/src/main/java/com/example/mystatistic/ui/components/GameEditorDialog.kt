package com.example.mystatistic.ui.components


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mystatistic.data.manuals.GenreCatalog
import com.example.mystatistic.data.model.GameEntry
import java.time.LocalDate
import com.example.mystatistic.data.manuals.PlatformCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameEditorDialog(
    initial: GameEntry?, // null → добавление, не null → редактирование
    onDismiss: () -> Unit,
    onSave: (GameEntry) -> Unit,
    onDelete: ((GameEntry) -> Unit)? = null
) {
    val isEdit = initial != null


    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var platformText by remember { mutableStateOf(initial?.platform.orEmpty()) }
    var rating by remember { mutableStateOf(initial?.rating.orEmpty()) }
    var genre by remember { mutableStateOf(initial?.genre) }
    var genreText by remember { mutableStateOf(initial?.genre.orEmpty()) }
    var status by remember { mutableStateOf(initial?.status ?: GameEntry.Status.DONE) }
    var endDate by remember { mutableStateOf<LocalDate?>(initial?.endDate) }
    var startDate by remember { mutableStateOf<LocalDate?>(initial?.startDate) }
    var notes by remember { mutableStateOf(initial?.notes) }

    var platformExpanded by remember { mutableStateOf(false) }
    var genreExpanded by remember { mutableStateOf(false) }
    val platformSuggestions by remember(platformText) {
        mutableStateOf(PlatformCatalog.suggest(platformText, limit = 8))
    }
    val genreSuggestions by remember(genreText) {
        mutableStateOf(GenreCatalog.suggest(genreText, limit = 8))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    val normalizedPlatform = PlatformCatalog.normalize(platformText)
                    val normalizedGenre = GenreCatalog.normalize(genreText)
                    val base = initial ?: GameEntry(
                        id = 0L,
                        title = title,
                        platform = normalizedPlatform,
                        rating = rating,
                        genre = normalizedGenre,
                        status = status,
                        endDate = endDate,
                        startDate = startDate
                    )
                    val updated = base.copy(
                        title = title.trim(),
                        platform = normalizedPlatform,
                        rating = rating.trim(),
                        genre = normalizedGenre,
                        status = status,
                        endDate = endDate,
                        startDate = startDate
                    )
                    onSave(updated)
                    onDismiss()
                }
            ) { Text(if (isEdit) "Сохранить" else "Добавить") }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isEdit && onDelete != null) {
                    TextButton(onClick = { initial?.let(onDelete); onDismiss() }) {
                        Text("Удалить")
                    }
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        },
        title = { Text(if (isEdit) "Редактировать игру" else "Добавить игру") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                // ПЛАТФОРМА — редактируемое поле с подсказками (ExposedDropdown)
                ExposedDropdownMenuBox(
                    expanded = platformExpanded,
                    onExpandedChange = { platformExpanded = !platformExpanded }
                ) {
                    OutlinedTextField(
                        value = platformText,
                        onValueChange = { platformText = it },
                        label = { Text("Платформа") },
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )


                    ExposedDropdownMenu(
                        expanded = platformExpanded && platformSuggestions.isNotEmpty(),
                        onDismissRequest = { platformExpanded = false }
                    ) {
                        platformSuggestions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
//                                leadingIcon = opt.iconRes?.let { id -> { Icon(painterResource(id), null) } },
                                onClick = {
                                    platformText = opt.label
                                    platformExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))


                // ЖАНР — редактируемое поле с подсказками (ExposedDropdown)
                ExposedDropdownMenuBox(
                    expanded = genreExpanded,
                    onExpandedChange = { genreExpanded = !genreExpanded }
                ) {
                    OutlinedTextField(
                        value = genreText,
                        onValueChange = { platformText = it },
                        label = { Text("Жанр") },
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )


                    ExposedDropdownMenu(
                        expanded = genreExpanded && genreSuggestions.isNotEmpty(),
                        onDismissRequest = { genreExpanded = false }
                    ) {
                        genreSuggestions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = {
                                    genreText = opt.label
                                    genreExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))


                OutlinedTextField(
                    value = rating,
                    onValueChange = { rating = it },
                    label = { Text("Рейтинг (напр. 1,5)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                DateField(
                    label = "Дата создания",
                    value = startDate,
                    onChange = { startDate = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                DateField(
                    label = "Дата прохождения",
                    value = endDate,
                    onChange = { endDate = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                genre?.let { it1 ->
                    OutlinedTextField(
                        value = it1,
                        onValueChange = { genre = it },
                        label = { Text("Жанр") },
                        minLines = 1,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { /* закрывать не обязательно */ }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

            }
        }
        )

//    AlertDialog(
//        imeAction = ImeAction.Next
//    ),
//    modifier = Modifier.fillMaxWidth()
//    )
//    Spacer(Modifier.height(8.dp))
//
//
//// Статус — выпадающий список из enum
//    var expanded by remember { mutableStateOf(false) }
//    ExposedDropdownMenuBox(
//        expanded = expanded,
//        onExpandedChange = { expanded = !expanded }
//    ) {
//        OutlinedTextField(
//            value = status.name,
//            onValueChange = {},
//            readOnly = true,
//            label = { Text("Статус") },
//            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
//            modifier = Modifier
//                .menuAnchor()
//                .fillMaxWidth()
//        )
//        ExposedDropdownMenu(
//            expanded = expanded,
//            onDismissRequest = { expanded = false }
//        ) {
//            GameEntry.Status.entries.forEach { s ->
//                DropdownMenuItem(
//                    text = { Text(s.name) },
//                    onClick = { status = s; expanded = false }
//                )
//            }
//        }
//    }
//    Spacer(Modifier.height(8.dp))
//
//
//    DateField(
//        label = "Дата прохождения",
//        value = finishedAt,
//        onChange = { finishedAt = it },
//        modifier = Modifier.fillMaxWidth()
//    )
//    Spacer(Modifier.height(8.dp))
//
//
//    OutlinedTextField(
//        value = notes,
//        onValueChange = { notes = it },
//        label = { Text("Заметки") },
//        minLines = 3,
//        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
//        keyboardActions = KeyboardActions(onDone = { /* закрывать не обязательно */ }),
//        modifier = Modifier.fillMaxWidth()
//    )
//}
//}
//)

}