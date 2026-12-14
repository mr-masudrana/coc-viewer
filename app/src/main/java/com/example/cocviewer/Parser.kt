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

data class BuilderBase(
    val builderHall: Int,
    val sections: List<SectionResult>,
    val percent: Float,
    val levelsLeft: Int
)

data class Report(
    val tag: String,
    val townHall: Int,
    val exportEpoch: Long,
    val sections: List<SectionResult>,
    val percent: Float,
    val levelsLeft: Int,
    val upgrades: List<Upgrade>,
    val bb: BuilderBase? = null,
    /** Town Hall whose max levels were used for the comparison. */
    val capTh: Int = 0
)

private class Built(val sections: List<SectionResult>, val done: Int, val total: Int) {
    val percent: Float get() = if (total == 0) 0f else done * 100f / total
}

object VillageParser {
    private fun read(
        root: JSONObject, key: String, names: Map<Int, String>,
        out: MutableList<Item>, pick: (String) -> Section
    ) {
        val arr = root.optJSONArray(key) ?: return
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.has("types")) continue // crafted defense modules: skipped
            val id = o.getInt("data")
            val name = names[id] ?: "Unknown ID $id"
            val timer = if (o.has("timer")) o.getLong("timer") else null
            out += Item(name, o.optInt("lvl"), o.optInt("cnt", 1), timer, pick(name))
        }
    }

    private fun build(items: List<Item>, capOf: (String) -> Int?, skip: Set<String>): Built {
        var allDone = 0
        var allTotal = 0
        val sections = Section.values().mapNotNull { sec ->
            val list = items.filter { it.section == sec && it.name !in skip }
            if (list.isEmpty()) return@mapNotNull null
            val grouped = list.groupBy { it.name }
            val rows = grouped.mapNotNull { (n, l) ->
                capOf(n)?.let { cap -> ProgressRow(n, cap, l.map { it.level to it.count }) }
            }.sortedByDescending { it.left }
            val unknown = grouped.filter { capOf(it.key) == null }
                .map { (n, l) -> n + " (" + l.joinToString { "${it.count}× L${it.level}" } + ")" }
            val done = rows.sumOf { it.levelsDone() }
            val total = rows.sumOf { it.levelsTotal() }
            allDone += done
            allTotal += total
            SectionResult(sec, rows, unknown, if (total == 0) 0f else done * 100f / total)
        }
        return Built(sections, allDone, allTotal)
    }

    /** [capSetting]: 0 = compare with the village's own Town Hall, else a Town Hall number (1..19). */
    fun parse(json: String, capSetting: Int = 0): Report {
        val root = JSONObject(json.trim())

        // ---- main village
        val names = NAMES
        val items = mutableListOf<Item>()
        read(root, "buildings", names, items) { if (it in DEFENSES) Section.DEFENSE else Section.BUILDING }
        read(root, "traps", names, items) { Section.TRAP }
        read(root, "heroes", names, items) { Section.HERO }
        read(root, "pets", names, items) { Section.PET }
        read(root, "units", names, items) { Section.TROOP }
        read(root, "spells", names, items) { Section.SPELL }
        read(root, "siege_machines", names, items) { Section.SIEGE }

        // ---- builder base
        val bbItems = mutableListOf<Item>()
        read(root, "buildings2", BB_NAMES, bbItems) { if (it in BB_DEFENSES) Section.DEFENSE else Section.BUILDING }
        read(root, "traps2", BB_NAMES, bbItems) { Section.TRAP }
        read(root, "heroes2", BB_NAMES, bbItems) { Section.HERO }
        read(root, "units2", BB_NAMES, bbItems) { Section.TROOP }

        val ts = root.getLong("timestamp")
        val th = items.firstOrNull { it.name == "Town Hall" }?.level ?: 0
        val capTh = effectiveCapTh(th, capSetting)
        val home = build(items, { capAt(it, capTh) }, setOf("Town Hall"))

        val bh = bbItems.firstOrNull { it.name == "Builder Hall" }?.level ?: 0
        val bb = if (bbItems.isEmpty()) null else {
            val bhCap = if (bh in 1..MAX_BH) bh else MAX_BH
            val b = build(bbItems, { bbCapAt(it, bhCap) }, setOf("Builder Hall"))
            BuilderBase(bh, b.sections, b.percent, b.total - b.done)
        }

        val upgrades = (items.filter { it.timer != null }.map { it to "" } +
            bbItems.filter { it.timer != null }.map { it to " (BB)" })
            .map { (item, suffix) -> Upgrade(item.name + suffix, item.level, item.timer!!, ts + item.timer) }
            .sortedBy { it.secondsLeft }

        return Report(
            root.optString("tag"), th, ts, home.sections, home.percent,
            home.total - home.done, upgrades, bb, capTh
        )
    }
}
