package app.selfcheck.adhd

import app.selfcheck.adhd.data.Area
import app.selfcheck.adhd.data.Content
import app.selfcheck.adhd.domain.Level
import app.selfcheck.adhd.domain.Pattern
import app.selfcheck.adhd.domain.Scoring
import app.selfcheck.adhd.domain.TraitAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringTest {

    private fun strong(problems: Int = 1, duration: Int = 3, frequency: Int = 3) =
        TraitAnswer(frequency, (0 until problems).toSet(), duration)

    private fun allRarely() = Content.traits.associate { it.id to TraitAnswer.RARELY }

    private fun ids(area: Area) = Content.traits.filter { it.area == area }.map { it.id }

    // ---------- content sanity ----------

    @Test fun contentMatchesSpecCounts() {
        assertEquals(32, Content.traits.size)
        assertEquals(34, Content.strategies.size)
        assertEquals(6, Content.quickQuestions.size)
        assertEquals(4, Content.lifestyleQuestions.size)
        Area.entries.forEach { assertEquals(it.traitCount, ids(it).size) }
        val known = Content.strategies.map { it.id }.toSet()
        Content.traits.flatMap { it.strategyIds }.forEach { assertTrue(it, it in known) }
    }

    // ---------- rule 1: trait score ----------

    @Test fun rarelyScoresOne() {
        assertEquals(1, TraitAnswer(1, setOf(0, 1, 2), 3).score)
        assertEquals(0, TraitAnswer(1, setOf(0, 1), 3).problemPoints)
    }

    @Test fun traitScoreIsSumOfParts() {
        assertEquals(2 + 0 + 1, TraitAnswer(2, emptySet(), 1).score)
        assertEquals(3 + 2 + 2, TraitAnswer(3, setOf(0, 3), 2).score)
        assertEquals(4 + 3 + 3, TraitAnswer(4, setOf(0, 1, 2), 3).score)
    }

    @Test fun problemAreasCapAtThree() {
        val a = TraitAnswer(4, setOf(0, 1, 2, 3), 3)
        assertEquals(3, a.problemPoints)
        assertEquals(10, a.score)
    }

    // ---------- rule 2: strong trait ----------

    @Test fun strongTraitNeedsAllThreeConditions() {
        assertTrue(TraitAnswer(3, setOf(0), 2).isStrong)
        assertTrue(TraitAnswer(4, setOf(0, 1, 2), 3).isStrong)
        assertFalse("frequency too low", TraitAnswer(2, setOf(0, 1, 2), 3).isStrong)
        assertFalse("no problem areas", TraitAnswer(4, emptySet(), 3).isStrong)
        assertFalse("too recent", TraitAnswer(4, setOf(0, 1), 1).isStrong)
        assertFalse("rarely", TraitAnswer.RARELY.isStrong)
    }

    // ---------- rule 3: area levels ----------

    @Test fun levelThresholdsAandB() {
        for (area in listOf(Area.A, Area.B)) {
            val expected = listOf(Level.LOW, Level.LOW, Level.LOW, Level.LOW, Level.BORDERLINE,
                Level.MILD, Level.MILD, Level.MODERATE, Level.MODERATE, Level.MARKED)
            expected.forEachIndexed { n, lvl -> assertEquals("$area $n", lvl, Scoring.levelFor(area, n)) }
        }
    }

    @Test fun levelThresholdsC() {
        val expected = listOf(Level.LOW, Level.LOW, Level.BORDERLINE, Level.MILD,
            Level.MODERATE, Level.MODERATE, Level.MARKED)
        expected.forEachIndexed { n, lvl -> assertEquals("C $n", lvl, Scoring.levelFor(Area.C, n)) }
    }

    @Test fun levelThresholdsD() {
        val expected = listOf(Level.LOW, Level.LOW, Level.LOW, Level.BORDERLINE, Level.MILD,
            Level.MILD, Level.MODERATE, Level.MODERATE, Level.MARKED)
        expected.forEachIndexed { n, lvl -> assertEquals("D $n", lvl, Scoring.levelFor(Area.D, n)) }
    }

    @Test fun areaLevelCountsStrongTraitsFromAnswers() {
        val answers = allRarely().toMutableMap()
        ids(Area.A).take(5).forEach { answers[it] = strong(problems = 1) }
        val r = Scoring.areaResult(Area.A, answers)
        assertEquals(5, r.strongCount)
        assertEquals(Level.MILD, r.level)
        assertFalse(r.bumped)
    }

    // ---------- rule 4: impact bump ----------

    @Test fun impactBumpWhenHalfHaveFullImpact() {
        val answers = allRarely().toMutableMap()
        val a = ids(Area.A)
        // 4 strong -> Borderline; 2 of 4 with problem areas = 3 -> bump to Mild
        a.take(2).forEach { answers[it] = strong(problems = 3) }
        a.drop(2).take(2).forEach { answers[it] = strong(problems = 1) }
        val r = Scoring.areaResult(Area.A, answers)
        assertEquals(Level.BORDERLINE, r.baseLevel)
        assertEquals(Level.MILD, r.level)
        assertTrue(r.bumped)
    }

    @Test fun noImpactBumpWhenLessThanHalf() {
        val answers = allRarely().toMutableMap()
        val a = ids(Area.A)
        a.take(1).forEach { answers[it] = strong(problems = 3) }
        a.drop(1).take(3).forEach { answers[it] = strong(problems = 2) }
        assertEquals(Level.BORDERLINE, Scoring.areaResult(Area.A, answers).level)
    }

    @Test fun impactBumpStopsAtMarkedAndNeedsStrongTraits() {
        val answers = allRarely().toMutableMap()
        ids(Area.C).forEach { answers[it] = strong(problems = 3) }
        val r = Scoring.areaResult(Area.C, answers)
        assertEquals(Level.MARKED, r.level)
        assertFalse(r.bumped)
        // No strong traits must never bump Low.
        assertEquals(Level.LOW, Scoring.areaResult(Area.D, allRarely()).level)
        assertFalse(Scoring.impactBump(emptyList()))
    }

    // ---------- rules 5, 6, 7 ----------

    @Test fun patternLabel() {
        assertNull(Scoring.pattern(Level.BORDERLINE, Level.LOW))
        assertEquals(Pattern.INATTENTIVE, Scoring.pattern(Level.MILD, Level.BORDERLINE))
        assertEquals(Pattern.HYPERACTIVE_IMPULSIVE, Scoring.pattern(Level.LOW, Level.MARKED))
        assertEquals(Pattern.COMBINED, Scoring.pattern(Level.MODERATE, Level.MILD))
    }

    @Test fun areaBarPercent() {
        assertEquals(0, Scoring.barPercent(List(9) { 1 }))
        assertEquals(100, Scoring.barPercent(List(9) { 10 }))
        // 6 traits scoring 5: (30 - 6) / 54 = 44.4%
        assertEquals(44, Scoring.barPercent(List(6) { 5 }))
    }

    @Test fun professionalSuggestion() {
        assertFalse(Scoring.professional(Level.BORDERLINE, Level.BORDERLINE, Level.MILD))
        assertTrue(Scoring.professional(Level.MILD, Level.LOW, Level.LOW))
        assertTrue(Scoring.professional(Level.LOW, Level.MILD, Level.LOW))
        assertTrue(Scoring.professional(Level.LOW, Level.LOW, Level.MODERATE))
    }

    @Test fun childhoodNoteWhenFewerThanHalfSinceChildhood() {
        val answers = allRarely().toMutableMap()
        val a = ids(Area.A)
        a.take(2).forEach { answers[it] = strong(duration = 3) }
        a.drop(2).take(3).forEach { answers[it] = strong(duration = 2) }
        assertTrue(Scoring.childhoodNote(answers)) // 2 of 5
        answers[a[2]] = strong(duration = 3)
        assertFalse(Scoring.childhoodNote(answers)) // 3 of 5
        assertFalse(Scoring.childhoodNote(allRarely()))
    }

    // ---------- rule 8: safety trigger ----------

    @Test fun safetyTrigger() {
        for (id in listOf("C1", "C4", "C5", "C6")) {
            val answers = allRarely().toMutableMap()
            answers[id] = TraitAnswer(4, setOf(0, 3), 1)
            assertTrue(id, Scoring.safetyTrigger(answers))
        }
        val notEnoughAreas = allRarely().toMutableMap().apply { this["C4"] = TraitAnswer(4, setOf(0), 3) }
        assertFalse(Scoring.safetyTrigger(notEnoughAreas))
        val notDaily = allRarely().toMutableMap().apply { this["C5"] = TraitAnswer(3, setOf(0, 1, 2), 3) }
        assertFalse(Scoring.safetyTrigger(notDaily))
        val otherTrait = allRarely().toMutableMap().apply { this["C2"] = TraitAnswer(4, setOf(0, 1, 2), 3) }
        assertFalse(Scoring.safetyTrigger(otherTrait))
        assertTrue(Scoring.evaluate(allRarely().toMutableMap().apply { this["C6"] = TraitAnswer(4, setOf(1, 2), 2) }).showSupport)
    }

    // ---------- rule 9: strategy ranking ----------

    @Test fun strategiesFromTopFiveStrongTraitsDeduplicated() {
        val answers = allRarely().toMutableMap()
        answers["A1"] = TraitAnswer(4, setOf(0, 1, 2), 3) // 10
        answers["B7"] = TraitAnswer(4, setOf(0, 1), 3)    // 9
        answers["B8"] = TraitAnswer(4, setOf(0, 1), 2)    // 8
        answers["D4"] = TraitAnswer(3, setOf(0, 1), 2)    // 7
        answers["C2"] = TraitAnswer(3, setOf(0), 2)       // 6
        answers["A9"] = TraitAnswer(3, setOf(0), 2)       // 6, ties C2 but comes first in order
        answers["D7"] = TraitAnswer(4, emptySet(), 3)     // 7, not strong (no problem areas)
        val plan = Scoring.rankStrategies(answers)
        // Top 5 strong: A1(10), B7(9), B8(8), D4(7), A9(6, before C2 by order)
        // A1: S10 S18 S4 | B7: S19 S24 | B8: S19 S24 (dupes) | D4: S27 S26 | A9: S12 S11 S1
        assertEquals(listOf("S10", "S18", "S4", "S19", "S24", "S27"), plan.startHere)
        assertEquals(mapOf(Area.A to listOf("S12", "S11", "S1"), Area.D to listOf("S26")), plan.byArea)
    }

    @Test fun noStrongTraitsUsesThreeHighestScoring() {
        val answers = allRarely().toMutableMap()
        answers["D8"] = TraitAnswer(4, emptySet(), 3) // 7, not strong
        answers["B1"] = TraitAnswer(2, setOf(0), 3)   // 6, not strong (frequency 2)
        answers["C3"] = TraitAnswer(2, emptySet(), 1) // 3
        val plan = Scoring.rankStrategies(answers)
        // D8: S28 S13 | B1: S17 S16 | C3: S24 S25
        assertEquals(listOf("S28", "S13", "S17", "S16", "S24", "S25"), plan.startHere)
        assertTrue(plan.byArea.isEmpty())
    }

    @Test fun lifestyleFlagAddsGetSupportButNotLevels() {
        val answers = allRarely().toMutableMap()
        answers["A1"] = TraitAnswer(4, setOf(0, 1, 2), 3)
        val without = Scoring.evaluate(answers, listOf(0, 1, 2, 2))
        val with = Scoring.evaluate(answers, listOf(0, 3, 0, 0))
        assertFalse(without.lifestyleFlag)
        assertTrue(with.lifestyleFlag)
        assertEquals(without.areas, with.areas)
        assertFalse("S25" in without.strategies.startHere)
        assertTrue("S25" in with.strategies.startHere)
    }

    // ---------- storage format ----------

    @Test fun savedResultRoundTrips() {
        val answers = allRarely().toMutableMap()
        answers["A1"] = TraitAnswer(4, setOf(0, 2, 3), 3)
        answers["C4"] = TraitAnswer(3, setOf(1), 2)
        val r = app.selfcheck.adhd.data.SavedResult(1_764_000_000_000, answers, listOf(0, null, 4, 2))
        val back = app.selfcheck.adhd.data.Codec.decode(app.selfcheck.adhd.data.Codec.encode(r))
        assertEquals(r, back)
    }

    // ---------- quick check ----------

    @Test fun quickCheckCounting() {
        // Q1-Q3 count from Sometimes (2), Q4-Q6 from Often (3)
        assertEquals(3, Scoring.quickCount(listOf(2, 2, 2, 2, 2, 2)))
        assertFalse(Scoring.quickPositive(listOf(2, 2, 2, 2, 2, 2)))
        assertTrue(Scoring.quickPositive(listOf(2, 2, 2, 3, 0, 0)))
        assertEquals(6, Scoring.quickCount(listOf(4, 4, 4, 4, 4, 4)))
        assertEquals(0, Scoring.quickCount(listOf(1, 1, 1, 2, 2, 2)))
    }
}
