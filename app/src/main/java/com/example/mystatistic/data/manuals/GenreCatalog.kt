package com.example.mystatistic.data.manuals

object GenreCatalog {
    data class Option(
        val code: String, // короткий код (можно не использовать отдельно)
        val label: String, // каноническое имя, то что показываем/сохраняем
        val aliases: Set<String>, // синонимы/опечатки/вариации
    )

    private val OPTIONS: List<Option> = listOf(
        Option("aRPG", "Action/RPG", setOf("Action/RPG", "Action RPG", "ActionRPG", "diabloid")),
        Option("tRPG", "Tactic/RPG", setOf("Tactic RPG", "TacticRPG", "FireEmblemLike")),
        Option("jRPG", "JRPG", setOf("japan RPG", "Японщина")),
        Option("rpg", "RPG", setOf("RPG", "РПГ", "RGP")),
        Option("adv", "Adventure", setOf("Adventure", "Adventur", "Приключения")),
        Option("tct", "Tactic", setOf("Tactics", "Tact", "Тактика")),
        Option("plat", "Platformer", setOf("Платформер", "Mario", "Platform")),
        Option("tps", "TPS", setOf("Шутер от 3 лица", "tsp")),
        Option("fps", "FPS", setOf("Шутер от 1 лица", "fsp")),
        Option("fprg", "FPS/RPG", setOf("Борда", "FPS RPG")),
        Option("tpadv", "TPS/Adventure", setOf("TPS Adventure", "TPS - Adventure")),
        Option("nvl", "Novelle", setOf("Симулятор херни")),

        Option("OTHER", "Other", setOf("other", "другое", "прочее"))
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

}