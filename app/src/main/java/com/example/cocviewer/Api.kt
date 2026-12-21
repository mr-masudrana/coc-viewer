package com.example.cocviewer

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// RoyaleAPI proxy: whitelist IP 45.79.218.79 on your key at developer.clashofclans.com
const val API_BASE = "https://cocproxy.royaleapi.dev/v1"

class ApiError(val code: Int) : Exception("HTTP $code")

data class PlayerInfo(
    val name: String,
    val tag: String,
    val expLevel: Int,
    val townHall: Int,
    val warStars: Int,
    val bestTrophies: Int,
    val donations: Int,
    val received: Int,
    val clanName: String?,
    val clanTag: String?,
    val clanLevel: Int?,
    val role: String?
)

/** Token is kept in the app's private storage, never hard-coded. */
object TokenStore {
    /** True when a token was built into the APK (GitHub Secret). */
    val builtIn: Boolean get() = BuildConfig.COC_TOKEN.isNotEmpty()

    fun get(ctx: Context): String =
        if (builtIn) BuildConfig.COC_TOKEN
        else ctx.getSharedPreferences("api", Context.MODE_PRIVATE).getString("token", "") ?: ""

    fun set(ctx: Context, token: String) {
        if (builtIn) return
        ctx.getSharedPreferences("api", Context.MODE_PRIVATE).edit().putString("token", token.trim()).apply()
    }
}

data class Member(
    val name: String, val tag: String, val role: String,
    val townHall: Int, val expLevel: Int, val rank: Int,
    val donations: Int, val received: Int
)

data class ClanInfo(val name: String, val tag: String, val level: Int, val members: List<Member>)

data class WarMember(val name: String, val th: Int, val pos: Int, val attacks: List<Pair<Int, Double>>)

data class WarInfo(
    val state: String, val teamSize: Int, val attacksPer: Int,
    val timeEpoch: Long, // start time if preparation, otherwise end time
    val clanName: String, val clanStars: Int, val clanPct: Double,
    val oppName: String, val oppStars: Int, val oppPct: Double,
    val members: List<WarMember>
)

data class WarLogEntry(
    val result: String?, val endEpoch: Long, val teamSize: Int,
    val oppName: String, val clanStars: Int, val oppStars: Int
)

/** একটি হিরো/সৈন্য/স্পেল/ইকুইপমেন্টের লেভেল */
data class UnitRow(val kind: String, val name: String, val level: Int, val maxLevel: Int, val village: String)

data class PlayerFull(val info: PlayerInfo, val units: List<UnitRow>)

object CocApi {
    private suspend fun fetch(path: String, token: String): JSONObject = withContext(Dispatchers.IO) {
        val c = URL(API_BASE + path).openConnection() as HttpURLConnection
        try {
            c.setRequestProperty("Authorization", "Bearer ${token.trim()}")
            c.connectTimeout = 15000
            c.readTimeout = 15000
            if (c.responseCode != 200) throw ApiError(c.responseCode)
            JSONObject(c.inputStream.bufferedReader().readText())
        } finally {
            c.disconnect()
        }
    }

    private fun enc(tag: String): String =
        URLEncoder.encode(tag.trim().uppercase().let { if (it.startsWith("#")) it else "#$it" }, "UTF-8") // # -> %23

    private fun roleName(r: String): String = when (r) {
        "leader" -> "Leader"
        "coLeader" -> "Co-leader"
        "admin" -> "Elder"
        "member" -> "Member"
        else -> ""
    }

    /** প্লেয়ার + হিরো/ইকুইপমেন্ট/সৈন্য/স্পেল (লোকাল ক্যাশে সেভ করার জন্য) */
    suspend fun playerFull(tag: String, token: String): PlayerFull {
        val o = fetch("/players/" + enc(tag), token)
        val units = unitsOf(o, "heroes", "HERO") +
            unitsOf(o, "heroEquipment", "EQUIP") +
            unitsOf(o, "troops", "TROOP") +
            unitsOf(o, "spells", "SPELL")
        return PlayerFull(parsePlayer(o), units)
    }

    suspend fun player(tag: String, token: String): PlayerInfo = playerFull(tag, token).info

    private fun unitsOf(o: JSONObject, key: String, kind: String): List<UnitRow> {
        val arr = o.optJSONArray(key) ?: return emptyList()
        return (0 until arr.length()).map {
            val u = arr.getJSONObject(it)
            UnitRow(kind, u.getString("name"), u.optInt("level"), u.optInt("maxLevel"), u.optString("village", "home"))
        }
    }

    private fun parsePlayer(o: JSONObject): PlayerInfo {
        val clan = o.optJSONObject("clan")
        return PlayerInfo(
            name = o.getString("name"),
            tag = o.getString("tag"),
            expLevel = o.optInt("expLevel"),
            townHall = o.optInt("townHallLevel"),
            warStars = o.optInt("warStars"),
            bestTrophies = o.optInt("bestTrophies"),
            donations = o.optInt("donations"),
            received = o.optInt("donationsReceived"),
            clanName = clan?.optString("name"),
            clanTag = clan?.optString("tag"),
            clanLevel = clan?.optInt("clanLevel"),
            role = roleName(o.optString("role")).ifEmpty { null }
        )
    }

    suspend fun clan(tag: String, token: String): ClanInfo {
        val o = fetch("/clans/" + enc(tag), token)
        val arr = o.optJSONArray("memberList")
        val members = if (arr == null) emptyList() else (0 until arr.length()).map {
            val m = arr.getJSONObject(it)
            Member(
                name = m.getString("name"), tag = m.getString("tag"),
                role = roleName(m.optString("role")),
                townHall = m.optInt("townHallLevel"), expLevel = m.optInt("expLevel"),
                rank = m.optInt("clanRank"),
                donations = m.optInt("donations"), received = m.optInt("donationsReceived")
            )
        }
        return ClanInfo(o.getString("name"), o.getString("tag"), o.optInt("clanLevel"), members)
    }

    private fun parseTime(s: String): Long = try {
        SimpleDateFormat("yyyyMMdd'T'HHmmss.SSS'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }.parse(s)!!.time / 1000
    } catch (e: Exception) { 0L }

    /** null = not in a war. Throws ApiError(403) if the clan's war log is private. */
    suspend fun currentWar(tag: String, token: String): WarInfo? {
        val o = fetch("/clans/" + enc(tag) + "/currentwar", token)
        val state = o.optString("state", "notInWar")
        if (state == "notInWar") return null
        val c = o.getJSONObject("clan")
        val op = o.getJSONObject("opponent")
        val arr = c.optJSONArray("members")
        val members = if (arr == null) emptyList() else (0 until arr.length()).map {
            val m = arr.getJSONObject(it)
            val at = m.optJSONArray("attacks")
            val attacks = if (at == null) emptyList() else (0 until at.length()).map { j ->
                val a = at.getJSONObject(j)
                a.optInt("stars") to a.optDouble("destructionPercentage")
            }
            WarMember(m.getString("name"), m.optInt("townhallLevel"), m.optInt("mapPosition"), attacks)
        }
        return WarInfo(
            state, o.optInt("teamSize"), o.optInt("attacksPerMember", 2),
            parseTime(o.optString(if (state == "preparation") "startTime" else "endTime")),
            c.optString("name"), c.optInt("stars"), c.optDouble("destructionPercentage"),
            op.optString("name"), op.optInt("stars"), op.optDouble("destructionPercentage"),
            members
        )
    }

    suspend fun warLog(tag: String, token: String): List<WarLogEntry> {
        val o = fetch("/clans/" + enc(tag) + "/warlog?limit=10", token)
        val arr = o.optJSONArray("items") ?: return emptyList()
        return (0 until arr.length()).map {
            val e = arr.getJSONObject(it)
            WarLogEntry(
                e.optString("result").ifEmpty { null }, parseTime(e.optString("endTime")),
                e.optInt("teamSize"), e.getJSONObject("opponent").optString("name"),
                e.getJSONObject("clan").optInt("stars"), e.getJSONObject("opponent").optInt("stars")
            )
        }
    }
}
