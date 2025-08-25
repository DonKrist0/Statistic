package com.example.mystatistic.ui.components


import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import java.time.LocalDate
import java.time.format.DateTimeFormatter


/**
 * Компактный бейдж даты (например, даты прохождения игры) в формате dd.MM.yyyy.
 * Если дата = null — ничего не рисуем.
 */
@Composable
fun DateBadge(
    date: LocalDate?,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false, // если true → покажем "📅 12.03.2024" с текстом "Пройдено"
    label: String = "Пройдено"
) {
    if (date == null) return
    val text = date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))


    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.clip(RoundedCornerShape(12.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("📅 ", style = MaterialTheme.typography.labelLarge)
            if (showLabel) {
                Text("$label ", style = MaterialTheme.typography.labelLarge)
            }
            Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        }
    }
}