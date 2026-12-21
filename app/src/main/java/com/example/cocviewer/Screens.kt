package com.example.cocviewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val listPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
private val gap = Arrangement.spacedBy(10.dp)
private val Gold = Color(0xFFF5B301)
private val Silver = Color(0xFFB0BEC5)
private val Bronze = Color(0xFFCD7F32)

// ------------------------------------------------------------------ HOME
@Composable
fun HomeScreen(vm: MainViewModel, onImport: () -> Unit, onImportFile: () -> Unit, onOpenSettings: () -> Unit) {
    val r = vm.report
    val now by rememberNowSeconds()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = gap) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    ScreenTitle(Icons.Rounded.Home, "CoC Viewer", "আপনার ভিলেজের অগ্রগতি এক নজরে")
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, "সেটিংস", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (r == null) {
            item {
                Entrance(0) {
                    EmptyState(
                        Icons.Rounded.ContentPaste, "এখনো কোনো ডাটা নেই",
                        "গেমে Settings → More Settings → \"Export village data in JSON format\" চেপে Copy করুন। এরপর পেস্ট করুন, অথবা JSON ফাইল সেভ করে ফাইল থেকে খুলুন।"
                    )
                }
            }
            item { Entrance(1) { ImportButtons(onImport, onImportFile) } }
        } else {
            val p = vm.player
            item {
                Entrance(0) {
                    HeroCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProgressRing(r.percent)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Avatar("Town Hall", level = r.townHall, size = 52.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(p?.name ?: r.tag, style = MaterialTheme.typography.titleLarge)
                                        Text(r.tag, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Pill("TH${r.townHall}")
                                    p?.let { Pill("XP ${it.expLevel}", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface) }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("TH${r.capTh} সীমা অনুযায়ী বাকি ${r.levelsLeft} লেভেল", style = MaterialTheme.typography.bodySmall)
                                if (p?.clanName != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Shield, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.width(4.dp))
                                        Text("${p.clanName}${p.role?.let { " · $it" } ?: ""}", style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Entrance(1) { ImportButtons(onImport, onImportFile) }
            }
            item { Entrance(2) { FreeStatusCard(r, now) } }
            item { Entrance(3) { NextThCard(r) } }
            item { Entrance(4) { ProgressHistoryCard(vm.history, r.capTh, r.includeWalls) } }
            if (p != null) {
                item {
                    Entrance(2) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile(Icons.Rounded.Star, "War Stars", p.warStars, Modifier.weight(1f))
                                StatTile(Icons.Rounded.EmojiEvents, "Best Trophies", p.bestTrophies, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile(Icons.Rounded.Redeem, "দান করেছেন", p.donations, Modifier.weight(1f))
                                StatTile(Icons.Rounded.MoveToInbox, "পেয়েছেন", p.received, Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else if (vm.token.isBlank()) {
                item {
                    Text("নাম, ক্ল্যান ও ওয়ার দেখতে সেটিংস ট্যাবে API টোকেন দিন।",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            r.bb?.let { b ->
                item {
                    Entrance(3) {
                        AppCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                IconLabel(Icons.Rounded.Build, "বিল্ডার বেস · BH${b.builderHall}")
                                Text("${"%.0f".format(b.percent)}%", style = MaterialTheme.typography.titleLarge)
                            }
                            Spacer(Modifier.height(10.dp))
                            AnimatedBar(b.percent, height = 10.dp)
                            Spacer(Modifier.height(6.dp))
                            Text("BH${b.builderHall} সীমা অনুযায়ী বাকি ${b.levelsLeft} লেভেল", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            val weak = r.sections.filter { it.percent < 100f }.sortedBy { it.percent }.take(3)
            if (weak.isNotEmpty()) {
                item {
                    Entrance(3) {
                        AppCard {
                            IconLabel(Icons.Rounded.TrackChanges, "অগ্রাধিকার: সবচেয়ে পিছিয়ে")
                            weak.forEach { s ->
                                Spacer(Modifier.height(14.dp))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(sectionIcon(s.section), null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.section.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    Text("${"%.0f".format(s.percent)}%", style = MaterialTheme.typography.titleSmall)
                                }
                                Spacer(Modifier.height(6.dp))
                                AnimatedBar(s.percent)
                            }
                        }
                    }
                }
            }
            r.upgrades.firstOrNull()?.let { u ->
                item {
                    Entrance(4) {
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PulseDot()
                                Spacer(Modifier.width(8.dp))
                                Text("পরের আপগ্রেড শেষ হবে", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Avatar(u.name, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("${u.name.removeSuffix(" (BB)")} → L${u.level + 1}", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                Pill(leftText(u.finishEpoch, now))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportButtons(onImport: () -> Unit, onImportFile: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onImport, Modifier.weight(1f).height(52.dp), shape = MaterialTheme.shapes.medium) {
            Icon(Icons.Rounded.ContentPaste, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("পেস্ট ইমপোর্ট")
        }
        OutlinedButton(onClick = onImportFile, Modifier.weight(1f).height(52.dp), shape = MaterialTheme.shapes.medium) {
            Icon(Icons.Rounded.FolderOpen, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("ফাইল খুলুন")
        }
    }
}

// -------------------------------------------------------------- PROGRESS
/** Category chips + summary + item rows. Shared by the Progress and Builder Base screens. */
private fun LazyListScope.sectionContent(sections: List<SectionResult>, idx: Int, bb: Boolean = false, onSelect: (Int) -> Unit) {
    val s = sections[idx]
    item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sections.size) { i ->
                val sec = sections[i].section
                CocChip(
                    selected = i == idx, onClick = { onSelect(i) },
                    leadingIcon = { Icon(sectionIcon(sec), null, Modifier.size(18.dp)) },
                    label = { Text(sec.label) }
                )
            }
        }
    }
    item {
        AppCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconLabel(sectionIcon(s.section), s.section.label)
                Text("${"%.1f".format(s.percent)}%", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(10.dp))
            AnimatedBar(s.percent, height = 10.dp)
        }
    }
    items(s.rows.size) { i ->
        val row = s.rows[i]
        Entrance(i) {
            AppCard(padding = 14.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Avatar(row.name, bb = bb, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(row.name, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    if (row.left == 0) {
                        Surface(color = OkGreen.copy(alpha = 0.18f), shape = androidx.compose.foundation.shape.RoundedCornerShape(50)) {
                            Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, null, Modifier.size(14.dp), tint = OkGreen)
                                Spacer(Modifier.width(4.dp))
                                Text("MAX", style = MaterialTheme.typography.labelMedium, color = OkGreen)
                            }
                        }
                    } else {
                        Text("${row.left} বাকি", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                AnimatedBar(row.percent)
                Spacer(Modifier.height(6.dp))
                Text("${row.spread} · সর্বোচ্চ ${row.cap}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (s.unknown.isNotEmpty()) {
        item {
            Text("সীমা জানা নেই (হিসাবের বাইরে): " + s.unknown.joinToString(", "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ProgressScreen(vm: MainViewModel) {
    val r = vm.report
    var sel by rememberSaveable { mutableIntStateOf(0) }
    if (r == null || r.sections.isEmpty()) {
        Column(Modifier.padding(16.dp)) {
            ScreenTitle(Icons.Rounded.BarChart, "অগ্রগতি", "সর্বোচ্চ লেভেলের তুলনায়")
            Spacer(Modifier.height(12.dp))
            EmptyState(Icons.Rounded.BarChart, "ডাটা নেই", "আগে হোম ট্যাব থেকে ভিলেজ ইমপোর্ট করুন।")
        }
        return
    }
    val idx = sel.coerceIn(0, r.sections.lastIndex)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = gap) {
        item { ScreenTitle(Icons.Rounded.BarChart, "অগ্রগতি", "TH${r.capTh} সর্বোচ্চ লেভেলের তুলনায়") }
        sectionContent(r.sections, idx) { sel = it }
    }
}

// --------------------------------------------------------- BUILDER BASE
@Composable
fun BuilderBaseScreen(vm: MainViewModel) {
    val r = vm.report
    val bb = r?.bb
    var sel by rememberSaveable { mutableIntStateOf(0) }
    val now by rememberNowSeconds()
    if (r == null || bb == null || bb.sections.isEmpty()) {
        Column(Modifier.padding(16.dp)) {
            ScreenTitle(Icons.Rounded.Build, "বিল্ডার বেস", "সর্বোচ্চ লেভেলের তুলনায়")
            Spacer(Modifier.height(12.dp))
            EmptyState(
                Icons.Rounded.Build, "বিল্ডার বেসের ডাটা নেই",
                if (r == null) "আগে হোম ট্যাব থেকে ভিলেজ ইমপোর্ট করুন।" else "এই এক্সপোর্টে বিল্ডার বেসের তথ্য পাওয়া যায়নি।"
            )
        }
        return
    }
    val idx = sel.coerceIn(0, bb.sections.lastIndex)
    val running = r.upgrades.filter { it.name.endsWith(" (BB)") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = gap) {
        item { ScreenTitle(Icons.Rounded.Build, "বিল্ডার বেস", "BH${bb.builderHall} সর্বোচ্চ লেভেলের তুলনায়") }
        item {
            Entrance(0) {
                HeroCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(bb.percent)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Avatar("Builder Hall", bb = true, level = bb.builderHall, size = 52.dp)
                                Spacer(Modifier.width(10.dp))
                                Pill("BH${bb.builderHall}")
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("বাকি ${bb.levelsLeft} লেভেল", style = MaterialTheme.typography.titleMedium)
                            Text("BH${bb.builderHall} সীমা অনুযায়ী", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        if (running.isNotEmpty()) {
            item {
                Entrance(1) {
                    AppCard {
                        IconLabel(Icons.Rounded.HourglassBottom, "চলমান আপগ্রেড")
                        running.forEach { u ->
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                PulseDot()
                                Spacer(Modifier.width(10.dp))
                                Avatar(u.name, bb = true, size = 32.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("${u.name.removeSuffix(" (BB)")} → L${u.level + 1}", Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium)
                                Pill(leftText(u.finishEpoch, now))
                            }
                        }
                    }
                }
            }
        }
        sectionContent(bb.sections, idx, bb = true) { sel = it }
    }
}

// -------------------------------------------------------------- UPGRADES
@Composable
fun UpgradesScreen(vm: MainViewModel) {
    val r = vm.report
    val now by rememberNowSeconds()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = gap) {
        item { ScreenTitle(Icons.Rounded.HourglassBottom, "আপগ্রেড", "শেষ হওয়ার আগে নোটিফিকেশন আসবে") }
        if (r == null) {
            item { EmptyState(Icons.Rounded.HourglassBottom, "ডাটা নেই", "আগে হোম ট্যাব থেকে ভিলেজ ইমপোর্ট করুন।") }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CocChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("চলমান") })
                    CocChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("অগ্রাধিকার তালিকা") })
                }
            }
            if (tab == 1) {
                priorityItems(r, now, mode) { mode = it }
            } else if (r.upgrades.isEmpty()) {
                item { EmptyState(Icons.Rounded.Bedtime, "কোনো আপগ্রেড চলছে না", "বিল্ডার ও ল্যাব ব্যস্ত রাখুন!") }
            } else {
                item {
                    Text("এক্সপোর্টের সময়: ${fmtDate(r.exportEpoch)}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(r.upgrades.size) { i ->
                    val u = r.upgrades[i]
                    val done = u.finishEpoch <= now
                    Entrance(i) {
                        AppCard(padding = 14.dp) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                if (done) Icon(Icons.Rounded.CheckCircle, null, Modifier.size(18.dp), tint = OkGreen) else PulseDot()
                                Spacer(Modifier.width(10.dp))
                                Avatar(u.name, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(u.name, style = MaterialTheme.typography.titleSmall)
                                    Text("L${u.level} → L${u.level + 1}", style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (done) Pill("শেষ", OkGreen.copy(alpha = 0.18f), OkGreen) else Pill(leftText(u.finishEpoch, now))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Schedule, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Text(fmtDate(u.finishEpoch), style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ CLAN
@Composable
fun ClanScreen(vm: MainViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val ct = vm.player?.clanTag
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)) {
            ScreenTitle(Icons.Rounded.Shield, "ক্ল্যান", vm.player?.clanName ?: "মেম্বার ও ওয়ার ট্র্যাকিং")
        }
        if (ct == null) {
            Column(Modifier.padding(16.dp)) {
                EmptyState(
                    Icons.Rounded.Shield, "ক্ল্যানের তথ্য নেই",
                    if (vm.token.isBlank()) "সেটিংসে API টোকেন দিয়ে ভিলেজ ইমপোর্ট করুন." else "প্রোফাইল লোড হয়নি, অথবা আপনি কোনো ক্ল্যানে নেই।",
                    if (vm.token.isNotBlank() && vm.report != null) "প্রোফাইল রিফ্রেশ" else null,
                    { vm.refreshPlayer() }
                )
            }
        } else {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("মেম্বার") },
                    icon = { Icon(Icons.Rounded.Groups, null, Modifier.size(20.dp)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("ওয়ার") },
                    icon = { Icon(Icons.Rounded.Bolt, null, Modifier.size(20.dp)) })
            }
            if (tab == 0) MembersTab(vm) else WarTab(vm)
        }
    }
}

@Composable
private fun MembersTab(vm: MainViewModel) {
    var sort by rememberSaveable { mutableStateOf("rank") }
    val c = vm.clan
    if (c == null) {
        Column(Modifier.padding(16.dp)) {
            EmptyState(Icons.Rounded.Groups, "মেম্বারদের তালিকা", "ক্ল্যানের সবার রোল, TH ও দান দেখুন।", "মেম্বার লোড করুন") { vm.loadClan() }
        }
        return
    }
    val sorted = when (sort) {
        "donations" -> c.members.sortedByDescending { it.donations }
        "th" -> c.members.sortedByDescending { it.townHall }
        "xp" -> c.members.sortedByDescending { it.expLevel }
        else -> c.members.sortedBy { it.rank }
    }
    val myTag = vm.player?.tag
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            AppCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(c.name, style = MaterialTheme.typography.titleMedium)
                        Text("Level ${c.level} · ${c.members.size} জন", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    RefreshButton(vm.busy) { vm.loadClan() }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val opts = listOf("rank" to "র‍্যাঙ্ক", "donations" to "দান", "th" to "TH", "xp" to "XP")
                    items(opts.size) { i ->
                        CocChip(selected = sort == opts[i].first, onClick = { sort = opts[i].first }, label = { Text(opts[i].second) })
                    }
                }
            }
        }
        items(sorted.size) { i ->
            val m = sorted[i]
            val me = m.tag == myTag
            Entrance(i) {
                ListRowSurface(highlight = me) {
                    val medal = when (i) { 0 -> Gold; 1 -> Silver; 2 -> Bronze; else -> null }
                    Box(
                        Modifier.size(32.dp).clip(CircleShape)
                            .background(medal?.copy(alpha = 0.25f) ?: MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (medal != null) Icon(Icons.Rounded.EmojiEvents, null, Modifier.size(18.dp), tint = medal)
                        else Text("${i + 1}", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        BoldText(m.name + if (me) " (আপনি)" else "")
                        Text("${m.role} · XP ${m.expLevel}", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Pill("TH${m.townHall}")
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Redeem, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(" ${m.donations}  ", style = MaterialTheme.typography.bodySmall)
                            Icon(Icons.Rounded.MoveToInbox, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(" ${m.received}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarTab(vm: MainViewModel) {
    if (!vm.warLoaded) {
        Column(Modifier.padding(16.dp)) {
            EmptyState(Icons.Rounded.Bolt, "ক্ল্যান ওয়ার", "চলমান ওয়ার, কার আক্রমণ বাকি এবং সাম্প্রতিক ফলাফল দেখুন।", "ওয়ার লোড করুন") { vm.loadWar() }
        }
        return
    }
    val w = vm.war
    val now by rememberNowSeconds()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                RefreshButton(vm.busy) { vm.loadWar() }
            }
        }
        if (w == null) {
            item { EmptyState(Icons.Rounded.Bedtime, "এখন কোনো ওয়ার চলছে না", "নতুন ওয়ার শুরু হলে রিফ্রেশ করুন।") }
        } else {
            val label = when (w.state) {
                "preparation" -> "প্রস্তুতি চলছে"
                "inWar" -> "ওয়ার চলছে"
                "warEnded" -> "ওয়ার শেষ"
                else -> w.state
            }
            item {
                Entrance(0) {
                    AppCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (w.state == "inWar") { PulseDot(); Spacer(Modifier.width(8.dp)) }
                                Pill(label)
                            }
                            if (w.timeEpoch > now) {
                                Text((if (w.state == "preparation") "শুরু হতে " else "শেষ হতে ") + fmtLeft(w.timeEpoch - now),
                                    style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(w.clanName, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, Modifier.size(22.dp), tint = Gold)
                                    Text(" ${w.clanStars}", fontSize = 28.sp, style = MaterialTheme.typography.titleLarge)
                                }
                                Text("${"%.1f".format(w.clanPct)}%", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("VS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(w.oppName, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, Modifier.size(22.dp), tint = Gold)
                                    Text(" ${w.oppStars}", fontSize = 28.sp, style = MaterialTheme.typography.titleLarge)
                                }
                                Text("${"%.1f".format(w.oppPct)}%", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            val pending = w.members.filter { it.attacks.size < w.attacksPer }.sortedBy { it.pos }
            if (w.state == "inWar" && pending.isNotEmpty()) {
                item {
                    Entrance(1) {
                        AppCard {
                            IconLabel(Icons.Rounded.Schedule, "আক্রমণ বাকি (${pending.size} জন)", MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            Text(pending.joinToString(" · ") { "#${it.pos} ${it.name} (${w.attacksPer - it.attacks.size})" },
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            val wm = w.members.sortedBy { it.pos }
            items(wm.size) { i ->
                val m = wm[i]
                Entrance(i) {
                    ListRowSurface {
                        Text("#${m.pos}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(34.dp))
                        Column(Modifier.weight(1f)) {
                            BoldText(m.name)
                            Text(
                                if (m.attacks.isEmpty()) "আক্রমণ করেনি" else m.attacks.joinToString(" · ") { "${it.first}★ ${it.second.toInt()}%" },
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Pill("TH${m.th}")
                    }
                }
            }
        }
        if (vm.warLog.isNotEmpty()) {
            item { Spacer(Modifier.height(4.dp)); IconLabel(Icons.Rounded.History, "সাম্প্রতিক ওয়ার") }
            items(vm.warLog.size) { i ->
                val e = vm.warLog[i]
                val (icon, tint) = when (e.result) {
                    "win" -> Icons.Rounded.CheckCircle to OkGreen
                    "lose" -> Icons.Rounded.Cancel to BadRed
                    else -> Icons.Rounded.RemoveCircle to MaterialTheme.colorScheme.onSurfaceVariant
                }
                Entrance(i) {
                    ListRowSurface {
                        Icon(icon, null, Modifier.size(22.dp), tint = tint)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            BoldText("vs ${e.oppName}")
                            Text(fmtDate(e.endEpoch), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${e.clanStars} - ${e.oppStars} ★", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------- SETTINGS
@Composable
fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    var t by remember { mutableStateOf(vm.token) }
    val ctx = LocalContext.current
    // Re-check the exact-alarm permission every time the user comes back from the system settings.
    var exact by remember { mutableStateOf(Notifier.canExact(ctx)) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                val now = Notifier.canExact(ctx)
                if (now && !exact) Notifier.restore(ctx) // permission just granted: re-set alarms as exact ones
                exact = now
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = listPadding, verticalArrangement = gap) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "ফিরে যান")
                }
                ScreenTitle(Icons.Rounded.Settings, "সেটিংস", "টোকেন ও নোটিফিকেশন")
            }
        }
        item {
            Entrance(0) {
                AppCard {
                    IconLabel(Icons.Rounded.Key, "API টোকেন")
                    Spacer(Modifier.height(8.dp))
                    if (TokenStore.builtIn) {
                        Text("এই অ্যাপে টোকেন বিল্ট-ইন আছে, আলাদা করে দিতে হবে না।", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("developer.clashofclans.com থেকে Key বানান, Allowed IP: 45.79.218.79 (RoyaleAPI প্রক্সি)।",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = t, onValueChange = { t = it }, singleLine = true, label = { Text("টোকেন") },
                            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { vm.saveToken(t) }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small) { Text("সেভ করুন") }
                    }
                }
            }
        }
        item {
            Entrance(1) {
                AppCard {
                    IconLabel(Icons.Rounded.TrackChanges, "তুলনার Town Hall")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "কোন Town Hall-এর সর্বোচ্চ লেভেলের সাথে মেলানো হবে। অটো মানে আপনার নিজের TH" +
                            (vm.report?.let { " (TH${it.townHall})" } ?: "") + "।",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    val opts = listOf(0) + (MIN_TH..MAX_TH).toList()
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(opts.size) { i ->
                            val v = opts[i]
                            CocChip(
                                selected = vm.capSetting == v, onClick = { vm.setCapTh(v) },
                                label = { Text(if (v == 0) "অটো" else "TH$v") }
                            )
                        }
                    }
                }
            }
        }
        item {
            Entrance(1) {
                AppCard {
                    IconLabel(Icons.Rounded.Calculate, "দেয়াল হিসাবে ধরুন")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "দেয়ালের সংখ্যা শত শত, তাই চালু থাকলে মোট শতাংশ প্রায় পুরোটাই দেয়াল ঠিক করে দেয়। বন্ধ থাকলে দেয়াল তালিকায় দেখা যায়, কিন্তু শতাংশে ধরা হয় না।",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (vm.wallsSetting) "চালু" else "বন্ধ", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        Switch(checked = vm.wallsSetting, onCheckedChange = { vm.setWalls(it) })
                    }
                }
            }
        }
        item {
            Entrance(1) {
                AppCard {
                    IconLabel(Icons.Rounded.Notifications, "নোটিফিকেশন")
                    Spacer(Modifier.height(6.dp))
                    Text("প্রতিটি আপগ্রেডের ১ ঘণ্টা ও ১৫ মিনিট আগে এবং শেষ হলে জানানো হয়।", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    if (Build.VERSION.SDK_INT >= 31 && !exact) {
                        Text(
                            "সঠিক সময়ের অ্যালার্ম বন্ধ আছে, তাই রিমাইন্ডার কয়েক মিনিট দেরিতে আসতে পারে।",
                            style = MaterialTheme.typography.bodySmall, color = WarnAmber
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { Notifier.openExactAlarmSettings(ctx) }, shape = MaterialTheme.shapes.small) {
                            Text("সঠিক সময়ের অনুমতি দিন")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedButton(onClick = { vm.testNotification() }, shape = MaterialTheme.shapes.small) {
                        Icon(Icons.Rounded.Notifications, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("টেস্ট নোটিফিকেশন পাঠান")
                    }
                }
            }
        }
        item {
            Entrance(2) {
                AppCard {
                    IconLabel(Icons.Rounded.Info, "তথ্য")
                    Spacer(Modifier.height(6.dp))
                    Text("সর্বোচ্চ লেভেলের সীমা প্রতিটি Town Hall অনুযায়ী, একটি ফ্যান সাইট থেকে নেওয়া। এটি Supercell-এর অফিশিয়াল অ্যাপ নয়।",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
