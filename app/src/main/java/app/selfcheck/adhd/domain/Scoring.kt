package app.selfcheck.adhd.domain

import app.selfcheck.adhd.data.Area
import app.selfcheck.adhd.data.Content
import app.selfcheck.adhd.data.Trait

/**
 * One answered trait card.
 * frequency: 1 Rarely .. 4 Every day.
 * problems: indices into Content.problemAnswers (0..3).
 * duration: 1 Under 6 months, 2 Over 6 months, 3 Since childhood; 0 when skipped (Rarely).
 */
data class TraitAnswer(
    val frequency: Int,
    val problems: Set<Int> = emptySet(),
    val duration: Int = 0,
) {
    val isRarely: Boolean get() = frequency <= 1

    /** 1 point per area, capped at 3. Rarely skips the question, so 0. */
    val problemPoints: Int get() = if (isRarely) 0 else minOf(problems.size, 3)

    /** Spec rule 1: frequency + problem areas + duration (2..10). Rarely = 1. */
    val score: Int get() = if (isRarely) 1 else frequency + problemPoints + duration

    /** Spec rule 2. */
    val isStrong: Boolean get() = frequency >= 3 && problemPoints >= 1 && duration >= 2

    companion object {
        const val SINCE_CHILDHOOD = 3
        val RARELY = TraitAnswer(1)
    }
}

enum class Level(val word: String) {
    LOW("low"), BORDERLINE("borderline"), MILD("mild"), MODERATE("moderate"), MARKED("marked");

    fun bumped(): Level = entries[minOf(ordinal + 1, MARKED.ordinal)]
}

enum class Pattern { INATTENTIVE, HYPERACTIVE_IMPULSIVE, COMBINED }

data class AreaResult(
    val area: Area,
    val strongCount: Int,
    val baseLevel: Level,
    val level: Level,
    val bumped: Boolean,
    /** 0..100 */
    val barPercent: Int,
)

data class StrategyPlan(
    val startHere: List<String>,
    /** The rest, grouped by the area of the trait that brought them in, in area order. */
    val byArea: Map<Area, List<String>>,
)

data class SelfCheckResult(
    val areas: Map<Area, AreaResult>,
    val pattern: Pattern?,
    val showProfessional: Boolean,
    val showChildhoodNote: Boolean,
    val showSupport: Boolean,
    val lifestyleFlag: Boolean,
    val strategies: StrategyPlan,
)

object Scoring {

    /**
     * Spec rule 3: strong-trait count -> level. Each list holds the lowest count for
     * Borderline, Mild, Moderate, Marked.
     */
    private val thresholds = mapOf(
        Area.A to listOf(4, 5, 7, 9),
        Area.B to listOf(4, 5, 7, 9),
        Area.C to listOf(2, 3, 4, 6),
        Area.D to listOf(3, 4, 6, 8),
    )

    fun levelFor(area: Area, strongCount: Int): Level {
        val t = thresholds.getValue(area)
        var level = Level.LOW
        t.forEachIndexed { i, min -> if (strongCount >= min) level = Level.entries[i + 1] }
        return level
    }

    /** Spec rule 4: at least half of the strong traits have problem areas = 3. */
    fun impactBump(strong: List<TraitAnswer>): Boolean {
        if (strong.isEmpty()) return false
        val fullImpact = strong.count { it.problemPoints == 3 }
        return fullImpact * 2 >= strong.size
    }

    /** Spec rule 6: (sum of trait scores - n) / (9n), as 0..100. */
    fun barPercent(scores: List<Int>): Int {
        val n = scores.size
        if (n == 0) return 0
        val raw = (scores.sum() - n).toDouble() / (9.0 * n)
        return Math.round(raw.coerceIn(0.0, 1.0) * 100).toInt()
    }

    fun areaResult(area: Area, answers: Map<String, TraitAnswer>): AreaResult {
        val traits = Content.traits.filter { it.area == area }
        val list = traits.map { answers[it.id] ?: TraitAnswer.RARELY }
        val strong = list.filter { it.isStrong }
        val base = levelFor(area, strong.size)
        val bump = impactBump(strong)
        return AreaResult(
            area = area,
            strongCount = strong.size,
            baseLevel = base,
            level = if (bump) base.bumped() else base,
            bumped = bump && base != Level.MARKED,
            barPercent = barPercent(list.map { it.score }),
        )
    }

    /** Spec rule 5. */
    fun pattern(a: Level, b: Level): Pattern? {
        val inatt = a >= Level.MILD
        val hyper = b >= Level.MILD
        return when {
            inatt && hyper -> Pattern.COMBINED
            inatt -> Pattern.INATTENTIVE
            hyper -> Pattern.HYPERACTIVE_IMPULSIVE
            else -> null
        }
    }

    /** Spec rule 7, first half. */
    fun professional(a: Level, b: Level, c: Level): Boolean =
        a >= Level.MILD || b >= Level.MILD || c >= Level.MODERATE

    /** Spec rule 7, second half: fewer than half of strong A and B traits are "Since childhood". */
    fun childhoodNote(answers: Map<String, TraitAnswer>): Boolean {
        val strongAB = Content.traits
            .filter { it.area == Area.A || it.area == Area.B }
            .mapNotNull { answers[it.id] }
            .filter { it.isStrong }
        if (strongAB.isEmpty()) return false
        val childhood = strongAB.count { it.duration == TraitAnswer.SINCE_CHILDHOOD }
        return childhood * 2 < strongAB.size
    }

    private val safetyTraits = setOf("C1", "C4", "C5", "C6")

    /** Spec rule 8: C1, C4, C5 or C6 "Every day" with problem areas >= 2. */
    fun safetyTrigger(answers: Map<String, TraitAnswer>): Boolean =
        safetyTraits.any { id ->
            val a = answers[id] ?: return@any false
            a.frequency == 4 && a.problemPoints >= 2
        }

    /** Lifestyle: any answer "Often" or "Always". Never changes levels. */
    fun lifestyleFlag(lifestyle: List<Int?>): Boolean =
        lifestyle.any { it != null && it >= Content.LIFESTYLE_FLAG_FROM }

    /**
     * Spec rule 9. Highest-scoring strong traits (ties keep questionnaire order), top 5,
     * strategy IDs in listed order, de-duplicated. First 6 = Start here, rest grouped by area.
     * No strong traits: the strategies of the 3 highest-scoring traits.
     * A lifestyle flag adds S25 if it is not already there.
     */
    fun rankStrategies(answers: Map<String, TraitAnswer>, lifestyleFlag: Boolean = false): StrategyPlan {
        val scored = Content.traits.map { it to (answers[it.id] ?: TraitAnswer.RARELY) }
        val strong = scored.filter { it.second.isStrong }
        val chosen: List<Trait> =
            if (strong.isNotEmpty()) {
                strong.sortedByDescending { it.second.score }.take(5).map { it.first }
            } else {
                scored.sortedByDescending { it.second.score }.take(3).map { it.first }
            }

        val ordered = LinkedHashMap<String, Area>()
        for (t in chosen) for (s in t.strategyIds) if (s !in ordered) ordered[s] = t.area
        if (lifestyleFlag && "S25" !in ordered) ordered["S25"] = Area.C

        val ids = ordered.keys.toList()
        val start = ids.take(6)
        val rest = ids.drop(6)
        val byArea = LinkedHashMap<Area, List<String>>()
        for (area in Area.entries) {
            val inArea = rest.filter { ordered[it] == area }
            if (inArea.isNotEmpty()) byArea[area] = inArea
        }
        return StrategyPlan(start, byArea)
    }

    fun evaluate(answers: Map<String, TraitAnswer>, lifestyle: List<Int?> = emptyList()): SelfCheckResult {
        val areas = Area.entries.associateWith { areaResult(it, answers) }
        val a = areas.getValue(Area.A).level
        val b = areas.getValue(Area.B).level
        val c = areas.getValue(Area.C).level
        val pro = professional(a, b, c)
        val flag = lifestyleFlag(lifestyle)
        return SelfCheckResult(
            areas = areas,
            pattern = pattern(a, b),
            showProfessional = pro,
            showChildhoodNote = pro && childhoodNote(answers),
            showSupport = safetyTrigger(answers),
            lifestyleFlag = flag,
            strategies = rankStrategies(answers, flag),
        )
    }

    /** Quick check: answer index 0..4 per question; null = unanswered. */
    fun quickCount(answers: List<Int?>): Int =
        Content.quickQuestions.indices.count { i ->
            val a = answers.getOrNull(i)
            a != null && a >= Content.quickQuestions[i].countsFrom
        }

    fun quickPositive(answers: List<Int?>): Boolean = quickCount(answers) >= 4
}
