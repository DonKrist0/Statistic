package com.example.mystatistic.data.manuals

import android.util.Log
import androidx.annotation.DrawableRes
import com.example.mystatistic.R

object PlatformCatalog {
    data class Option(
        val code: String, // короткий код (можно не использовать отдельно)
        val label: String, // каноническое имя, то что показываем/сохраняем
        val aliases: Set<String>, // синонимы/опечатки/вариации
        @DrawableRes val iconRes: Int?
    )

    private val OPTIONS: List<Option> = listOf(
        Option("PS5", "PlayStation 5", setOf("ps5", "ps 5", "playstation 5", "ps", "palystation 5"), R.drawable.ic_platform_ps),
        Option("PS4", "PlayStation 4", setOf("ps4", "ps 4", "playstation 4"), R.drawable.ic_platform_ps),
        Option("PS3", "PlayStation 3", setOf("ps3", "ps 3", "playstation 3"), R.drawable.ic_platform_ps),
        Option("XSX", "Xbox Series", setOf("xsx", "xss", "xbox series", "series x", "series s"), R.drawable.ic_platform_xbox),
        Option("XONE", "Xbox One", setOf("xone", "xbox one", "one"), R.drawable.ic_platform_xbox),
        Option("X360", "Xbox 360", setOf("x360", "xbox360", "xbox 360"), R.drawable.ic_platform_xbox),
        Option("SWITCH", "Nintendo Switch", setOf("switch", "ns", "nintendo switch"), R.drawable.ic_platform_switch_2),
        Option("PC", "PC", setOf("pc", "windows", "steam", "win", "computer"), R.drawable.ic_platform_pc),
        Option("DECK", "Steam Deck", setOf("deck", "steam deck"), R.drawable.ic_platform_pc),
        Option("VITA", "PS Vita", setOf("ps vita", "vita", "psv"), R.drawable.ic_platform_ps),
        Option("3DS", "Nintendo 3DS", setOf("3ds", "n3ds", "nintendo 3ds"), R.drawable.ic_platform_ds),
        Option("ANDROID", "Android", setOf("android"), R.drawable.ic_platform_pc),
        Option("OTHER", "Other", setOf("other", "другое", "прочее"), null)
    )

    fun all(): List<Option> = OPTIONS


    /** Возвращает до [limit] подходящих платформ по подстроке (регистронезависимо). */
    fun suggest(query: String?, limit: Int = 8): List<Option> {
        val q = query?.trim()?.lowercase().orEmpty()
        if (q.isEmpty()) return OPTIONS.take(limit)
        return OPTIONS
            .map { opt ->
                val score = when {
                    opt.label.lowercase().startsWith(q) -> 0
                    opt.aliases.any { it.startsWith(q) } -> 1
                    opt.label.lowercase().contains(q) -> 2
                    opt.aliases.any { it.contains(q) } -> 3
                    else -> 99
                }
                opt to score
            }
            .filter { it.second < 99 }
            .sortedBy { it.second }
            .map { it.first }
            .take(limit)
    }

    /** Приводит ввод к каноническому label, если узнаём. Иначе — trimmed ввод (или null). */
    fun normalize(input: String?): String? {
        val raw = input?.trim().orEmpty()
        if (raw.isEmpty()) return null
        val lower = raw.lowercase()
        val hit = OPTIONS.firstOrNull { it.label.lowercase() == lower || lower in it.aliases }
        return hit?.label ?: raw
    }

    /** Иконка для платформы (по каноническому или «как введено»). */
    @DrawableRes
    fun iconFor(input: String?): Int? {
        val norm = normalize(input) ?: return null
        val lower = norm.lowercase()
        Log.d("lower for icon: ", OPTIONS.firstOrNull { it.label.lowercase() == lower || lower in it.aliases }?.iconRes.toString())
        return OPTIONS.firstOrNull { it.label.lowercase() == lower || lower in it.aliases }?.iconRes
    }
}