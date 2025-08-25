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
import java.math.BigDecimal

/**
 * Маленький бейдж рейтинга вида ★ 1,5 в правом верхнем углу карточки.
 * rating хранится как строка (в т.ч. с запятой: "1,5").
 */
@Composable
fun RatingBadge(
    rating: String?,
    modifier: Modifier = Modifier
) {
    val cleaned = rating?.trim().orEmpty()
    if (cleaned.isEmpty()) return

    val normalized = normalizeRatingString(cleaned)

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = modifier.clip(RoundedCornerShape(12.dp))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Text("★ ", style = MaterialTheme.typography.labelLarge)
            Text(normalized, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

private fun normalizeRatingString(raw: String): String {
    // Переводим запятую в точку, парсим как BigDecimal, срезаем хвостовые нули, показываем с запятой.
    val std = raw.replace(',', '.')
    return try {
        BigDecimal(std).stripTrailingZeros().toPlainString().replace('.', ',')
    } catch (_: Throwable) {
        raw // если не парсится — показываем как есть
    }
}