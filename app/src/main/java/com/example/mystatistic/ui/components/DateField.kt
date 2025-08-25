package com.example.mystatistic.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/**
 * Поле даты с маской ввода "дд.мм.гггг" без диалога календаря.
 * Пользователь вводит только цифры; точки проставляются автоматически.
 * Как только дата становится валидной — вызывается onChange(LocalDate).
 */
@Composable
fun DateField(
    label: String,
    value: LocalDate?,
    onChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "дд.мм.гггг"
){
    val formatter = remember {
        DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT)
            .withZone(ZoneId.systemDefault())
    }

    // сохраняем и текст, и позицию курсора
    var tfv by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(value?.format(formatter) ?: ""))
    }

    // синхронизация внешнего value → текста, курсор в конец
    LaunchedEffect(value) {
        val target = value?.format(formatter) ?: ""
        if (tfv.text != target) tfv = TextFieldValue(target, TextRange(target.length))
    }

    val digits = remember(tfv.text) { tfv.text.filter(Char::isDigit) }
    val masked = remember(digits) { toMaskedDate(digits.take(8)) }
    val isError = tfv.text.isNotEmpty() && parseStrict(masked, formatter) == null && digits.length == 8

    OutlinedTextField(
        value = tfv,
        onValueChange = { incoming ->
// 1) вытаскиваем только цифры, подставляем точки
            val newDigits = incoming.text.filter(Char::isDigit).take(8)
            val newMasked = toMaskedDate(newDigits)


// 2) считаем, сколько цифр было слева от курсора пользователя
            val digitsBeforeCaret = incoming.text.take(incoming.selection.end).count { it.isDigit() }
            val targetDigits = minOf(digitsBeforeCaret, newDigits.length)


// 3) маппим "N цифр слева" → "индекс в маске"
            val newCaret = positionAfterDigits(newMasked, targetDigits)


            tfv = TextFieldValue(newMasked, TextRange(newCaret))


// 4) если собрали валидные 8 цифр — уведомляем модель
            if (newDigits.length == 8) {
                parseStrict(newMasked, formatter)?.let { onChange(it) }
            } else if (newDigits.isEmpty()) {
                onChange(null)
            }
        },
        readOnly = false,
        singleLine = true,
        isError = isError,
        label = { Text(label) },
        placeholder = { if (tfv.text.isEmpty()) Text(placeholder) },
        trailingIcon = { Text("📅") },
        modifier = modifier
            .fillMaxWidth()
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { /* ставим курсор */ },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            parseStrict(masked, formatter)?.let { onChange(it) }
        }),
        supportingText = { if (isError) Text("Неверная дата", style = MaterialTheme.typography.bodySmall) }
    )
}

private fun toMaskedDate(digits: String): String {
    val sb = StringBuilder(10)
    for ((i, ch) in digits.withIndex()) {
        sb.append(ch)
        if (i == 1 || i == 3) sb.append('.')
    }
    return sb.toString()
}

/** Возвращает позицию курсора в маске **после** N цифр. */
private fun positionAfterDigits(masked: String, digitsCount: Int): Int {
    if (digitsCount <= 0) return 0
    var seen = 0
    for (i in masked.indices) {
        if (masked[i].isDigit()) {
            seen++
            if (seen == digitsCount) return (i + 1).coerceAtMost(masked.length)
        }
    }
    return masked.length
}

private fun parseStrict(text: String, formatter: DateTimeFormatter): LocalDate? =
    try { LocalDate.parse(text, formatter) } catch (_: Throwable) { null }