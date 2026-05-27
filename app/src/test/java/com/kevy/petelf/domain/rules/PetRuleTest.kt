package com.kevy.petelf.domain.rules

import com.kevy.petelf.domain.model.CaptureToolRank
import com.kevy.petelf.domain.model.PetAttribute
import com.kevy.petelf.domain.model.PetStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PetRuleTest {
    @Test
    fun `pet attributes expose default basic and rare groups`() {
        assertEquals(PetAttribute.NONE, PetAttribute.default)
        assertEquals(
            listOf(
                PetAttribute.WATER,
                PetAttribute.FIRE,
                PetAttribute.METAL,
                PetAttribute.EARTH,
                PetAttribute.WIND,
            ),
            PetAttribute.basicMutationAttributes,
        )
        assertEquals(
            listOf(
                PetAttribute.DARK,
                PetAttribute.LIGHT,
                PetAttribute.THUNDER,
                PetAttribute.BLACK_GOLD,
                PetAttribute.NIRVANA,
            ),
            PetAttribute.rareMutationAttributes,
        )
    }

    @Test
    fun `level maps to growth stage`() {
        val rule = GrowthRule()

        assertEquals(PetStage.JUVENILE, rule.stageForLevel(1))
        assertEquals(PetStage.JUVENILE, rule.stageForLevel(10))
        assertEquals(PetStage.SUB_ADULT, rule.stageForLevel(11))
        assertEquals(PetStage.SUB_ADULT, rule.stageForLevel(30))
        assertEquals(PetStage.ADULT, rule.stageForLevel(31))
    }

    @Test
    fun `mutation roll uses configured probability bands`() {
        val rule = MutationRule()

        assertEquals(MutationResult.Normal, rule.resolveMutation(rollPercent = 87, attributeIndex = 0))
        assertTrue(rule.resolveMutation(rollPercent = 88, attributeIndex = 0) is MutationResult.Light)
        assertTrue(rule.resolveMutation(rollPercent = 97, attributeIndex = 4) is MutationResult.Light)
        assertTrue(rule.resolveMutation(rollPercent = 98, attributeIndex = 0) is MutationResult.Rare)
        assertTrue(rule.resolveMutation(rollPercent = 99, attributeIndex = 4) is MutationResult.Rare)
    }

    @Test
    fun `capture tools use permanent ten five and three durability`() {
        assertEquals(null, CaptureToolRank.BASIC.maxDurability)
        assertEquals(10, CaptureToolRank.NORMAL.maxDurability)
        assertEquals(5, CaptureToolRank.ADVANCED.maxDurability)
        assertEquals(3, CaptureToolRank.RARE.maxDurability)
    }

    @Test
    fun `discovery entrance rejects hungry pet and short interval`() {
        val rule = DiscoveryEntranceRule(minIntervalMillis = 60_000L)

        assertFalse(rule.canOpen(hunger = 10, lastOpenedAt = null, now = 100_000L, openedToday = 0))
        assertFalse(rule.canOpen(hunger = 80, lastOpenedAt = 90_000L, now = 100_000L, openedToday = 0))
        assertTrue(rule.canOpen(hunger = 80, lastOpenedAt = 0L, now = 100_000L, openedToday = 0))
    }

    @Test
    fun `journey roll uses configured event bands`() {
        val rule = JourneyRule()

        assertEquals(JourneyEventType.NOTHING, rule.resolveEvent(rollPercent = 9))
        assertEquals(JourneyEventType.EAT_OUTSIDE, rule.resolveEvent(rollPercent = 10))
        assertEquals(JourneyEventType.EAT_OUTSIDE, rule.resolveEvent(rollPercent = 59))
        assertEquals(JourneyEventType.BRING_FOOD, rule.resolveEvent(rollPercent = 60))
        assertEquals(JourneyEventType.BRING_TOOL, rule.resolveEvent(rollPercent = 85))
        assertEquals(JourneyEventType.MEET_PET, rule.resolveEvent(rollPercent = 95))
    }
}
