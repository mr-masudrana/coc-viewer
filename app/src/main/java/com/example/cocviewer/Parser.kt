package com.example.cocviewer

import org.json.JSONObject

enum class Section(val title: String) {
    DEFENSE("🏰 ডিফেন্স"), BUILDING("🏠 অন্যান্য বিল্ডিং"), TRAP("💣 ট্র্যাপ"),
    HERO("👑 হিরো"), PET("🐾 পেট"), TROOP("⚔️ সৈন্য"),
    SPELL("🧪 স্পেল"), SIEGE("🚜 সিজ মেশিন");

    /** Title without the leading emoji. */
    val label: String get() = title.substringAfter(' ')
}

data class Item(val name: String, val level: Int, val count: Int, val timer: Long?, val section: Section)

data class ProgressRow(val name: String, val cap: Int, val levels: List<Pair<Int, Int>>) {
    private val total get() = cap * levels.sumOf { it.second }
    private val current get() = levels.sumOf { minOf(it.first, cap) * it.second }
    val left get() = total - current
    val percent get() = if (total == 0) 0f else current * 100f / total
    val spread get() = levels.joinToString(", ") { "${it.second}× L${it.first}" }
    fun levelsDone() = current
    fun levelsTotal() = total
}

data class SectionResult(
    val section: Section,
    val rows: List<ProgressRow>,
    val unknown: List<String>,
    val percent: Float
)

data class Upgrade(val name: String, val level: Int, val secondsLeft: Long, val finishEpoch: Long)

data class Report(
    val tag: String,
    val townHall: Int,
    val exportEpoch: Long,
    val sections: List<SectionResult>,
    val percent: Float,
    val levelsLeft: Int,
    val upgrades: List<Upgrade>
)

object VillageParser {
    fun parse(json: String): Report {
        val root = JSONObject(json.trim())
        val items = mutableListOf<Item>()

        fun read(key: String, pick: (String) -> Section) {
            val arr = root.optJSONArray(key) ?: return
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                if (o.has("types")) continue // crafted defense modules: skipped
                val id = o.getInt("data")
                val name = NAMES[id] ?: "Unknown ID $id"
                val timer = if (o.has("timer")) o.getLong("timer") else null
                items += Item(name, o.optInt("lvl"), o.optInt("cnt", 1), timer, pick(name))
            }
        }
        read("buildings") { if (it in DEFENSES) Section.DEFENSE else Section.BUILDING }
        read("traps") { Section.TRAP }
        read("heroes") { Section.HERO }
        read("pets") { Section.PET }
        read("units") { Section.TROOP }
        read("spells") { Section.SPELL }
        read("siege_machines") { Section.SIEGE }

        val ts = root.getLong("timestamp")
        val th = items.firstOrNull { it.name == "Town Hall" }?.level ?: 0

        var allDone = 0
        var allTotal = 0
        val sections = Section.values().mapNotNull { sec ->
            val list = items.filter { it.section == sec && it.name != "Town Hall" }
            if (list.isEmpty()) return@mapNotNull null
            val grouped = list.groupBy { it.name }
            val rows = grouped.filter { CAPS.containsKey(it.key) }
                .map { (n, l) -> ProgressRow(n, CAPS.getValue(n), l.map { it.level to it.count }) }
                .sortedByDescending { it.left }
            val unknown = grouped.filter { !CAPS.containsKey(it.key) }
                .map { (n, l) -> n + " (" + l.joinToString { "${it.count}× L${it.level}" } + ")" }
            val done = rows.sumOf { it.levelsDone() }
            val total = rows.sumOf { it.levelsTotal() }
            allDone += done
            allTotal += total
            SectionResult(sec, rows, unknown, if (total == 0) 0f else done * 100f / total)
        }

        val upgrades = items.filter { it.timer != null }
            .map { Upgrade(it.name, it.level, it.timer!!, ts + it.timer) }
            .sortedBy { it.secondsLeft }

        return Report(
            root.optString("tag"), th, ts, sections,
            if (allTotal == 0) 0f else allDone * 100f / allTotal,
            allTotal - allDone, upgrades
        )
    }
}
