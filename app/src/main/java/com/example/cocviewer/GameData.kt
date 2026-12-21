package com.example.cocviewer

import android.content.Context
import android.content.res.AssetManager
import org.json.JSONObject

/** assets/data থেকে লেভেল-ক্যাপ, কাউন্ট আর ছবির পাথ। */
object GameData {
    private val homeCaps = HashMap<String, List<Pair<Int, Int>>>()
    private val bbCaps = HashMap<String, List<Pair<Int, Int>>>()
    private val homeCounts = HashMap<String, List<Pair<Int, Int>>>()
    private val bbCounts = HashMap<String, List<Pair<Int, Int>>>()
    private val equipCaps = HashMap<String, Map<String, List<Pair<Int, Int>>>>() // hero -> equipment -> steps
    private val images = HashMap<String, Map<String, String>>()                  // "home"/"bb" -> name -> path
    private var loaded = false

    @Synchronized
    fun init(ctx: Context) {
        if (loaded) return
        val a = ctx.assets

        listOf(
            "defences", "traps", "troops", "dark_troops", "super_troops", "squad_troops",
            "spells", "dark_spells", "heroes", "pets", "resources", "armies", "siege_machines", "guardians"
        ).forEach { readFlat(a, it, homeCaps) }

        listOf("bh_defences", "bh_traps", "bh_troops", "bh_heroes", "bh_resources", "bh_armies")
            .forEach { readFlat(a, it, bbCaps) }

        readFlat(a, "building_counts", homeCounts, nested = true)
        readFlat(a, "bh_building_counts", bbCounts, nested = true)

        // equipments.json: হিরো -> ইকুইপমেন্ট -> steps (চাবি হিরো লেভেল)
        val eq = readJson(a, "equipments")
        eq.keys().forEach { hero ->
            val h = eq.getJSONObject(hero)
            equipCaps[hero] = h.keys().asSequence().associateWith { steps(h.getJSONObject(it)) }
        }

        val idx = readJson(a, "image_index")
        for (sec in listOf("home", "bb")) {
            val o = idx.getJSONObject(sec)
            images[sec] = o.keys().asSequence().associateWith { o.getString(it) }
        }
        loaded = true
    }

    /** হোম ভিলেজে [level] = Town Hall; Builder Base-এ [bb] = true আর [level] = Builder Hall */
    fun maxLevel(name: String, level: Int, bb: Boolean = false): Int? =
        stepAt((if (bb) bbCaps else homeCaps)[name], level)

    /** TH অনুযায়ী কয়টি বানানো যায় */
    fun maxCount(name: String, level: Int, bb: Boolean = false): Int? =
        stepAt((if (bb) bbCounts else homeCounts)[name], level)

    /** হিরো লেভেল অনুযায়ী ইকুইপমেন্টের সর্বোচ্চ লেভেল */
    fun equipmentMax(hero: String, equip: String, heroLevel: Int): Int? =
        stepAt(equipCaps[hero]?.get(equip), heroLevel)

    /** ছবির পাথ। Town Hall / Builder Hall-এর জন্য level = হল লেভেল। */
    fun imagePath(name: String, level: Int = 0, bb: Boolean = false): String? {
        val raw = images[if (bb) "bb" else "home"]?.get(name) ?: return null
        return raw.replace("{th}", level.toString())
    }

    // ---- helpers ----
    private fun readJson(a: AssetManager, file: String): JSONObject =
        JSONObject(a.open("data/$file.json").bufferedReader().use { it.readText() })

    private fun steps(o: JSONObject): List<Pair<Int, Int>> =
        o.keys().asSequence().map { it.toInt() to o.getInt(it) }.sortedBy { it.first }.toList()

    private fun readFlat(
        a: AssetManager, file: String,
        into: MutableMap<String, List<Pair<Int, Int>>>,
        nested: Boolean = false
    ) {
        val o = readJson(a, file)
        if (nested) {
            // building_counts.json: group -> name -> steps
            o.keys().forEach { group ->
                val g = o.getJSONObject(group)
                g.keys().forEach { into[it] = steps(g.getJSONObject(it)) }
            }
        } else {
            o.keys().forEach { into[it] = steps(o.getJSONObject(it)) }
        }
    }

    /** সবচেয়ে কাছের চাবি ≤ level খুঁজে তার মান দেয়। আগের capAt-এর মতোই। */
    private fun stepAt(list: List<Pair<Int, Int>>?, level: Int): Int? {
        if (list == null) return null
        var v: Int? = null
        for ((k, cap) in list) if (k <= level) v = cap else break
        return v
    }
}
