package com.example.cocviewer

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CachedPlayer(val info: PlayerInfo, val units: List<UnitRow>, val updatedAt: Long)

/** ম্যানুয়াল সেটআপের একটি সারি: নাম, লেভেল, সংখ্যা */
data class ManualRow(val name: String, val level: Int, val count: Int)

/** ট্যাগ সবসময় একই রূপে রাখার জন্য: #ABC123 */
fun normTag(raw: String): String {
    val t = raw.trim().uppercase()
    return if (t.startsWith("#")) t else "#$t"
}

class VillageRepository(private val db: AppDb) {
    private val dao = db.playerDao()

    /** ফোনে আগে থেকে সেভ করা ডেটা। না থাকলে null। */
    suspend fun cached(rawTag: String): CachedPlayer? = withContext(Dispatchers.IO) {
        val tag = normTag(rawTag)
        val p = dao.player(tag) ?: return@withContext null
        CachedPlayer(
            info = p.toInfo(),
            units = dao.units(tag).map { UnitRow(it.kind, it.name, it.level, it.maxLevel, it.village) },
            updatedAt = p.updatedAt
        )
    }

    suspend fun latestTag(): String? = withContext(Dispatchers.IO) { dao.latestTag() }

    /** API থেকে নতুন ডেটা এনে লোকালে সেভ করে। ব্যর্থ হলে exception ছোঁড়ে, পুরনো ডেটা অক্ষত থাকে। */
    suspend fun refresh(rawTag: String, token: String): CachedPlayer {
        val full = CocApi.playerFull(normTag(rawTag), token)
        val now = System.currentTimeMillis()
        val key = normTag(full.info.tag)
        withContext(Dispatchers.IO) {
            db.withTransaction {
                dao.upsertPlayer(full.info.toEntity(key, now))
                dao.deleteUnits(key)
                dao.insertUnits(full.units.map {
                    UnitEntity(key, it.kind, it.name, it.level, it.maxLevel, it.village)
                })
            }
        }
        return CachedPlayer(full.info, full.units, now)
    }

    suspend fun manual(rawTag: String): List<ManualRow> = withContext(Dispatchers.IO) {
        dao.manual(normTag(rawTag)).map { ManualRow(it.name, it.level, it.count) }
    }

    /** পুরনো সেটআপ মুছে নতুনটা লেখে, একটি ট্রানজেকশনে */
    suspend fun saveManual(rawTag: String, rows: List<ManualRow>) = withContext(Dispatchers.IO) {
        val tag = normTag(rawTag)
        db.withTransaction {
            dao.deleteManual(tag)
            dao.insertManual(rows.map { ManualEntity(tag, it.name, it.level, it.count) })
        }
    }
}

private fun PlayerEntity.toInfo() = PlayerInfo(
    name, tag, expLevel, townHall, warStars, bestTrophies,
    donations, received, clanName, clanTag, clanLevel, role
)

private fun PlayerInfo.toEntity(key: String, now: Long) = PlayerEntity(
    key, name, expLevel, townHall, warStars, bestTrophies,
    donations, received, clanName, clanTag, clanLevel, role, now
)
