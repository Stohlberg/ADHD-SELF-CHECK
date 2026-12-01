package app.selfcheck.adhd.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.selfcheck.adhd.data.Content
import app.selfcheck.adhd.data.SavedResult
import app.selfcheck.adhd.data.Strategy
import app.selfcheck.adhd.domain.AreaResult
import app.selfcheck.adhd.domain.Pattern
import app.selfcheck.adhd.domain.Scoring
import app.selfcheck.adhd.ui.theme.Space
import app.selfcheck.adhd.ui.theme.appColors
import java.text.DateFormat
import java.util.Date

fun formatDate(ts: Long): String = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(ts))

// ------------------------------------------------------------------ Results

@Composable
fun ResultsScreen(result: SavedResult, onStrategies: () -> Unit, onDone: () -> Unit, onBack: () -> Unit) {
    val c = appColors
    val r = remember(result) { Scoring.evaluate(result.answers, result.lifestyle) }
    Screen(
        title = "Your results",
        onBack = onBack,
        bottom = {
            PrimaryButton("See your strategies", onStrategies)
            SecondaryButton("Done", onDone)
        },
    ) {
        if (r.showSupport) SupportCard()

        Text("Self-check from ${formatDate(result.timestamp)}", style = MaterialTheme.typography.bodySmall, color = c.muted)
        Text(Content.resultsDisclaimer, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        r.pattern?.let {
            val label = when (it) {
                Pattern.INATTENTIVE -> Content.patternInattentive
                Pattern.HYPERACTIVE_IMPULSIVE -> Content.patternHyperactive
                Pattern.COMBINED -> Content.patternCombined
            }
            Text(label, style = MaterialTheme.typography.titleMedium, color = c.ink)
        }

        r.areas.values.forEach { AreaCard(it) }

        if (r.showProfessional) {
            Card(background = c.accentSoft, border = c.accentSoft) {
                Text("Talking to a professional", style = MaterialTheme.typography.titleMedium, color = c.ink,
                    modifier = Modifier.semantics { heading() })
                Text(Content.professionalSuggestion, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
                if (r.showChildhoodNote) Text(Content.childhoodNote, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
            }
        }
        if (r.lifestyleFlag) {
            Card {
                Text("A gentle note", style = MaterialTheme.typography.titleMedium, color = c.ink)
                Text(Content.lifestyleNote, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
            }
        }
        ResultsFooter()
    }
}

@Composable
private fun AreaCard(a: AreaResult) {
    val c = appColors
    Card {
        Text(a.area.title, style = MaterialTheme.typography.titleMedium, color = c.ink,
            modifier = Modifier.semantics { heading() })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(levelColor(a.level))
                    .padding(horizontal = Space.md, vertical = Space.xs),
            ) {
                val onLevel = if (a.level.ordinal >= 3) c.paper else c.ink
                Text(a.level.word.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelLarge, color = onLevel)
            }
            Text("${a.barPercent}%", style = MaterialTheme.typography.labelLarge, color = c.muted)
        }
        Text(Content.levelSentence(a.level.ordinal), style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        Bar(a.barPercent / 100f, c.accent)
        Text(
            "${a.strongCount} of ${a.area.traitCount} traits strongly affect you." +
                if (a.bumped) " Moved up one level because these traits touch many parts of your life." else "",
            style = MaterialTheme.typography.bodySmall, color = c.muted,
        )
    }
}

// ------------------------------------------------------------------ Strategies

private val strategyById = Content.strategies.associateBy { it.id }

@Composable
fun StrategiesScreen(result: SavedResult, onOpen: (String) -> Unit, onBack: () -> Unit) {
    val c = appColors
    val plan = remember(result) { Scoring.evaluate(result.answers, result.lifestyle).strategies }
    Screen(title = "Your strategies", onBack = onBack) {
        Text(Content.strategiesIntro, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        SectionTitle(Content.startHere)
        plan.startHere.forEach { id -> strategyById[id]?.let { StrategyCard(it) { onOpen(id) } } }
        plan.byArea.forEach { (area, ids) ->
            SectionTitle("More for ${area.title.lowercase()}")
            ids.forEach { id -> strategyById[id]?.let { StrategyCard(it) { onOpen(id) } } }
        }
        Text(
            "Sources: " + Content.sourceNames.values.joinToString("; "),
            style = MaterialTheme.typography.bodySmall, color = c.muted,
        )
    }
}

@Composable
private fun StrategyCard(s: Strategy, onClick: () -> Unit) {
    val c = appColors
    Card(Modifier.clickable(role = Role.Button, onClickLabel = "Open ${s.name}", onClick = onClick)) {
        Text(s.name, style = MaterialTheme.typography.titleMedium, color = c.ink)
        Text(s.howToStart, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        Text("From ${s.source}", style = MaterialTheme.typography.bodySmall, color = c.muted)
    }
}

@Composable
fun StrategyDetailScreen(id: String, result: SavedResult?, onBack: () -> Unit) {
    val c = appColors
    val s = strategyById[id] ?: return
    val helps = Content.traits.filter { id in it.strategyIds }
    Screen(title = "Strategy", onBack = onBack) {
        Text(s.name, style = MaterialTheme.typography.displaySmall, color = c.ink,
            modifier = Modifier.semantics { heading() })
        Card(background = c.accentSoft, border = c.accentSoft) {
            Text("How to start today", style = MaterialTheme.typography.labelLarge, color = c.accent)
            Text(s.howToStart, style = MaterialTheme.typography.headlineSmall, color = c.ink)
        }
        if (helps.isNotEmpty()) {
            SectionTitle("Can help with")
            Card {
                helps.forEach { t ->
                    val mine = result?.answers?.get(t.id)?.isStrong == true
                    Text(
                        t.name + if (mine) " (affects you)" else "",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (mine) c.ink else c.ink2,
                    )
                }
            }
        }
        Text("Try it for a week, then keep it, change it or drop it. One strategy at a time is plenty.",
            style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        val sources = s.source.split(",", "(").map { it.trim() }.mapNotNull { key ->
            Content.sourceNames.entries.firstOrNull { key.startsWith(it.key) }?.value
        }.distinct()
        Text(
            "Source: " + (if (sources.isEmpty()) s.source else sources.joinToString("; ")),
            style = MaterialTheme.typography.bodySmall, color = c.muted,
        )
    }
}
