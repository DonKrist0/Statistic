package com.example.mystatistic.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Заголовок игры с градиентом и угловатым локальным шрифтом.
 * Быстрый и надёжный вариант без Google Play Services/сертификатов.
 *
 * Шрифт берём из res/font (см. инструкции ниже). По умолчанию — russo_one.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GameTitle(
    title: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    marquee: Boolean = true,
    // передай сюда R.font.*** своего шрифта; по умолчанию пытаемся russo_one
    fontRes: Int? = null
) {
    // Градиент строго внутри @Composable
    val cs = MaterialTheme.colorScheme
    val gradient = remember(cs.primary, cs.tertiary) {
        Brush.linearGradient(listOf(cs.primary, cs.tertiary))
    }

    // Попробуем взять локальный шрифт, если он передан/существует; иначе — системный.
    val family: FontFamily? = remember(fontRes) {
        try {
            fontRes?.let { FontFamily(Font(it)) }
        } catch (_: Throwable) { null }
    }

    // Чуть меньше, чем headline — чтобы не спорил с бейджами
    val baseStyle = MaterialTheme.typography.titleMedium.copy(
        fontFamily = family ?: MaterialTheme.typography.titleMedium.fontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.sp,
        color = Color.Unspecified // цвет зададим через градиентный SpanStyle ниже
    )

    val annotated = remember(title, gradient) {
        buildAnnotatedString { withStyle(SpanStyle(brush = gradient)) { append(title) } }
    }

    var mod = modifier.fillMaxWidth()
    if (marquee) mod = mod.basicMarquee(iterations = 1, spacing = MarqueeSpacing(16.dp))

    Text(
        text = annotated,
        style = baseStyle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        modifier = mod
    )
}