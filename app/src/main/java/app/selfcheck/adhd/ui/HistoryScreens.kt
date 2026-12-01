package app.selfcheck.adhd.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.selfcheck.adhd.data.Area
import app.selfcheck.adhd.data.SavedResult
import app.selfcheck.adhd.data.Settings
import app.selfcheck.adhd.data.ThemeMode
import app.selfcheck.adhd.domain.Scoring
import app.selfcheck.adhd.reminder.Reminders
import app.selfcheck.adhd.ui.theme.Space
import app.selfcheck.adhd.ui.theme.appColors

/** Returns a function that asks for notification permission on Android 13+ (no-op below). */
@Composable
fun rememberNotificationRequest(): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val ctx = LocalContext.current
    return {
        if (Build.VERSION.SDK_INT >= 33 && !Reminders.canNotify(ctx)) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
fun ReminderRow(on: Boolean, onChange: (Boolean) -> Unit) {
    val c = appColors
    val ask = rememberNotificationRequest()
    Row(
        Modifier.fillMaxWidth().heightIn(min = Space.target)
            .toggleable(value = on, role = Role.Switch, onValueChange = { if (it) ask(); onChange(it) }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Monthly retake reminder", style = MaterialTheme.typography.bodyLarge, color = c.ink)
            Text(if (on) "A quiet notification 30 days after your last self-check." else "Off",
                style = MaterialTheme.typography.bodySmall, color = c.muted)
        }
        Switch(
            checked = on, onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = c.onAccent),
        )
    }
}

// ------------------------------------------------------------------ History

@Composable
fun HistoryScreen(
    results: List<SavedResult>,
    settings: Settings,
    onReminder: (Boolean) -> Unit,
    onOpen: (SavedResult) -> Unit,
    onRetake: () -> Unit,
    onBack: () -> Unit,
) {
    val c = appColors
    val evaluated = remember(results) { results.map { it to Scoring.evaluate(it.answers, it.lifestyle) } }
    Screen(
        title = "History",
        onBack = onBack,
        bottom = { PrimaryButton("Take the self-check again", onRetake) },
    ) {
        if (results.isEmpty()) {
            Text("No saved results yet. Each self-check you finish is saved here with its date, on this phone only.",
                style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        } else {
            Text("How each area has changed. Higher means your answers showed more difficulty.",
                style = MaterialTheme.typography.bodyLarge, color = c.ink2)
            Area.entries.forEach { area ->
                val points = evaluated.map { it.second.areas.getValue(area).barPercent }
                Card {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(area.title, style = MaterialTheme.typography.titleMedium, color = c.ink, modifier = Modifier.weight(1f))
                        Text("${points.last()}%", style = MaterialTheme.typography.labelLarge, color = c.accent)
                    }
                    AreaChart(points, area.title)
                    if (points.size > 1) {
                        Row {
                            Text(formatDate(results.first().timestamp), style = MaterialTheme.typography.bodySmall, color = c.muted, modifier = Modifier.weight(1f))
                            Text(formatDate(results.last().timestamp), style = MaterialTheme.typography.bodySmall, color = c.muted)
                        }
                    }
                }
            }
            SectionTitle("Saved results")
            evaluated.asReversed().forEach { (saved, r) ->
                Card(Modifier.clickable(role = Role.Button, onClickLabel = "Open result") { onOpen(saved) }) {
                    Text(formatDate(saved.timestamp), style = MaterialTheme.typography.titleMedium, color = c.ink)
                    Text(
                        Area.entries.joinToString("\n") { "${it.title}: ${r.areas.getValue(it).level.word}" },
                        style = MaterialTheme.typography.bodySmall, color = c.ink2,
                    )
                }
            }
        }
        ReminderRow(settings.reminderOn, onReminder)
    }
}

@Composable
private fun AreaChart(points: List<Int>, label: String) {
    val c = appColors
    val desc = "$label over time: " + points.joinToString(", ") { "$it%" }
    Canvas(Modifier.fillMaxWidth().height(96.dp).semantics { contentDescription = desc }) {
        val pad = 6.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        // hairlines at 100% and 0%
        drawLine(c.rule, Offset(pad, pad), Offset(size.width - pad, pad), 1.dp.toPx())
        drawLine(c.rule, Offset(pad, pad + h), Offset(size.width - pad, pad + h), 1.dp.toPx())
        val pts = points.mapIndexed { i, v ->
            val x = if (points.size == 1) pad + w / 2 else pad + w * i / (points.size - 1)
            Offset(x, pad + h * (1f - v / 100f))
        }
        for (i in 1 until pts.size) {
            drawLine(c.accent, pts[i - 1], pts[i], 2.5.dp.toPx(), cap = StrokeCap.Round)
        }
        pts.forEachIndexed { i, p ->
            if (i == pts.lastIndex) drawCircle(c.accent, 5.dp.toPx(), p)
            else {
                drawCircle(c.surface, 3.dp.toPx(), p)
                drawCircle(c.accent, 3.dp.toPx(), p, style = Stroke(2.dp.toPx()))
            }
        }
    }
}

// ------------------------------------------------------------------ Settings

@Composable
fun SettingsScreen(
    settings: Settings,
    onReminder: (Boolean) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onDeleteAll: () -> Unit,
    onBack: () -> Unit,
) {
    val c = appColors
    var confirm by remember { mutableStateOf(false) }
    Screen(title = "Settings", onBack = onBack) {
        SectionTitle("Reminders")
        ReminderRow(settings.reminderOn, onReminder)

        SectionTitle("Appearance")
        Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
            listOf(ThemeMode.SYSTEM to "Match my phone", ThemeMode.LIGHT to "Light", ThemeMode.DARK to "Dark").forEach { (mode, label) ->
                AnswerRow(label, settings.themeMode == mode) { onTheme(mode) }
            }
        }

        SectionTitle("Your data")
        Text(
            "Everything stays on this phone. The app has no internet access, no account and no tracking. " +
                "Results are not included in cloud backups.",
            style = MaterialTheme.typography.bodyLarge, color = c.ink2,
        )
        SecondaryButton("Delete all saved results", { confirm = true })

        SectionTitle("About")
        Text(
            "ADHD self-check, personal beta 0.1. A self-check, not a diagnosis. Strategies adapted from Alice Gendron, " +
                "The Mini ADHD Coach (2023) and Jaclyn Paul, Order from Chaos (2018). Quick check based on the WHO adult " +
                "screener (ASRS part A) as reprinted in Jason Newman, ADHD in Adults.",
            style = MaterialTheme.typography.bodySmall, color = c.muted,
        )
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete all results?") },
            text = { Text("This removes every saved self-check from this phone. It can't be undone.") },
            confirmButton = { TextButton(onClick = { confirm = false; onDeleteAll() }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Keep them") } },
        )
    }
}
