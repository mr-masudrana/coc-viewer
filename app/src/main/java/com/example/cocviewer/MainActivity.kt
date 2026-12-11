package com.example.cocviewer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { App() }
            }
        }
    }
}

private fun fmtLeft(s: Long): String {
    val d = s / 86400; val h = s % 86400 / 3600; val m = s % 3600 / 60
    return if (d > 0) "${d}d ${h}h" else "${h}h ${m}m"
}

private fun fmtDate(epoch: Long): String =
    DateFormat.getDateTimeInstance().format(Date(epoch * 1000))

@Composable
fun App() {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var info by remember { mutableStateOf<String?>(null) }
    var report by remember { mutableStateOf<Report?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf(TokenStore.get(context)) }
    var player by remember { mutableStateOf<PlayerInfo?>(null) }
    var apiMsg by remember { mutableStateOf<String?>(null) }
    var clan by remember { mutableStateOf<ClanInfo?>(null) }
    var sortBy by remember { mutableStateOf("rank") }
    var war by remember { mutableStateOf<WarInfo?>(null) }
    var warLog by remember { mutableStateOf<List<WarLogEntry>>(emptyList()) }
    var warLoaded by remember { mutableStateOf(false) }

    fun loadWar(tag: String) {
        apiMsg = "ওয়ার তথ্য লোড হচ্ছে..."
        scope.launch {
            try {
                war = CocApi.currentWar(tag, token)
                warLog = try { CocApi.warLog(tag, token) } catch (e: ApiError) { emptyList() }
                warLoaded = true
                apiMsg = null
            } catch (e: ApiError) {
                apiMsg = if (e.code == 403) "ক্ল্যানের ওয়ার লগ প্রাইভেট, তাই ওয়ার দেখা যাচ্ছে না" else "ওয়ার API এরর ${e.code}"
            } catch (e: Exception) {
                apiMsg = "ইন্টারনেট সংযোগে সমস্যা"
            }
        }
    }

    fun loadClan(tag: String) {
        apiMsg = "ক্ল্যান লোড হচ্ছে..."
        scope.launch {
            try {
                clan = CocApi.clan(tag, token)
                apiMsg = null
            } catch (e: ApiError) {
                apiMsg = "ক্ল্যান API এরর ${e.code}"
            } catch (e: Exception) {
                apiMsg = "ইন্টারনেট সংযোগে সমস্যা"
            }
        }
    }

    fun load(tag: String) {
        if (token.isBlank()) { apiMsg = "নাম ও ক্ল্যান দেখতে API টোকেন দিন"; return }
        TokenStore.set(context, token)
        apiMsg = "লোড হচ্ছে..."
        scope.launch {
            try {
                player = CocApi.player(tag, token)
                apiMsg = null
            } catch (e: ApiError) {
                apiMsg = when (e.code) {
                    403 -> "403: টোকেন ভুল, অথবা Key-তে IP 45.79.218.79 দেওয়া হয়নি"
                    404 -> "প্লেয়ার ট্যাগ পাওয়া যায়নি"
                    429 -> "অনেক বেশি রিকোয়েস্ট, একটু পরে চেষ্টা করুন"
                    else -> "API এরর ${e.code}"
                }
            } catch (e: Exception) {
                apiMsg = "ইন্টারনেট সংযোগে সমস্যা"
            }
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(12.dp)) {
        Text("⚔️ CoC Village Viewer", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            try {
                val r = VillageParser.parse(clipboard.getText()?.text ?: "")
                report = r
                if (token.isNotBlank()) load(r.tag)
                info = "🔔 ${Notifier.schedule(context, r.upgrades)}টি রিমাইন্ডার সেট হয়েছে"
                error = null
            } catch (e: Exception) {
                error = "ক্লিপবোর্ডে সঠিক JSON নেই। গেম থেকে Export করে Copy করুন।"
            }
        }) { Text("ক্লিপবোর্ড থেকে ইমপোর্ট") }
        OutlinedButton(onClick = { Notifier.test(context); info = "১০ সেকেন্ড পরে টেস্ট নোটিফিকেশন আসবে" }) {
            Text("🔔 টেস্ট নোটিফিকেশন")
        }
        OutlinedTextField(
            value = token, onValueChange = { token = it }, singleLine = true,
            label = { Text("API টোকেন (শুধু এই ফোনে সেভ থাকবে)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        apiMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        info?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        report?.let { r ->
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Spacer(Modifier.height(8.dp))
                    Text("${player?.name ?: r.tag} · Town Hall ${r.townHall}", style = MaterialTheme.typography.titleMedium)
                    player?.let { p ->
                        Text("${p.tag} · XP ${p.expLevel} · War Stars ${p.warStars} · Best Trophies ${p.bestTrophies}")
                        Text("দান ${p.donations} · পেয়েছেন ${p.received}")
                        Text(if (p.clanName != null) "ক্ল্যান: ${p.clanName} (${p.clanTag}) · Lv ${p.clanLevel} · ${p.role ?: ""}" else "ক্ল্যানে নেই")
                    }
                    Text("TH17 অগ্রগতি: ${"%.1f".format(r.percent)}% · বাকি ${r.levelsLeft} লেভেল")
                    LinearProgressIndicator(progress = { r.percent / 100f }, modifier = Modifier.fillMaxWidth())
                    Text("এক্সপোর্ট: ${fmtDate(r.exportEpoch)}", style = MaterialTheme.typography.bodySmall)
                }
                item {
                    val ct = player?.clanTag
                    if (clan == null && ct != null) {
                        OutlinedButton(onClick = { loadClan(ct) }) { Text("👥 ক্ল্যান মেম্বার দেখুন") }
                    }
                }
                clan?.let { c ->
                    val sorted = when (sortBy) {
                        "donations" -> c.members.sortedByDescending { it.donations }
                        "th" -> c.members.sortedByDescending { it.townHall }
                        "xp" -> c.members.sortedByDescending { it.expLevel }
                        else -> c.members.sortedBy { it.rank }
                    }
                    item {
                        Text("👥 ${c.name} · Lv ${c.level} · ${c.members.size} জন", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("rank" to "র‍্যাঙ্ক", "donations" to "দান", "th" to "TH", "xp" to "XP").forEach { (k, label) ->
                                if (sortBy == k) Button(onClick = { sortBy = k }) { Text(label) }
                                else OutlinedButton(onClick = { sortBy = k }) { Text(label) }
                            }
                        }
                    }
                    items(sorted.size) { i ->
                        val m = sorted[i]
                        val me = m.tag == player?.tag
                        Text(
                            "${i + 1}. ${m.name}${if (me) " (আপনি)" else ""} · ${m.role} · TH${m.townHall} · XP ${m.expLevel} · দান ${m.donations}/${m.received}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (me) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                item {
                    val ct = player?.clanTag
                    if (ct != null) OutlinedButton(onClick = { loadWar(ct) }) { Text("⚔️ ক্ল্যান ওয়ার ট্র্যাক করুন") }
                }
                if (warLoaded) {
                    item {
                        val w = war
                        if (w == null) {
                            Text("এখন কোনো ওয়ার চলছে না")
                        } else {
                            val label = when (w.state) {
                                "preparation" -> "প্রস্তুতি চলছে"
                                "inWar" -> "ওয়ার চলছে"
                                "warEnded" -> "ওয়ার শেষ"
                                else -> w.state
                            }
                            Text("⚔️ ${w.clanName} vs ${w.oppName}", style = MaterialTheme.typography.titleMedium)
                            Text("$label · ${w.teamSize}v${w.teamSize}")
                            Text("⭐ ${w.clanStars} - ${w.oppStars} · ${"%.1f".format(w.clanPct)}% - ${"%.1f".format(w.oppPct)}%")
                            val left = w.timeEpoch - System.currentTimeMillis() / 1000
                            if (left > 0) Text((if (w.state == "preparation") "শুরু হতে: " else "শেষ হতে: ") + fmtLeft(left))
                            val pending = w.members.filter { it.attacks.size < w.attacksPer }.sortedBy { it.pos }
                            if (w.state == "inWar" && pending.isNotEmpty()) {
                                Text("⏳ আক্রমণ বাকি: " + pending.joinToString(", ") { "#${it.pos} ${it.name} (${w.attacksPer - it.attacks.size})" })
                            }
                        }
                    }
                    val wm = war?.members?.sortedBy { it.pos } ?: emptyList()
                    items(wm.size) { i ->
                        val m = wm[i]
                        Text(
                            "#${m.pos} ${m.name} TH${m.th}: " +
                                if (m.attacks.isEmpty()) "আক্রমণ করেনি" else m.attacks.joinToString { "⭐${it.first} ${it.second.toInt()}%" },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (warLog.isNotEmpty()) {
                        item { Text("📜 সাম্প্রতিক ওয়ার", style = MaterialTheme.typography.titleMedium) }
                        items(warLog.size) { i ->
                            val e = warLog[i]
                            val icon = when (e.result) { "win" -> "✅"; "lose" -> "❌"; "tie" -> "🤝"; else -> "•" }
                            Text("$icon vs ${e.oppName} · ⭐ ${e.clanStars}-${e.oppStars} · ${e.teamSize}v${e.teamSize} · ${fmtDate(e.endEpoch)}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item { Text("⏳ চলমান আপগ্রেড", style = MaterialTheme.typography.titleMedium) }
                items(r.upgrades.size) { i ->
                    val u = r.upgrades[i]
                    Text("${u.name}: L${u.level} → L${u.level + 1} · ${fmtLeft(u.secondsLeft)} (${fmtDate(u.finishEpoch)})")
                }
                r.sections.forEach { s ->
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("${s.section.title} · ${"%.1f".format(s.percent)}%", style = MaterialTheme.typography.titleMedium)
                    }
                    items(s.rows.size) { i ->
                        val row = s.rows[i]
                        Column {
                            Text("${row.name}: ${row.spread} / max ${row.cap}" +
                                if (row.left > 0) " (${row.left} বাকি)" else " ✔")
                            LinearProgressIndicator(progress = { row.percent / 100f }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (s.unknown.isNotEmpty()) {
                        item {
                            Text("সীমা জানা নেই: " + s.unknown.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
