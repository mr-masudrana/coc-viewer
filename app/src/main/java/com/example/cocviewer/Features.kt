package com.example.cocviewer

import android.content.SharedPreferences
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

// =========================================================== 1. Progress history
/** One saved import: when the export was made, and how far the village was at that moment. */
data class HistPoint(
    val epoch: Long, val percent: Float, val th: Int, val capTh: Int, val left: Int,
    /** Whether walls were counted in [percent]. Old saved points counted them. */
    val walls: Boolean = true
)

object HistoryStore {
    private const val MAX = 120

    /** Reads the saved root. Old format (one village: tag + pts) is converted to the per-village format. */
    private fun readTags(prefs: SharedPreferences): JSONObject {
        val raw = prefs.getString("history", null) ?: return JSONObject()
        return try {
            val root = JSONObject(raw)
            if (root.has("tags")) root.getJSONObject("tags")
            else if (root.has("pts")) JSONObject().put(root.optString("tag"), root.getJSONArray("pts"))
            else JSONObject()
        } catch (e: Exception) {
            JSONObject()
        }
    }

    fun load(prefs: SharedPreferences, tag: String): List<HistPoint> {
        val arr = readTags(prefs).optJSONArray(tag) ?: return emptyList()
        return try {
            (0 until arr.length()).map {
                val a = arr.getJSONArray(it)
                HistPoint(a.getLong(0), a.getDouble(1).toFloat(), a.getInt(2), a.getInt(3), a.getInt(4), a.optBoolean(5, true))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Adds this report to the history of its village (same export + same settings replaces the old point). */
    fun add(prefs: SharedPreferences, r: Report): List<HistPoint> {
        val list = load(prefs, r.tag)
            .filterNot { it.epoch == r.exportEpoch && it.capTh == r.capTh && it.walls == r.includeWalls }
            .plus(HistPoint(r.exportEpoch, r.percent, r.townHall, r.capTh, r.levelsLeft, r.includeWalls))
            .sortedBy { it.epoch }
            .takeLast(MAX)
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONArray().put(it.epoch).put(it.percent.toDouble()).put(it.th).put(it.capTh).put(it.left).put(it.walls))
        }
        val tags = readTags(prefs).put(r.tag, arr) // other villages keep their history
        prefs.edit().putString("history", JSONObject().put("tags", tags).toString()).apply()
        return list
    }
}

@Composable
fun ProgressHistoryCard(all: List<HistPoint>, capTh: Int, walls: Boolean) {
    // Only compare points measured the same way (same Town Hall limits, same wall setting).
    val pts = all.filter { it.capTh == capTh && it.walls == walls }
    AppCard {
        IconLabel(Icons.Rounded.ShowChart, "অগ্রগতির ইতিহাস")
        Spacer(Modifier.height(8.dp))
        if (pts.size < 2) {
            Text(
                "প্রতিবার ভিলেজ ইমপোর্ট করলে একটি পয়েন্ট জমা হয়। ২টি ইমপোর্টের পর এখানে চার্ট দেখা যাবে।",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@AppCard
        }
        val first = pts.first()
        val last = pts.last()
        val delta = last.percent - first.percent
        Text(
            "${"%.1f".format(first.percent)}% → ${"%.1f".format(last.percent)}%  (${if (delta >= 0) "+" else ""}${"%.1f".format(delta)}%)",
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            "${fmtDate(first.epoch)} থেকে · ${pts.size}টি ইমপোর্ট · বাকি লেভেল ${first.left} → ${last.left}",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        val line = MaterialTheme.colorScheme.primary
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val minP = pts.minOf { it.percent }
            val range = maxOf(pts.maxOf { it.percent } - minP, 1f)
            val w = size.width
            val h = size.height
            val path = Path()
            val dot = 4.dp.toPx()
            pts.forEachIndexed { i, p ->
                val x = w * i / (pts.size - 1)
                val y = h - ((p.percent - minP) / range) * h * 0.9f - h * 0.05f
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                drawCircle(line, dot, Offset(x, y))
            }
            drawPath(path, line, style = Stroke(width = 2.dp.toPx()))
        }
    }
}

// =========================================================== 2. Free builder / lab / pet house
@Composable
fun FreeStatusCard(r: Report, now: Long) {
    val running = r.upgrades.filter { it.finishEpoch > now }
    val busyBuilders = running.count { it.kind == UpKind.BUILDER }
    val freeBuilders = (r.builders - busyBuilders).coerceAtLeast(0)
    val labBusy = running.any { it.kind == UpKind.LAB }
    val petBusy = running.any { it.kind == UpKind.PET }
    val heroBusy = running.any { it.kind == UpKind.HERO }
    AppCard {
        IconLabel(Icons.Rounded.Construction, "এখন কারা ফ্রি")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (r.builders > 0) {
                StatusPill("বিল্ডার", "$freeBuilders/${r.builders} ফ্রি", freeBuilders > 0)
            }
            StatusPill("ল্যাব", if (labBusy) "ব্যস্ত" else "ফ্রি", !labBusy)
            if (r.hasPetHouse) StatusPill("পেট হাউস", if (petBusy) "ব্যস্ত" else "ফ্রি", !petBusy)
            StatusPill("হিরো", if (heroBusy) "ব্যস্ত" else "ফ্রি", !heroBusy)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "এক্সপোর্টের পর যেগুলোর সময় শেষ হয়েছে সেগুলো ফ্রি ধরা হয়েছে। এক্সপোর্টের পরে নতুন আপগ্রেড শুরু করে থাকলে আবার ইমপোর্ট করুন।",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RowScope.StatusPill(label: String, value: String, free: Boolean) {
    val bg = if (free) OkGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
    Surface(color = bg, shape = MaterialTheme.shapes.small, modifier = Modifier.weight(1f)) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, color = if (free) OkGreen else MaterialTheme.colorScheme.onSurface)
        }
    }
}

// =========================================================== 3. Next Town Hall comparison
@Composable
fun NextThCard(r: Report) {
    if (r.nextTh == 0) return
    val extra = r.nextLevelsLeft - r.levelsLeft
    AppCard {
        IconLabel(Icons.Rounded.TrendingUp, "TH${r.nextTh}-এ উঠলে কী বদলাবে")
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("TH${r.capTh} সীমায়", style = MaterialTheme.typography.bodyMedium)
            Text("${"%.1f".format(r.percent)}% · বাকি ${r.levelsLeft}", style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(6.dp))
        AnimatedBar(r.percent)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("TH${r.nextTh} সীমায়", style = MaterialTheme.typography.bodyMedium)
            Text("${"%.1f".format(r.nextPercent)}% · বাকি ${r.nextLevelsLeft}", style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(6.dp))
        AnimatedBar(r.nextPercent)
        Spacer(Modifier.height(8.dp))
        Text(
            if (extra > 0) "TH${r.nextTh}-এর নতুন সীমায় এই ভিলেজে আরও $extra লেভেল বাকি পড়বে (নতুন বিল্ডিং/সৈন্য বাদে)।"
            else "TH${r.nextTh}-এর সীমায় আপনার বর্তমান আইটেমগুলোর বাকি লেভেল বাড়ছে না।",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// =========================================================== 4. Upgrade priority list
private data class PriRow(val section: Section, val row: ProgressRow, val running: Boolean)

private val MODES = listOf("সবচেয়ে বেশি বাকি", "দ্রুত ম্যাক্স হবে", "হিরো ও ল্যাব আগে")

// Lab / hero first, then everything else
private val SECTION_ORDER = listOf(
    Section.HERO, Section.EQUIPMENT, Section.PET, Section.TROOP, Section.SPELL, Section.SIEGE, Section.GUARDIAN,
    Section.DEFENSE, Section.TRAP, Section.BUILDING
)

fun LazyListScope.priorityItems(r: Report, now: Long, mode: Int, onMode: (Int) -> Unit) {
    // Only upgrades that are still running right now (finished ones are not "running").
    val runningNames = r.upgrades.filter { it.finishEpoch > now }.map { it.name }.toSet()
    val all = r.sections.flatMap { s -> s.rows.filter { it.left > 0 }.map { PriRow(s.section, it, it.name in runningNames) } }
    val sorted = when (mode) {
        1 -> all.sortedBy { it.row.left }
        2 -> all.sortedWith(compareBy({ SECTION_ORDER.indexOf(it.section) }, { -it.row.left }))
        else -> all.sortedByDescending { it.row.left }
    }
    item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MODES.size) { i ->
                FilterChip(selected = i == mode, onClick = { onMode(i) }, label = { Text(MODES[i]) })
            }
        }
    }
    item {
        Text(
            "TH${r.capTh} সীমা অনুযায়ী ${all.size}টি আইটেমে লেভেল বাকি। খরচ ও সময়ের ডাটা নেই, তাই এটি শুধু বাকি লেভেলের ভিত্তিতে সাজানো।",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    if (sorted.isEmpty()) {
        item { EmptyState(Icons.Rounded.CheckCircle, "সবকিছু ম্যাক্স!", "TH${r.capTh} সীমায় আর কোনো লেভেল বাকি নেই।") }
        return
    }
    items(minOf(sorted.size, 40)) { i ->
        val p = sorted[i]
        AppCard(padding = 14.dp) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Avatar(p.row.name, size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.row.name, style = MaterialTheme.typography.titleSmall)
                    Text(p.section.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (p.running) {
                    Pill("চলছে", OkGreen.copy(alpha = 0.18f), OkGreen)
                    Spacer(Modifier.width(6.dp))
                }
                Pill("${p.row.left} বাকি")
            }
            Spacer(Modifier.height(8.dp))
            AnimatedBar(p.row.percent)
            Spacer(Modifier.height(6.dp))
            Text("${p.row.spread} · সর্বোচ্চ ${p.row.cap}", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (sorted.size > 40) {
        item {
            Text("প্রথম ৪০টি দেখানো হয়েছে।", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
