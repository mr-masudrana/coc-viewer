package com.example.cocviewer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreTest {
    @Test
    fun capAt_picksHighestThresholdNotAboveTownHall() {
        assertNull(capAt("Wall", 1))       // Wall has no entry before TH2
        assertEquals(4, capAt("Wall", 4))
        assertEquals(11, capAt("Wall", 10))
        assertNull(capAt("No Such Item", 10))
    }

    @Test
    fun effectiveCapTh_usesSettingOrClampedVillageTh() {
        assertEquals(5, effectiveCapTh(5, 0))
        assertEquals(12, effectiveCapTh(5, 12))
        assertEquals(MAX_TH, effectiveCapTh(99, 0))
        assertEquals(MIN_TH, effectiveCapTh(0, 0))
    }

    private val village = """
        {"timestamp":1000,"tag":"#ABC","buildings":[
          {"data":1000001,"lvl":10,"cnt":1},
          {"data":1000008,"lvl":3,"cnt":2,"timer":100},
          {"data":1000010,"lvl":1,"cnt":100}
        ]}
    """.trimIndent()

    @Test
    fun parse_readsTownHallAndRunningUpgrade() {
        val r = VillageParser.parse(village)
        assertEquals(10, r.townHall)
        assertEquals("#ABC", r.tag)
        assertEquals(1, r.upgrades.size)
        val u = r.upgrades[0]
        assertEquals("Cannon", u.name)
        assertEquals(1100L, u.finishEpoch) // export time + timer
        assertEquals(UpKind.BUILDER, u.kind)
    }

    @Test
    fun walls_countOnlyWhenEnabled() {
        val without = VillageParser.parse(village, includeWalls = false)
        val with = VillageParser.parse(village, includeWalls = true)
        // 100 walls at L1, max L11 at TH10 -> 100 * 10 = 1000 extra levels left
        assertEquals(1000, with.levelsLeft - without.levelsLeft)
        assertTrue(with.includeWalls && !without.includeWalls)
    }

    @Test
    fun newMaxLevelData_isPresent() {
        assertEquals(1, capAt("Crafting Station", 11))
        assertNull(capAt("Crafting Station", 10))
        assertEquals(1, capAt("B.O.B's Hut", 10))
        assertEquals(10, bbCapAt("X-Bow", 10))
        assertEquals(1, bbCapAt("Cannon", 1))      // Builder Hall 1-3 rows were missing before
        assertEquals(25, bbCapAt("Battle Copter Altar", 8))
    }

    @Test
    fun avatarPath_resolvesNamesAndLevels() {
        assertEquals("avatar/town_hall/Town_Hall17.webp", avatarPath("Town Hall", level = 17))
        assertEquals("avatar/builder_hall/Builder_Hall9.webp", avatarPath("Builder Hall", bb = true, level = 9))
        assertEquals("avatar/defences/Cannon1.webp", avatarPath("Cannon"))
        assertEquals("avatar/bh_defences/Cannon1.webp", avatarPath("Cannon (BB)"))
        assertEquals("avatar/dark_troops/Avatar_Hog_Rider.webp", avatarPath("Hog Rider"))
        assertNull(avatarPath("No Such Item"))
    }

    @Test
    fun equipmentAndGuardians_haveCaps() {
        assertEquals(27, capAt("Giant Gauntlet", 16))
        assertEquals(9, capAt("Barbarian Puppet", 8))
        assertEquals(5, capAt("Longshot", 18))
        assertNull(capAt("Longshot", 17))
        assertEquals("avatar/equipments/Fireball_Equipment.webp", avatarPath("Fireball"))
        assertEquals("avatar/equipments/Rage_Vial.webp", avatarPath("Rage Vial"))
    }
}
