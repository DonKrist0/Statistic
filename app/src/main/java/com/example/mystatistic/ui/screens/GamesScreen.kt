package com.example.mystatistic.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mystatistic.data.model.GameEntry
import com.example.mystatistic.ui.components.DateBadge
import com.example.mystatistic.ui.components.GameTitle
import com.example.mystatistic.ui.components.RatingBadge
import com.example.mystatistic.viewmodel.GamesViewModel
import com.example.mystatistic.R
import com.example.mystatistic.ui.components.GameEditorDialog
import com.example.mystatistic.ui.components.PlatformWatermark


@Composable
fun GamesScreen(vm: GamesViewModel) {
    val items by vm.items.collectAsStateWithLifecycle()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items, key = { it.id }) { item ->
            GameRow(item = item, vm)
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun GameRow(item: GameEntry, vm: GamesViewModel) {
    val shape = RoundedCornerShape(16.dp)
    var editing by remember { mutableStateOf<GameEntry?>(null) }
        ElevatedCard(
            shape = shape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp) // расстояние между карточками
        ) {
            Box( modifier = Modifier.fillMaxSize().clip(shape)) {
                Column(Modifier.padding(12.dp)) {
                    GameTitle(
                        title = item.title,
                        modifier = Modifier.padding(end = 56.dp),
                        fontRes = R.font.russo_one
                    ) // чтобы не налезал на RatingBadge в правом верхнем углу
                    item.genre?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    item.endDate?.let { DateBadge(it, modifier = Modifier.padding(top = 8.dp)) }
                }

                PlatformWatermark(
                    platform = item.platform,
                    // можно слегка «выпустить» за край иконку, клип её отрежет красиво
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (20).dp, y = (20).dp)
                        .padding(8.dp),
                    size = 68.dp,
                    onClick = { editing = item }
                )
                RatingBadge(
                    rating = item.rating, // String? из твоей модели
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (5).dp, y = (-5).dp)
                        .padding(8.dp)
                )
            }
        }

        if (editing != null) {
            GameEditorDialog(
                initial = editing,
                onDismiss = { editing = null },
                onSave = { vm.save(it) },
                onDelete = { vm.delete(it) }
            )
        }
    }