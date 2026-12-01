package app.selfcheck.adhd.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.selfcheck.adhd.data.Content
import app.selfcheck.adhd.domain.Level
import app.selfcheck.adhd.ui.theme.Radius
import app.selfcheck.adhd.ui.theme.Space
import app.selfcheck.adhd.ui.theme.appColors

/**
 * Standard screen: optional back arrow + title, scrolling content capped at 560 dp,
 * buttons pinned at the bottom so the main action is always in the same place.
 */
@Composable
fun Screen(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    bottom: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = appColors
    Box(
        Modifier
            .fillMaxSize()
            .background(c.paper)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = Space.maxWidth).fillMaxHeight()) {
            if (title != null || onBack != null) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = Space.target).padding(horizontal = Space.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.size(Space.target)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = c.ink)
                        }
                    } else Spacer(Modifier.size(Space.md))
                    Text(
                        title.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = c.ink,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    actions()
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Space.gutter, vertical = Space.lg),
                verticalArrangement = Arrangement.spacedBy(Space.lg),
                content = content,
            )
            if (bottom != null) {
                Column(
                    Modifier.fillMaxWidth().background(c.paper)
                        .padding(horizontal = Space.gutter, vertical = Space.md),
                    verticalArrangement = Arrangement.spacedBy(Space.sm),
                    content = bottom,
                )
            }
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    val c = appColors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = Space.target),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.accent, contentColor = c.onAccent,
            disabledContainerColor = c.rule, disabledContentColor = c.muted,
        ),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = appColors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = Space.target),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, c.rule),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** A full-width answer. Single choice (radio role) or multi-select (checkbox role). */
@Composable
fun AnswerRow(text: String, selected: Boolean, multi: Boolean = false, onClick: () -> Unit) {
    val c = appColors
    val shape = RoundedCornerShape(Radius.inner)
    val base = Modifier
        .fillMaxWidth()
        .heightIn(min = Space.target)
        .clip(shape)
        .background(if (selected) c.accentSoft else c.paper2)
        .border(if (selected) 2.dp else 1.dp, if (selected) c.accent else c.rule, shape)
    val interactive = if (multi) {
        base.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
    } else {
        base.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    }
    Row(
        interactive.padding(horizontal = Space.lg, vertical = Space.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = c.ink, modifier = Modifier.weight(1f))
        Box(
            Modifier.size(24.dp).clip(if (multi) RoundedCornerShape(6.dp) else RoundedCornerShape(50))
                .background(if (selected) c.accent else Color.Transparent)
                .border(1.5.dp, if (selected) c.accent else c.muted, if (multi) RoundedCornerShape(6.dp) else RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(16.dp))
        }
    }
}

/** "Question 12 of 32" with a thin bar. */
@Composable
fun ProgressHeader(label: String, progress: Float, sub: String? = null) {
    val c = appColors
    val fraction by animateFloatAsState(progress, tween(250), label = "progress")
    Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = c.ink2, modifier = Modifier.weight(1f))
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = c.muted)
        }
        Bar(fraction, c.accent, height = 6.dp)
    }
}

@Composable
fun Bar(fraction: Float, fill: Color, height: androidx.compose.ui.unit.Dp = 10.dp) {
    val c = appColors
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(c.rule)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(height).clip(RoundedCornerShape(50)).background(fill))
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    background: Color = appColors.surface,
    border: Color = appColors.rule,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(Radius.card)
    Column(
        modifier.fillMaxWidth().clip(shape).background(background).border(1.dp, border, shape).padding(Space.xl),
        verticalArrangement = Arrangement.spacedBy(Space.md),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleMedium, color = appColors.ink,
        modifier = Modifier.padding(top = Space.sm).semantics { heading() },
    )
}

@Composable
fun levelColor(level: Level): Color = appColors.levels[level.ordinal]

fun dial(context: Context, number: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
    }
}

/** Shown only when the safety trigger fires. Opens the dialer; the app never calls by itself. */
@Composable
fun SupportCard() {
    val c = appColors
    val ctx = LocalContext.current
    Card(background = c.supportSoft, border = c.support) {
        Text(Content.supportTitle, style = MaterialTheme.typography.titleMedium, color = c.ink,
            modifier = Modifier.semantics { heading() })
        Text(Content.supportBody, style = MaterialTheme.typography.bodyLarge, color = c.ink2)
        Button(
            onClick = { dial(ctx, Content.supportLineNumber) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Space.target),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = c.support, contentColor = c.supportSoft),
        ) { Text("Call 116 123", style = MaterialTheme.typography.labelLarge) }
        Text(Content.supportLineName, style = MaterialTheme.typography.bodySmall, color = c.ink2)
        OutlinedButton(
            onClick = { dial(ctx, Content.emergencyNumber) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Space.target),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, c.support),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink),
        ) { Text("Call 112", style = MaterialTheme.typography.labelLarge) }
        Text(Content.emergencyName, style = MaterialTheme.typography.bodySmall, color = c.ink2)
    }
}

/** Always shown at the bottom of results. */
@Composable
fun ResultsFooter() {
    val c = appColors
    val ctx = LocalContext.current
    Column(
        Modifier.fillMaxWidth().padding(top = Space.sm),
        verticalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.rule))
        Text(Content.resultsFooter, style = MaterialTheme.typography.bodySmall, color = c.ink2,
            modifier = Modifier.padding(top = Space.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
            OutlinedButton(
                onClick = { dial(ctx, Content.supportLineNumber) },
                modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, c.rule), colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink),
            ) { Text("116 123", fontWeight = FontWeight.Medium) }
            OutlinedButton(
                onClick = { dial(ctx, Content.emergencyNumber) },
                modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, c.rule), colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink),
            ) { Text("112", fontWeight = FontWeight.Medium) }
        }
    }
}

/** True when the phone's "Remove animations" setting is on. */
@Composable
fun reducedMotion(): Boolean {
    val ctx = LocalContext.current
    return android.provider.Settings.Global.getFloat(
        ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
    ) == 0f
}
