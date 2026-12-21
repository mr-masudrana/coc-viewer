package com.example.cocviewer

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val tag: String,
    val name: String,
    val expLevel: Int,
    val townHall: Int,
    val warStars: Int,
    val bestTrophies: Int,
    val donations: Int,
    val received: Int,
    val clanName: String?,
    val clanTag: String?,
    val clanLevel: Int?,
    val role: String?,
    val updatedAt: Long
)

@Entity(
    tableName = "unit",
    primaryKeys = ["playerTag", "kind", "name"],
    indices = [Index("playerTag")]
)
data class UnitEntity(
    val playerTag: String,
    val kind: String,
    val name: String,
    val level: Int,
    val maxLevel: Int,
    val village: String
)

/** ম্যানুয়ালি সেট করা ডিফেন্স/ওয়াল/ট্র্যাপ: একটি নাম + একটি লেভেল + কয়টি */
@Entity(
    tableName = "manual",
    primaryKeys = ["playerTag", "name", "level"],
    indices = [Index("playerTag")]
)
data class ManualEntity(
    val playerTag: String,
    val name: String,
    val level: Int,
    val count: Int
)

@Dao
interface PlayerDao {
    @Upsert
    suspend fun upsertPlayer(p: PlayerEntity)

    @Query("SELECT * FROM player WHERE tag = :tag LIMIT 1")
    suspend fun player(tag: String): PlayerEntity?

    @Query("SELECT tag FROM player ORDER BY updatedAt DESC LIMIT 1")
    suspend fun latestTag(): String?

    @Query("SELECT * FROM unit WHERE playerTag = :tag")
    suspend fun units(tag: String): List<UnitEntity>

    @Query("DELETE FROM unit WHERE playerTag = :tag")
    suspend fun deleteUnits(tag: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(list: List<UnitEntity>)

    @Query("SELECT * FROM manual WHERE playerTag = :tag")
    suspend fun manual(tag: String): List<ManualEntity>

    @Query("DELETE FROM manual WHERE playerTag = :tag")
    suspend fun deleteManual(tag: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManual(list: List<ManualEntity>)
}

/** ভার্সন ১ থেকে ২: শুধু নতুন টেবিল যোগ হয়, আগের ডেটা অক্ষত থাকে */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `manual` (" +
                "`playerTag` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                "`level` INTEGER NOT NULL, `count` INTEGER NOT NULL, " +
                "PRIMARY KEY(`playerTag`, `name`, `level`))"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_manual_playerTag` ON `manual` (`playerTag`)")
    }
}

@Database(
    entities = [PlayerEntity::class, UnitEntity::class, ManualEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {
    abstract fun playerDao(): PlayerDao

    companion object {
        @Volatile private var instance: AppDb? = null

        fun get(ctx: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "coc_village.db")
                .addMigrations(MIGRATION_1_2)
                .build()
                .also { instance = it }
        }
    }
}
