package com.example.cocviewer

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("village", Context.MODE_PRIVATE)

    /** 0 = auto (own Town Hall), else the Town Hall whose max levels to compare with. */
    var capSetting by mutableStateOf(prefs.getInt("capTh", 0))
    /** Count walls in the percentages? Off by default: hundreds of walls would drown out everything else. */
    var wallsSetting by mutableStateOf(prefs.getBoolean("walls", false))
    var report by mutableStateOf<Report?>(null)
    /** One point per import: how far the village was at that time (for the history chart). */
    var history by mutableStateOf<List<HistPoint>>(emptyList())
    var player by mutableStateOf<PlayerInfo?>(null)
    var clan by mutableStateOf<ClanInfo?>(null)
    var war by mutableStateOf<WarInfo?>(null)
    var warLog by mutableStateOf<List<WarLogEntry>>(emptyList())
    var warLoaded by mutableStateOf(false)
    var token by mutableStateOf(TokenStore.get(app))
    /** Number of network requests running right now (a counter, so one finishing does not hide the others). */
    private var pending by mutableIntStateOf(0)
    val busy: Boolean get() = pending > 0
    var toast by mutableStateOf<String?>(null)

    init {
        // Open with the last imported village. Parsing runs off the main thread so start-up never blocks.
        viewModelScope.launch {
            val r = withContext(Dispatchers.Default) {
                prefs.getString("json", null)?.let {
                    try { VillageParser.parse(it, capSetting, wallsSetting) } catch (e: Exception) { null }
                }
            }
            if (r != null && report == null) {
                report = r
                history = withContext(Dispatchers.Default) { HistoryStore.add(prefs, r) }
                if (token.isNotBlank()) refreshPlayer()
            }
        }
    }

    /** Parses the saved village again (after a settings change) without blocking the UI. */
    private fun reparse() {
        val json = prefs.getString("json", null) ?: return
        viewModelScope.launch {
            val r = withContext(Dispatchers.Default) {
                try { VillageParser.parse(json, capSetting, wallsSetting) } catch (e: Exception) { null }
            } ?: return@launch
            report = r
            history = withContext(Dispatchers.Default) { HistoryStore.add(prefs, r) }
        }
    }

    private fun errText(e: Exception): String =
        if (e is ApiError) when (e.code) {
            403 -> "403: টোকেন ভুল, অথবা Key-তে IP 45.79.218.79 দেওয়া হয়নি"
            404 -> "ট্যাগ পাওয়া যায়নি"
            429 -> "অনেক রিকোয়েস্ট, একটু পরে চেষ্টা করুন"
            else -> "API এরর ${e.code}"
        } else "ইন্টারনেট সংযোগে সমস্যা"

    fun importFrom(text: String, fromFile: Boolean = false) {
        val r = try {
            VillageParser.parse(text, capSetting, wallsSetting)
        } catch (e: Exception) {
            toast = if (fromFile) "ফাইলে সঠিক ভিলেজ JSON নেই। গেম থেকে Export করা ফাইল বেছে নিন।"
                    else "ক্লিপবোর্ডে সঠিক ভিলেজ JSON নেই। গেম থেকে Export করে Copy করুন।"
            return
        }
        if (r.tag != report?.tag) {
            player = null; clan = null; war = null; warLog = emptyList(); warLoaded = false
        }
        report = r
        prefs.edit().putString("json", text).apply()
        history = HistoryStore.add(prefs, r)
        val n = Notifier.schedule(app, r.upgrades)
        toast = "✔ ইমপোর্ট সফল · 🔔 ${n}টি রিমাইন্ডার সেট হয়েছে"
        refreshPlayer()
    }

    /** Import from a .json file picked with the system file picker (no storage permission needed). */
    fun importFromUri(uri: Uri) {
        viewModelScope.launch {
            val text = try {
                withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
            } catch (e: Exception) {
                null
            }
            when {
                text == null -> toast = "ফাইলটি পড়া যায়নি"
                text.length > 5_000_000 -> toast = "ফাইলটি অনেক বড়, এটি ভিলেজ JSON নয়"
                else -> importFrom(text, fromFile = true)
            }
        }
    }

    fun setCapTh(v: Int) {
        capSetting = v
        prefs.edit().putInt("capTh", v).apply()
        reparse()
    }

    fun setWalls(v: Boolean) {
        wallsSetting = v
        prefs.edit().putBoolean("walls", v).apply()
        reparse()
    }

    fun refreshPlayer() {
        val tag = report?.tag ?: return
        if (token.isBlank()) return
        viewModelScope.launch {
            pending++
            try { player = CocApi.player(tag, token) } catch (e: Exception) { toast = errText(e) } finally { pending-- }
        }
    }

    fun loadClan() {
        val ct = player?.clanTag ?: return
        viewModelScope.launch {
            pending++
            try { clan = CocApi.clan(ct, token) } catch (e: Exception) { toast = errText(e) } finally { pending-- }
        }
    }

    fun loadWar() {
        val ct = player?.clanTag ?: return
        viewModelScope.launch {
            pending++
            try {
                war = CocApi.currentWar(ct, token)
                warLog = try { CocApi.warLog(ct, token) } catch (e: ApiError) { emptyList() }
                warLoaded = true
            } catch (e: ApiError) {
                toast = if (e.code == 403) "ক্ল্যানের ওয়ার লগ প্রাইভেট, তাই ওয়ার দেখা যাচ্ছে না" else errText(e)
            } catch (e: Exception) {
                toast = errText(e)
            } finally {
                pending--
            }
        }
    }

    fun saveToken(t: String) {
        token = t.trim()
        TokenStore.set(app, token)
        toast = "✔ টোকেন সেভ হয়েছে"
        refreshPlayer()
    }

    fun testNotification() {
        Notifier.test(app)
        toast = "১০ সেকেন্ড পরে টেস্ট নোটিফিকেশন আসবে"
    }
}
