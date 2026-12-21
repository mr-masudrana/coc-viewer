package com.example.cocviewer

// ---------------------------------------------------------------- Builder Base
// IDs from the community export mapping. BB_CAP_HISTORY pairs are (Builder Hall level, max level).

val BB_NAMES: Map<Int, String> = mapOf(
    // ---- Buildings ----
    1000034 to "Builder Hall",
    1000035 to "Elixir Collector",
    1000036 to "Elixir Storage",
    1000037 to "Gold Mine",
    1000038 to "Gold Storage",
    1000039 to "Clock Tower",
    1000040 to "Builder Barracks",
    1000042 to "Army Camp",
    1000046 to "Star Laboratory",
    1000047 to "B.O.T.O's Shack",
    1000049 to "Reinforcement Camp",
    1000053 to "Battle Machine Altar",
    1000058 to "Gem Mine",
    1000065 to "B.O.B Control",
    1000080 to "Battle Copter Altar",
    1000082 to "Healing Hut",

    // ---- Defenses ----
    1000033 to "Wall",
    1000041 to "Double Cannon",
    1000043 to "Hidden Tesla",
    1000044 to "Cannon",
    1000045 to "Multi Mortar",
    1000048 to "Archer Tower",
    1000050 to "Firecrackers",
    1000051 to "Guard Post",
    1000052 to "Mega Tesla",
    1000054 to "Air Bombs",
    1000055 to "Crusher",
    1000056 to "Roaster",
    1000057 to "Giant Cannon",
    1000063 to "Lava Launcher",
    1000078 to "O.T.T.O's Outpost",
    1000081 to "X-Bow",

    // ---- Troops ----
    4000031 to "Raged Barbarian",
    4000032 to "Sneaky Archer",
    4000033 to "Beta Minion",
    4000034 to "Boxer Giant",
    4000035 to "Bomber",
    4000036 to "Power P.E.K.K.A",
    4000037 to "Cannon Cart",
    4000038 to "Drop Ship",
    4000041 to "Baby Dragon",
    4000042 to "Night Witch",
    4000070 to "Hog Glider",
    4000106 to "Electrofire Wizard",

    // ---- Traps ----
    12000010 to "Spring Trap",
    12000011 to "Push Trap",
    12000013 to "Mine",
    12000014 to "Mega Mine",

    // ---- Heroes ----
    28000003 to "Battle Machine",
    28000005 to "Battle Copter"
)

val BB_CAP_HISTORY: Map<String, IntArray> = mapOf(
    // ---- Buildings ----
    "Elixir Collector" to intArrayOf(1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Elixir Storage" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Gold Mine" to intArrayOf(1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Gold Storage" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Clock Tower" to intArrayOf(4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Builder Barracks" to intArrayOf(1, 1, 2, 2, 3, 4, 4, 6, 5, 7, 6, 8, 7, 9, 8, 10, 9, 11, 10, 12),
    "Star Laboratory" to intArrayOf(1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Gem Mine" to intArrayOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Healing Hut" to intArrayOf(6, 2, 7, 3, 8, 4, 9, 5, 10, 6),

    // ---- Defenses ----
    "Wall" to intArrayOf(1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Double Cannon" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Hidden Tesla" to intArrayOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Cannon" to intArrayOf(1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Multi Mortar" to intArrayOf(5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Archer Tower" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Firecrackers" to intArrayOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Guard Post" to intArrayOf(4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Mega Tesla" to intArrayOf(8, 8, 9, 9, 10, 10),
    "Air Bombs" to intArrayOf(4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Crusher" to intArrayOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Roaster" to intArrayOf(6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Giant Cannon" to intArrayOf(7, 7, 8, 8, 9, 9, 10, 10),
    "Lava Launcher" to intArrayOf(9, 9, 10, 10),
    "O.T.T.O's Outpost" to intArrayOf(6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "X-Bow" to intArrayOf(10, 10),

    // ---- Troops ----
    "Raged Barbarian" to intArrayOf(1, 2, 2, 4, 3, 6, 4, 8, 5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Sneaky Archer" to intArrayOf(2, 4, 3, 6, 4, 8, 5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Beta Minion" to intArrayOf(3, 6, 4, 8, 5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Boxer Giant" to intArrayOf(3, 6, 4, 8, 5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Bomber" to intArrayOf(4, 8, 5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Power P.E.K.K.A" to intArrayOf(8, 16, 9, 18, 10, 20),
    "Cannon Cart" to intArrayOf(5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Drop Ship" to intArrayOf(7, 14, 8, 16, 9, 18, 10, 20),
    "Baby Dragon" to intArrayOf(4, 8, 5, 10, 6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Night Witch" to intArrayOf(6, 12, 7, 14, 8, 16, 9, 18, 10, 20),
    "Hog Glider" to intArrayOf(9, 18, 10, 20),
    "Electrofire Wizard" to intArrayOf(10, 20),

    // ---- Traps ----
    "Spring Trap" to intArrayOf(3, 1, 4, 2, 6, 3, 8, 4, 10, 5),
    "Push Trap" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Mine" to intArrayOf(3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),
    "Mega Mine" to intArrayOf(4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10),

    // ---- Heroes ----
    "Battle Machine" to intArrayOf(5, 5, 6, 10, 7, 20, 8, 25, 9, 30, 10, 35),
    "Battle Copter" to intArrayOf(8, 25, 9, 30, 10, 35),

    // ---- Added from the user's max-level tables (v13) ----
    "Army Camp" to intArrayOf(1, 1),
    "Battle Machine Altar" to intArrayOf(5, 5, 6, 10, 7, 20, 8, 25, 9, 30, 10, 35),
    "Reinforcement Camp" to intArrayOf(6, 1),
    "Battle Copter Altar" to intArrayOf(8, 25, 9, 30, 10, 35),
    "B.O.B Control" to intArrayOf(9, 5, 10, 5),
    "B.O.T.O's Shack" to intArrayOf(2, 1)
)

const val MAX_BH = 10

/** Builder Base buildings shown under "Defenses". */
val BB_DEFENSES: Set<String> = setOf(
    "Cannon", "Double Cannon", "Archer Tower", "Hidden Tesla", "Firecrackers", "Crusher",
    "Guard Post", "Air Bombs", "Multi Mortar", "Roaster", "Giant Cannon", "Mega Tesla",
    "Lava Launcher", "X-Bow", "Wall", "O.T.T.O's Outpost",
)

/** Max level of a Builder Base item at Builder Hall [bh], or null if unknown. */
fun bbCapAt(name: String, bh: Int): Int? {
    val a = BB_CAP_HISTORY[name] ?: return null
    var cap: Int? = null
    var i = 0
    while (i + 1 < a.size) {
        if (a[i] <= bh) cap = a[i + 1]
        i += 2
    }
    return cap
}
