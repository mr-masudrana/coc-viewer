package com.example.cocviewer

// Game data IDs -> names, and max levels per Town Hall (edit CAP_HISTORY when Supercell changes things).
// Everything below is sorted by ID (and CAP_HISTORY follows the same order).

val NAMES: Map<Int, String> = mapOf(
    // ---- Buildings ----
    1000000 to "Army Camp",
    1000001 to "Town Hall",
    1000002 to "Elixir Collector",
    1000003 to "Elixir Storage",
    1000004 to "Gold Mine",
    1000005 to "Gold Storage",
    1000006 to "Barracks",
    1000007 to "Laboratory",
    1000014 to "Clan Castle",
    1000020 to "Spell Factory",
    1000023 to "Dark Elixir Drill",
    1000024 to "Dark Elixir Storage",
    1000026 to "Dark Barracks",
    1000029 to "Dark Spell Factory",
    1000059 to "Workshop",
    1000064 to "B.O.B's Hut",
    1000068 to "Pet House",
    1000070 to "Blacksmith",
    1000071 to "Hero Hall",
    1000093 to "Helper Hut",
    1000106 to "Squad Barracks",

    // ---- Defenses ----
    1000008 to "Cannon",
    1000009 to "Archer Tower",
    1000010 to "Wall",
    1000011 to "Wizard Tower",
    1000012 to "Air Defense",
    1000013 to "Mortar",
    1000015 to "Builder's Hut",
    1000019 to "Hidden Tesla",
    1000021 to "X-Bow",
    1000027 to "Inferno Tower",
    1000028 to "Air Sweeper",
    1000031 to "Eagle Artillery",
    1000032 to "Bomb Tower",
    1000067 to "Scattershot",
    1000072 to "Spell Tower",
    1000077 to "Monolith",
    1000079 to "Multi-Gear Tower",
    1000084 to "Multi-Archer Tower",
    1000085 to "Ricochet Cannon",
    1000086 to "Revenge Tower",
    1000089 to "Firespitter",
    1000097 to "Crafting Station",
    1000102 to "Super Wizard Tower",
    1000107 to "Spiky Tower",
    1000108 to "Firecracker Tower",

    // ---- Troops ----
    4000000 to "Barbarian",
    4000001 to "Archer",
    4000002 to "Goblin",
    4000003 to "Giant",
    4000004 to "Wall Breaker",
    4000005 to "Balloon",
    4000006 to "Wizard",
    4000007 to "Healer",
    4000008 to "Dragon",
    4000009 to "P.E.K.K.A",
    4000010 to "Minion",
    4000011 to "Hog Rider",
    4000012 to "Valkyrie",
    4000013 to "Golem",
    4000015 to "Witch",
    4000017 to "Lava Hound",
    4000022 to "Bowler",
    4000023 to "Baby Dragon",
    4000024 to "Miner",
    4000053 to "Yeti",
    4000058 to "Ice Golem",
    4000059 to "Electro Dragon",
    4000065 to "Dragon Rider",
    4000082 to "Headhunter",
    4000095 to "Electro Titan",
    4000097 to "Apprentice Warden",
    4000109 to "Ruin Witch",
    4000110 to "Root Rider",
    4000123 to "Druid",
    4000132 to "Thrower",
    4000150 to "Furnace",
    4000177 to "Meteor Golem",

    // ---- Sieges ----
    4000051 to "Wall Wrecker",
    4000052 to "Battle Blimp",
    4000062 to "Stone Slammer",
    4000075 to "Siege Barracks",
    4000087 to "Log Launcher",
    4000091 to "Flame Flinger",
    4000092 to "Battle Drill",
    4000135 to "Troop Launcher",
    4000188 to "Sky Wagon",

    // ---- Traps ----
    12000000 to "Bomb",
    12000001 to "Spring Trap",
    12000002 to "Giant Bomb",
    12000005 to "Air Bomb",
    12000006 to "Seeking Air Mine",
    12000008 to "Skeleton Trap",
    12000016 to "Tornado Trap",
    12000020 to "Giga Bomb",

    // ---- Spells ----
    26000000 to "Lightning Spell",
    26000001 to "Healing Spell",
    26000002 to "Rage Spell",
    26000003 to "Jump Spell",
    26000005 to "Freeze Spell",
    26000009 to "Poison Spell",
    26000010 to "Earthquake Spell",
    26000011 to "Haste Spell",
    26000016 to "Clone Spell",
    26000017 to "Skeleton Spell",
    26000028 to "Bat Spell",
    26000035 to "Invisibility Spell",
    26000053 to "Recall Spell",
    26000070 to "Overgrowth Spell",
    26000098 to "Revive Spell",
    26000109 to "Ice Block Spell",
    26000120 to "Totem Spell",
    26000123 to "Angry Spell",
    26000153 to "Heroic Spell",

    // ---- Heroes ----
    28000000 to "Barbarian King",
    28000001 to "Archer Queen",
    28000002 to "Grand Warden",
    28000004 to "Royal Champion",
    28000006 to "Minion Prince",
    28000007 to "Dragon Duke",

    // ---- Pets ----
    73000000 to "L.A.S.S.I",
    73000001 to "Mighty Yak",
    73000002 to "Electro Owl",
    73000003 to "Unicorn",
    73000004 to "Phoenix",
    73000007 to "Poison Lizard",
    73000008 to "Diggy",
    73000009 to "Frosty",
    73000010 to "Spirit Fox",
    73000011 to "Angry Jelly",
    73000016 to "Sneezy",
    73000017 to "Greedy Raven"
)

// Pairs: (Town Hall level, max level) ... sorted by item ID.
// Town Hall is not compared (it is the reference). Everything else comes from the user's max-level tables.
val CAP_HISTORY: Map<String, IntArray> = mapOf(
    // ---- Buildings ----
    "Army Camp" to intArrayOf(1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 9, 7, 10, 8, 11, 9, 12, 10, 13, 11, 15, 12, 17, 13, 18, 14),
    "Elixir Collector" to intArrayOf(1, 1, 2, 4, 3, 6, 4, 8, 5, 10, 7, 11, 8, 12, 10, 13, 11, 14, 12, 15, 14, 16, 16, 17, 18, 18),
    "Elixir Storage" to intArrayOf(1, 1, 2, 3, 4, 6, 4, 8, 5, 9, 6, 10, 7, 11, 11, 12, 12, 13, 13, 14, 14, 15, 15, 16, 16, 17, 17, 18, 18, 19, 19, 20),
    "Gold Mine" to intArrayOf(1, 1, 2, 4, 3, 6, 4, 8, 5, 10, 7, 11, 8, 12, 10, 13, 11, 14, 12, 15, 14, 16, 16, 17, 18, 18),
    "Gold Storage" to intArrayOf(1, 1, 2, 3, 3, 6, 4, 8, 5, 9, 6, 10, 7, 11, 11, 12, 12, 13, 13, 14, 14, 15, 15, 16, 16, 17, 17, 18, 18, 19, 19, 20),
    "Barracks" to intArrayOf(1, 1, 2, 4, 3, 5, 4, 6, 5, 7, 6, 8, 7, 9, 8, 10, 9, 11, 10, 12, 11, 13, 12, 14, 13, 15, 14, 16, 15, 17, 16, 18, 17, 19),
    "Laboratory" to intArrayOf(3, 1, 4, 2, 5, 3, 6, 4, 7, 5, 8, 6, 9, 7, 10, 8, 11, 9, 12, 10, 13, 11, 14, 12, 15, 13, 16, 14, 17, 15, 18, 16, 19, 17),
    "Clan Castle" to intArrayOf(2, 1, 4, 2, 6, 3, 8, 4, 9, 5, 10, 6, 11, 7, 12, 8, 13, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14, 19, 15),
    "Spell Factory" to intArrayOf(5, 1, 6, 2, 7, 3, 9, 4, 10, 5, 11, 6, 13, 7, 15, 8, 16, 9),
    "Dark Elixir Drill" to intArrayOf(7, 3, 9, 6, 10, 7, 11, 8, 12, 9, 14, 10, 16, 11, 18, 12),
    "Dark Elixir Storage" to intArrayOf(7, 2, 8, 4, 9, 6, 12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Dark Barracks" to intArrayOf(7, 2, 8, 4, 9, 6, 10, 7, 11, 8, 12, 9, 13, 10, 14, 11, 15, 12, 16, 13),
    "Dark Spell Factory" to intArrayOf(8, 2, 9, 4, 10, 5, 12, 6, 14, 7, 15, 8),
    "Workshop" to intArrayOf(12, 3, 13, 5, 14, 6, 15, 7, 16, 8, 17, 9),
    "Pet House" to intArrayOf(14, 4, 15, 8, 16, 10, 17, 11, 18, 12),
    "Blacksmith" to intArrayOf(8, 1, 9, 2, 10, 3, 11, 4, 12, 5, 13, 6, 14, 7, 15, 8, 16, 9, 17, 10),
    "Hero Hall" to intArrayOf(4, 1, 8, 2, 9, 3, 10, 4, 11, 5, 12, 6, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12, 19, 13),
    "Helper Hut" to intArrayOf(9, 1),
    "Squad Barracks" to intArrayOf(8, 1, 9, 2, 10, 3, 11, 4, 12, 5, 13, 6, 14, 7, 15, 8, 16, 9, 17, 10, 18, 11, 19, 12),

    // ---- Defenses ----
    "Cannon" to intArrayOf(1, 1, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 10, 9, 11, 10, 13, 11, 15, 12, 17, 13, 19, 14, 20, 15, 21),
    "Archer Tower" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 6, 6, 7, 7, 8, 8, 10, 9, 11, 10, 13, 11, 15, 12, 17, 13, 19, 14, 20, 15, 21),
    "Wall" to intArrayOf(2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 10, 10, 11, 11, 12, 12, 13, 13, 14, 14, 15, 15, 16, 16, 17, 17, 18, 18, 19, 19, 20),
    "Wizard Tower" to intArrayOf(5, 2, 6, 3, 7, 4, 8, 6, 9, 7, 10, 9, 11, 10, 12, 11, 13, 13, 14, 14, 15, 15, 16, 16, 17, 17),
    "Air Defense" to intArrayOf(4, 2, 5, 3, 6, 4, 7, 5, 8, 6, 9, 7, 10, 8, 11, 9, 12, 10, 13, 11, 14, 12, 15, 13, 16, 14, 17, 15, 18, 16, 19, 17),
    "Mortar" to intArrayOf(3, 1, 4, 2, 5, 3, 6, 4, 7, 5, 8, 6, 9, 7, 10, 8, 11, 10, 12, 12, 13, 13, 14, 14, 15, 15, 16, 16, 17, 17, 18, 18),
    "Builder's Hut" to intArrayOf(14, 4, 15, 5, 16, 6, 17, 7, 18, 8, 19, 9),
    "Hidden Tesla" to intArrayOf(7, 3, 8, 6, 9, 7, 10, 8, 11, 9, 12, 10, 13, 12, 14, 13, 15, 14, 16, 15, 17, 16, 18, 17, 19, 18),
    "X-Bow" to intArrayOf(9, 3, 10, 4, 11, 5, 12, 6, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Inferno Tower" to intArrayOf(10, 3, 11, 5, 12, 6, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12),
    "Air Sweeper" to intArrayOf(6, 2, 7, 3, 8, 4, 9, 5, 10, 6, 11, 7),
    "Eagle Artillery" to intArrayOf(11, 2, 12, 3, 13, 4, 14, 5, 15, 6, 16, 7),
    "Bomb Tower" to intArrayOf(8, 2, 9, 3, 10, 4, 11, 6, 12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 18, 13),
    "Scattershot" to intArrayOf(13, 2, 14, 3, 15, 4, 16, 5, 17, 6, 18, 7),
    "Spell Tower" to intArrayOf(15, 3, 17, 4),
    "Monolith" to intArrayOf(15, 2, 16, 3, 17, 4, 18, 5),
    "Multi-Gear Tower" to intArrayOf(17, 2, 18, 3, 19, 4),
    "Multi-Archer Tower" to intArrayOf(16, 2, 17, 3, 18, 4, 19, 5),
    "Ricochet Cannon" to intArrayOf(16, 2, 17, 3, 18, 4, 19, 5),
    "Revenge Tower" to intArrayOf(18, 2),
    "Firespitter" to intArrayOf(17, 2, 18, 3),
    "Super Wizard Tower" to intArrayOf(18, 2),
    "Spiky Tower" to intArrayOf(19, 2),
    "Firecracker Tower" to intArrayOf(19, 2),

    // ---- Troops ----
    "Barbarian" to intArrayOf(1, 1, 3, 2, 5, 3, 7, 4, 8, 5, 9, 6, 10, 7, 11, 8, 12, 9, 14, 10, 15, 11, 16, 12, 18, 13, 19, 14),
    "Archer" to intArrayOf(1, 1, 3, 2, 5, 3, 7, 4, 8, 5, 9, 6, 10, 7, 11, 8, 12, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14, 19, 15),
    "Goblin" to intArrayOf(2, 1, 3, 2, 5, 3, 7, 4, 8, 5, 9, 6, 10, 7, 12, 8, 15, 9, 18, 10, 19, 11),
    "Giant" to intArrayOf(1, 1, 4, 2, 6, 3, 7, 4, 8, 5, 9, 6, 10, 7, 11, 8, 12, 9, 13, 10, 15, 11, 16, 12, 17, 13, 18, 14, 19, 15),
    "Wall Breaker" to intArrayOf(3, 1, 4, 2, 6, 3, 7, 4, 8, 5, 10, 6, 11, 7, 12, 8, 13, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14, 19, 15),
    "Balloon" to intArrayOf(4, 2, 6, 3, 7, 4, 8, 5, 9, 6, 11, 7, 12, 8, 13, 9, 14, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Wizard" to intArrayOf(5, 2, 6, 3, 7, 4, 8, 5, 9, 6, 10, 7, 11, 8, 12, 9, 13, 10, 15, 11, 16, 12, 17, 13, 18, 14, 19, 15),
    "Healer" to intArrayOf(6, 1, 7, 2, 8, 3, 9, 4, 11, 5, 13, 6, 14, 7, 15, 8, 16, 9, 17, 10, 18, 11, 19, 12),
    "Dragon" to intArrayOf(7, 2, 8, 3, 9, 4, 10, 5, 11, 6, 12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "P.E.K.K.A" to intArrayOf(8, 3, 9, 4, 10, 6, 11, 7, 12, 8, 13, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Minion" to intArrayOf(7, 2, 8, 4, 9, 5, 10, 6, 11, 7, 12, 8, 13, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14, 19, 15),
    "Hog Rider" to intArrayOf(7, 2, 8, 4, 9, 5, 10, 6, 11, 7, 12, 9, 13, 10, 14, 11, 15, 12, 16, 13, 17, 14, 18, 15, 19, 16),
    "Valkyrie" to intArrayOf(8, 2, 9, 4, 10, 5, 11, 6, 12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 19, 13),
    "Golem" to intArrayOf(8, 2, 9, 4, 10, 5, 11, 7, 12, 9, 13, 10, 14, 11, 15, 12, 16, 13, 17, 14, 18, 15, 19, 16),
    "Witch" to intArrayOf(9, 2, 10, 3, 11, 4, 12, 5, 15, 6, 16, 7, 18, 8, 19, 9),
    "Lava Hound" to intArrayOf(9, 2, 10, 3, 11, 4, 12, 5, 13, 6, 16, 7, 18, 8, 19, 9),
    "Bowler" to intArrayOf(10, 2, 11, 3, 12, 4, 13, 5, 14, 6, 15, 7, 16, 8, 17, 9, 18, 10, 19, 11),
    "Baby Dragon" to intArrayOf(9, 2, 10, 4, 11, 5, 12, 6, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12, 19, 13),
    "Miner" to intArrayOf(10, 3, 11, 5, 12, 6, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12, 19, 13),
    "Yeti" to intArrayOf(12, 2, 13, 3, 14, 4, 15, 5, 16, 6, 17, 7, 18, 8, 19, 9),
    "Ice Golem" to intArrayOf(11, 3, 12, 5, 14, 6, 15, 7, 16, 8, 17, 9),
    "Electro Dragon" to intArrayOf(11, 2, 12, 3, 13, 4, 14, 5, 15, 6, 16, 7, 17, 8, 18, 9, 19, 10),
    "Dragon Rider" to intArrayOf(13, 2, 14, 3, 16, 4, 17, 5, 18, 6, 19, 7),
    "Headhunter" to intArrayOf(12, 2, 13, 3, 18, 4, 19, 5),
    "Electro Titan" to intArrayOf(14, 2, 15, 3, 16, 4, 18, 5, 19, 6),
    "Apprentice Warden" to intArrayOf(13, 2, 14, 3, 15, 4),
    "Ruin Witch" to intArrayOf(16, 2, 17, 3, 18, 4, 19, 5),
    "Root Rider" to intArrayOf(15, 2, 16, 3, 18, 4, 19, 5),
    "Druid" to intArrayOf(14, 2, 15, 3, 16, 4, 17, 5, 18, 6, 19, 7),
    "Thrower" to intArrayOf(16, 2, 17, 3, 18, 4, 19, 5),
    "Furnace" to intArrayOf(15, 2, 16, 3, 17, 4),
    "Meteor Golem" to intArrayOf(17, 2, 18, 3, 19, 4),

    // ---- Sieges ----
    "Wall Wrecker" to intArrayOf(12, 3, 13, 4, 15, 5, 18, 6),
    "Battle Blimp" to intArrayOf(12, 3, 13, 4, 15, 5, 18, 6),
    "Stone Slammer" to intArrayOf(12, 3, 13, 4, 15, 5, 18, 6),
    "Siege Barracks" to intArrayOf(13, 4, 16, 5, 18, 6),
    "Log Launcher" to intArrayOf(13, 4, 16, 5, 18, 6),
    "Flame Flinger" to intArrayOf(14, 4, 16, 5, 19, 6),
    "Battle Drill" to intArrayOf(15, 4, 17, 5, 18, 6),
    "Troop Launcher" to intArrayOf(16, 3, 17, 4),
    "Sky Wagon" to intArrayOf(17, 2, 18, 4),

    // ---- Traps ----
    "Bomb" to intArrayOf(3, 2, 5, 3, 7, 4, 8, 5, 9, 6, 10, 7, 11, 8, 13, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14),
    "Spring Trap" to intArrayOf(4, 1, 7, 2, 8, 3, 9, 4, 10, 5, 11, 6, 12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Giant Bomb" to intArrayOf(6, 2, 8, 3, 10, 4, 11, 5, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12),
    "Air Bomb" to intArrayOf(5, 2, 7, 3, 9, 4, 11, 5, 12, 6, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Seeking Air Mine" to intArrayOf(7, 1, 9, 2, 10, 3, 13, 4, 15, 5, 16, 6, 17, 7, 18, 8),
    "Skeleton Trap" to intArrayOf(8, 2, 9, 3, 10, 4, 18, 5, 19, 6),
    "Tornado Trap" to intArrayOf(11, 2, 12, 3),
    "Giga Bomb" to intArrayOf(17, 3, 18, 4),

    // ---- Spells ----
    "Lightning Spell" to intArrayOf(5, 4, 8, 5, 9, 6, 10, 7, 11, 8, 12, 9, 15, 10, 16, 11, 17, 12, 18, 13, 19, 14),
    "Healing Spell" to intArrayOf(6, 3, 7, 4, 8, 5, 9, 6, 10, 7, 13, 8, 15, 9, 16, 10, 17, 11, 18, 12, 19, 13),
    "Rage Spell" to intArrayOf(7, 4, 8, 5, 12, 6, 18, 7),
    "Jump Spell" to intArrayOf(9, 2, 10, 3, 13, 4, 15, 5),
    "Freeze Spell" to intArrayOf(9, 2, 10, 5, 11, 6, 12, 7, 18, 8),
    "Poison Spell" to intArrayOf(8, 2, 9, 3, 10, 4, 11, 5, 12, 6, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12, 19, 13),
    "Earthquake Spell" to intArrayOf(8, 2, 9, 3, 10, 4, 11, 5, 14, 6, 16, 7, 18, 8),
    "Haste Spell" to intArrayOf(9, 2, 10, 4, 11, 5, 17, 6, 18, 7, 19, 8),
    "Clone Spell" to intArrayOf(10, 3, 11, 5, 13, 6, 14, 7, 15, 8, 18, 9),
    "Skeleton Spell" to intArrayOf(9, 1, 10, 3, 11, 4, 12, 6, 13, 7, 15, 8),
    "Bat Spell" to intArrayOf(10, 3, 11, 4, 12, 5, 15, 6, 17, 7, 18, 8, 19, 9),
    "Invisibility Spell" to intArrayOf(11, 2, 12, 3, 13, 4),
    "Recall Spell" to intArrayOf(13, 2, 14, 3, 15, 4, 16, 5, 17, 6, 18, 7),
    "Overgrowth Spell" to intArrayOf(12, 2, 14, 3, 16, 4, 18, 5),
    "Revive Spell" to intArrayOf(15, 2, 16, 3, 17, 4, 18, 5),
    "Ice Block Spell" to intArrayOf(14, 2, 15, 3, 16, 4, 17, 5, 18, 6),
    "Totem Spell" to intArrayOf(16, 2, 17, 3, 18, 4, 19, 5),
    "Angry Spell" to intArrayOf(15, 1, 16, 2, 17, 3, 18, 4),
    "Heroic Spell" to intArrayOf(17, 2, 18, 3, 19, 4),

    // ---- Heroes ----
    "Barbarian King" to intArrayOf(4, 1, 7, 10, 8, 20, 9, 30, 10, 40, 11, 50, 12, 65, 13, 75, 14, 85, 15, 90, 16, 95, 17, 100, 18, 110, 19, 115),
    "Archer Queen" to intArrayOf(8, 10, 9, 30, 10, 40, 11, 50, 12, 65, 13, 75, 14, 85, 15, 90, 16, 95, 17, 100, 18, 110, 19, 115),
    "Grand Warden" to intArrayOf(11, 20, 12, 40, 13, 50, 14, 60, 15, 65, 16, 70, 17, 75, 18, 85, 19, 90),
    "Royal Champion" to intArrayOf(13, 25, 14, 30, 15, 40, 16, 45, 17, 50, 18, 55, 19, 60),
    "Minion Prince" to intArrayOf(9, 10, 10, 20, 11, 30, 12, 40, 13, 50, 14, 60, 15, 70, 16, 80, 17, 90, 18, 95, 19, 100),
    "Dragon Duke" to intArrayOf(15, 10, 16, 15, 17, 20, 18, 25, 19, 30),

    // ---- Pets ----
    "L.A.S.S.I" to intArrayOf(14, 10, 15, 15),
    "Mighty Yak" to intArrayOf(14, 10, 15, 15),
    "Electro Owl" to intArrayOf(14, 10, 16, 15),
    "Unicorn" to intArrayOf(14, 10, 17, 15),
    "Phoenix" to intArrayOf(15, 10),
    "Poison Lizard" to intArrayOf(15, 10, 17, 15),
    "Diggy" to intArrayOf(15, 10, 18, 15),
    "Frosty" to intArrayOf(15, 10, 17, 15),
    "Spirit Fox" to intArrayOf(16, 10),
    "Angry Jelly" to intArrayOf(16, 10, 18, 15),
    "Sneezy" to intArrayOf(17, 10),
    "Greedy Raven" to intArrayOf(18, 10),

    // ---- Added from the user's max-level tables (v13) ----
    "Crafting Station" to intArrayOf(11, 1),
    "B.O.B's Hut" to intArrayOf(10, 1),
    // No item IDs known yet for the entries below (super troops, squads, Guardian Shrine): the data is ready, add the IDs to NAMES to use them.
    "Guardian Shrine" to intArrayOf(19, 1),
    "Super Barbarian" to intArrayOf(11, 8, 12, 9, 14, 10, 15, 11, 16, 12, 18, 13),
    "Super Archer" to intArrayOf(11, 8, 12, 9, 14, 10, 15, 11, 16, 12, 17, 13, 19, 14),
    "Sneaky Goblin" to intArrayOf(11, 7, 12, 8, 15, 9, 17, 10, 19, 11),
    "Super Wall Breaker" to intArrayOf(11, 8, 13, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14),
    "Super Giant" to intArrayOf(12, 9, 13, 10, 15, 11, 16, 12, 17, 13, 18, 14),
    "Rocket Balloon" to intArrayOf(12, 8, 13, 9, 14, 10, 16, 11, 17, 12, 19, 13),
    "Super Wizard" to intArrayOf(12, 9, 13, 10, 15, 11, 16, 12, 17, 13, 18, 14),
    "Super Dragon" to intArrayOf(12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 17, 12, 19, 13),
    "Inferno Dragon" to intArrayOf(12, 6, 13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 19, 12),
    "Super Minion" to intArrayOf(12, 8, 13, 9, 14, 10, 15, 11, 16, 12, 17, 13, 18, 14),
    "Super Valkyrie" to intArrayOf(12, 7, 13, 8, 14, 9, 15, 10, 16, 11, 18, 12),
    "Super Witch" to intArrayOf(12, 5, 15, 6, 16, 7, 18, 8),
    "Ice Hound" to intArrayOf(12, 5, 13, 6, 16, 7, 18, 8),
    "Super Bowler" to intArrayOf(12, 4, 13, 5, 14, 6, 15, 7, 16, 8, 17, 9, 19, 10),
    "Super Miner" to intArrayOf(13, 7, 14, 8, 15, 9, 16, 10, 17, 11, 18, 12),
    "Super Yeti" to intArrayOf(13, 3, 14, 4, 15, 5, 16, 6, 17, 7, 19, 8),
    "Super Hog Rider" to intArrayOf(13, 10, 14, 11, 15, 12, 16, 13, 17, 14, 18, 15),
    "Barch Squad" to intArrayOf(8, 1, 19, 3),
    "Giant Wizard Squad" to intArrayOf(9, 1, 19, 3),
    "Wall Breaker Squad" to intArrayOf(10, 1, 19, 3),
    "Minion Squad" to intArrayOf(11, 1, 19, 3),
    "Balloon Squad" to intArrayOf(12, 1, 19, 3),
    "Golem Witch Squad" to intArrayOf(13, 1, 19, 3),
    "Hog Rider Squad" to intArrayOf(14, 1, 19, 3),
    "Miner Squad" to intArrayOf(15, 1, 19, 3),
    "Healer Squad" to intArrayOf(16, 1, 19, 3),
    "P.E.K.K.A Titan Squad" to intArrayOf(17, 1, 19, 3),
    "Dragons Squad" to intArrayOf(18, 1, 19, 3),
    "Baby Dragon Squad" to intArrayOf(19, 3),

    // ---- Hero equipment (max level per Town Hall; same for every hero that can use it) ----
    "Barbarian Puppet" to intArrayOf(8, 9, 10, 12, 12, 15, 14, 18),
    "Rage Vial" to intArrayOf(8, 9, 10, 12, 12, 15, 14, 18),
    "Earthquake Boots" to intArrayOf(8, 9, 10, 12, 12, 15, 14, 18),
    "Vampstache" to intArrayOf(10, 12, 12, 15, 14, 18),
    "Giant Gauntlet" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Spiky Ball" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Snake Bracelet" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Stick Horse" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Blizzard Axe" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27, 17, 30, 18, 33),
    "Archer Puppet" to intArrayOf(8, 9, 10, 12, 12, 15, 14, 18),
    "Invisibility Vial" to intArrayOf(8, 9, 10, 12, 12, 15, 14, 18),
    "Giant Arrow" to intArrayOf(9, 9, 10, 12, 12, 15, 14, 18),
    "Healer Puppet" to intArrayOf(12, 15, 14, 18),
    "Frozen Arrow" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Magic Mirror" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Action Figure" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Monolith Arrow" to intArrayOf(8, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Henchmen Puppet" to intArrayOf(9, 9, 10, 12, 12, 15, 14, 18),
    "Dark Orb" to intArrayOf(9, 9, 10, 12, 12, 15, 14, 18),
    "Metal Pants" to intArrayOf(11, 12, 12, 15, 14, 18),
    "Noble Iron" to intArrayOf(13, 15, 14, 18),
    "Dark Crown" to intArrayOf(9, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Meteor Staff" to intArrayOf(9, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Portal Pendant" to intArrayOf(9, 12, 10, 15, 12, 18, 14, 21, 15, 24, 16, 27),
    "Eternal Tome" to intArrayOf(11, 12, 12, 15, 14, 18),
    "Life Gem" to intArrayOf(11, 12, 12, 15, 14, 18),
    "Rage Gem" to intArrayOf(11, 12, 12, 15, 14, 18),
    "Healing Tome" to intArrayOf(13, 15, 14, 18),
    "Fireball" to intArrayOf(11, 15, 12, 18, 13, 18, 14, 21, 15, 24, 16, 27),
    "Lavaloon Puppet" to intArrayOf(11, 15, 12, 18, 13, 18, 14, 21, 15, 24, 16, 27),
    "Heroic Torch" to intArrayOf(11, 15, 12, 18, 13, 18, 14, 21, 15, 24, 16, 27),
    "Royal Gem" to intArrayOf(13, 15, 14, 18),
    "Seeking Shield" to intArrayOf(13, 15, 14, 18),
    "Hog Rider Puppet" to intArrayOf(14, 18),
    "Haste Vial" to intArrayOf(15, 18),
    "Rocket Spear" to intArrayOf(13, 18, 14, 21, 15, 24, 16, 27),
    "Electro Boots" to intArrayOf(13, 18, 14, 21, 15, 24, 16, 27),
    "Frost Flake" to intArrayOf(13, 18, 14, 21, 15, 24, 16, 27),
    "Fire Heart" to intArrayOf(15, 18),
    "Flame Blower" to intArrayOf(15, 18),
    "Stun Blaster" to intArrayOf(16, 18),
    "Electro Fangs" to intArrayOf(17, 18),
    "Rocket Backpack" to intArrayOf(15, 24, 16, 27),
    "Revenge Deck" to intArrayOf(15, 24, 16, 27),

    // ---- Guardians (Guardian Shrine) ----
    "Longshot" to intArrayOf(18, 5),
    "Smasher" to intArrayOf(18, 5),
    "Logger" to intArrayOf(18, 5)
)

/**
 * Export IDs -> names for hero equipment ("equipment" list) and guardians ("guardians" list).
 * TODO: IDs not verified yet. Import a village that owns these items: they show up as "Unknown ID <n>" in the
 * Progress screen; add them here as `<id> to "<name>"` (names exactly as in CAP_HISTORY) and they start working.
 */
val EQUIP_NAMES: Map<Int, String> = mapOf(
)
val GUARDIAN_NAMES: Map<Int, String> = mapOf(
)

// ------------------------------------------------------------------ helpers
const val MIN_TH = 1
const val MAX_TH = 19

/** Max level of [name] at Town Hall [th], or null if the item has no known cap there. */
fun capAt(name: String, th: Int): Int? {
    val a = CAP_HISTORY[name] ?: return null
    var cap: Int? = null
    var i = 0
    while (i + 1 < a.size) {
        if (a[i] <= th) cap = a[i + 1]
        i += 2
    }
    return cap
}

/** Which Town Hall's limits to compare against: [setting] if valid, else the village's own TH. */
fun effectiveCapTh(villageTh: Int, setting: Int): Int =
    if (setting in MIN_TH..MAX_TH) setting else villageTh.coerceIn(MIN_TH, MAX_TH)

/** Buildings shown under "Defenses" in the progress screen. */
val DEFENSES: Set<String> = setOf(
    "Cannon", "Archer Tower", "Wall", "Wizard Tower", "Air Defense", "Mortar", "Hidden Tesla", "X-Bow",
    "Inferno Tower", "Air Sweeper", "Eagle Artillery", "Bomb Tower", "Scattershot", "Spell Tower", "Monolith",
    "Multi-Gear Tower", "Multi-Archer Tower", "Ricochet Cannon", "Revenge Tower", "Firespitter",
    "Super Wizard Tower", "Spiky Tower", "Firecracker Tower", "Crafting Station",
)
