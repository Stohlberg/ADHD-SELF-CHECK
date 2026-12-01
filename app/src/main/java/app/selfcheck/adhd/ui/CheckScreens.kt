package app.selfcheck.adhd.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.selfcheck.adhd.data.Content
import app.selfcheck.adhd.domain.Scoring
import app.selfcheck.adhd.ui.theme.Space
import app.selfcheck.adhd.ui.theme.appColors

// ------------------------------------------------------------------ Welcome

@Composable
fun WelcomeScreen(
    hasHistory: Boolean,
    onQuick: () -> Unit,
    onFull: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    val c = appColors
    Screen(
        bottom = {
            PrimaryButton(Content.welcomeQuick, onQuick)
            SecondaryButton(Content.welcomeFull, onFull)
            if (hasHistory) SecondaryButton(Content.welcomeHistory, onHistory)
            SecondaryButton("Settings", onSettings)
        },
    ) {
        Spacer(Modifier.height(Space.xxxl))
        Text(Content.welcomeTitle, style = MaterialTheme.typography.displaySmall, color = c.ink,
            modifier = Modifier.semantics { heading() })
        Text(Content.welcomeBody, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        Card(background = c.accentSoft, border = c.accentSoft) {
            Text("Self-check, not a diagnosis", style = MaterialTheme.typography.titleMedium, color = c.ink)
            Text(
                "Only a doctor or psychologist can diagnose ADHD. Your answers are a starting point for noticing patterns and trying strategies.",
                style = MaterialTheme.typography.bodyLarge, color = c.ink2,
            )
        }
    }
}

// ------------------------------------------------------------------ shared question body

@Composable
private fun <S> QuestionTransition(state: S, content: @Composable (S) -> Unit) {
    val reduce = reducedMotion()
    val shift = with(LocalDensity.current) { 16.dp.roundToPx() }
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            if (reduce) ContentTransform(fadeIn(snap()), fadeOut(snap()))
            else (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { shift }) togetherWith fadeOut(tween(120))
        },
        label = "question",
    ) { content(it) }
}

@Composable
private fun SingleChoice(question: String, options: List<String>, selected: Int?, hint: String? = null, onPick: (Int) -> Unit) {
    val c = appColors
    Column(verticalArrangement = Arrangement.spacedBy(Space.md)) {
        Text(question, style = MaterialTheme.typography.headlineSmall, color = c.ink,
            modifier = Modifier.semantics { heading() })
        if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = c.muted)
        Spacer(Modifier.height(Space.xs))
        options.forEachIndexed { i, label -> AnswerRow(label, selected == i) { onPick(i) } }
    }
}

// ------------------------------------------------------------------ Quick check

@Composable
fun QuickCheckScreen(vm: AppViewModel, onDone: () -> Unit, onSkip: () -> Unit, onExit: () -> Unit) {
    val total = Content.quickQuestions.size
    val back: () -> Unit = { if (vm.quickIndex > 0) vm.quickIndex-- else onExit() }
    BackHandler(onBack = back)
    Screen(
        title = "Quick check",
        onBack = back,
        bottom = {
            SecondaryButton("Skip to the full self-check", onSkip)
        },
    ) {
        ProgressHeader("Question ${vm.quickIndex + 1} of $total", vm.quickIndex.toFloat() / total, "Past 6 months")
        if (vm.quickIndex == 0) Text(Content.quickIntro, style = MaterialTheme.typography.bodySmall, color = appColors.muted)
        QuestionTransition(vm.quickIndex) { i ->
            SingleChoice(Content.quickQuestions[i].text, Content.quickAnswers, vm.quick[i]) { pick ->
                vm.quick[i] = pick
                if (i < total - 1) vm.quickIndex = i + 1 else onDone()
            }
        }
    }
}

@Composable
fun QuickResultScreen(vm: AppViewModel, onFull: () -> Unit, onBack: () -> Unit) {
    val c = appColors
    val answered = vm.quick.all { it != null }
    val positive = Scoring.quickPositive(vm.quick)
    Screen(
        title = "Quick check",
        onBack = onBack,
        bottom = { PrimaryButton(Content.quickNext, onFull) },
    ) {
        if (!answered) {
            Text("You skipped the quick check. That's fine: the full self-check gives a fuller picture.",
                style = MaterialTheme.typography.headlineSmall, color = c.ink)
        } else {
            Text(if (positive) Content.quickPositive else Content.quickNegative,
                style = MaterialTheme.typography.headlineSmall, color = c.ink,
                modifier = Modifier.semantics { heading() })
            Text("${Scoring.quickCount(vm.quick)} of 6 answers in the screening range.",
                style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        }
        Text(
            "The full self-check looks at 32 traits in 4 areas, how much each one gets in your way, " +
                "and suggests strategies that fit. About 10 minutes.",
            style = MaterialTheme.typography.bodyLarge, color = c.ink2,
        )
        Text(Content.resultsDisclaimer, style = MaterialTheme.typography.bodySmall, color = c.muted)
    }
}

// ------------------------------------------------------------------ Full self-check

@Composable
fun SelfCheckScreen(vm: AppViewModel, onDone: () -> Unit, onExit: () -> Unit) {
    val c = appColors
    val total = Content.traits.size
    val trait = vm.currentTrait
    val answer = vm.answers[trait.id]
    val back: () -> Unit = { if (!vm.back()) onExit() }
    BackHandler(onBack = back)

    val advance: () -> Unit = { if (vm.next()) onDone() }

    Screen(
        title = trait.area.title,
        onBack = back,
        bottom = if (vm.step == 1) {
            { PrimaryButton("Next", advance) }
        } else null,
    ) {
        ProgressHeader(
            "Trait ${vm.traitIndex + 1} of $total",
            (vm.traitIndex + vm.step / 3f) / total,
            "Part ${vm.step + 1} of 3",
        )
        QuestionTransition(vm.traitIndex to vm.step) { (ti, step) ->
            val t = Content.traits[ti]
            val a = vm.answers[t.id]
            Column(verticalArrangement = Arrangement.spacedBy(Space.lg)) {
                Card {
                    Text(t.name, style = MaterialTheme.typography.labelLarge, color = c.accent)
                    Text(t.question, style = MaterialTheme.typography.bodyLarge, color = c.ink)
                }
                when (step) {
                    0 -> SingleChoice(Content.frequencyQuestion, Content.frequencyAnswers, a?.frequency?.minus(1)) { i ->
                        vm.setFrequency(i + 1)
                        advance()
                    }
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(Space.md)) {
                        Text(Content.problemQuestion, style = MaterialTheme.typography.headlineSmall, color = c.ink,
                            modifier = Modifier.semantics { heading() })
                        Text(Content.problemHint, style = MaterialTheme.typography.bodySmall, color = c.muted)
                        Spacer(Modifier.height(Space.xs))
                        Content.problemAnswers.forEachIndexed { i, label ->
                            AnswerRow(label, a?.problems?.contains(i) == true, multi = true) { vm.toggleProblem(i) }
                        }
                    }
                    else -> SingleChoice(Content.durationQuestion, Content.durationAnswers,
                        a?.duration?.takeIf { it > 0 }?.minus(1)) { i ->
                        vm.setDuration(i + 1)
                        advance()
                    }
                }
            }
        }
        if (answer == null && vm.traitIndex == 0 && vm.step == 0) {
            Text(Content.fullIntro, style = MaterialTheme.typography.bodySmall, color = c.muted)
        }
    }
}

// ------------------------------------------------------------------ Lifestyle

@Composable
fun LifestyleScreen(vm: AppViewModel, onDone: () -> Unit, onBackToCheck: () -> Unit) {
    val c = appColors
    val total = Content.lifestyleQuestions.size
    val back: () -> Unit = { if (vm.lifestyleIndex > 0) vm.lifestyleIndex-- else onBackToCheck() }
    BackHandler(onBack = back)
    Screen(
        title = "Lifestyle check (optional)",
        onBack = back,
        bottom = { SecondaryButton("Skip to my results", onDone) },
    ) {
        ProgressHeader("Question ${vm.lifestyleIndex + 1} of $total", vm.lifestyleIndex.toFloat() / total)
        if (vm.lifestyleIndex == 0) Text(Content.lifestyleIntro, style = MaterialTheme.typography.bodySmall, color = c.muted)
        QuestionTransition(vm.lifestyleIndex) { i ->
            SingleChoice(Content.lifestyleQuestions[i].text, Content.lifestyleAnswers, vm.lifestyle[i]) { pick ->
                vm.lifestyle[i] = pick
                if (i < total - 1) vm.lifestyleIndex = i + 1 else onDone()
            }
        }
    }
}
