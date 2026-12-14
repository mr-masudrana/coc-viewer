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
}
