package com.example.cocviewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.util.Date

// ------------------------------------------------------------ helpers
fun fmtLeft(s: Long): String {
    val d = s / 86400
    val h = s % 86400 / 3600
    val m = s % 3600 / 60
    return if (d > 0) "${d}d ${h}h" else if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun fmtDate(epoch: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epoch * 1000))

fun leftText(finish: Long, now: Long): String =
    if (finish <= now) "শেষ হয়েছে" else fmtLeft(finish - now)

fun progressColor(p: Float): Color = when {
    p >= 90f -> OkGreen
    p >= 60f -> WarnAmber
    else -> BadRed
}

fun sectionIcon(s: Section): ImageVector = when (s) {
    Section.DEFENSE -> Icons.Rounded.Shield
    Section.BUILDING -> Icons.Rounded.Apartment
    Section.TRAP -> Icons.Rounded.Warning
    Section.HERO -> Icons.Rounded.WorkspacePremium
    Section.PET -> Icons.Rounded.Pets
    Section.TROOP -> Icons.Rounded.Groups
    Section.SPELL -> Icons.Rounded.AutoAwesome
    Section.SIEGE -> Icons.Rounded.Construction
    Section.EQUIPMENT -> Icons.Rounded.Handyman
    Section.GUARDIAN -> Icons.Rounded.Security
}

/** Current time in seconds, refreshed every 30 s so countdowns stay live. */
@Composable
fun rememberNowSeconds(): State<Long> = produceState(System.currentTimeMillis() / 1000) {
    while (true) {
        delay(30_000)
        value = System.currentTimeMillis() / 1000
    }
}

// --------------------------------------------------------- animations
/** Starts at 0 and animates up to [target] (bars, rings and counters fill in on screen open). */
@Composable
fun rememberCountUp(target: Float, ms: Int = 900): Float {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(target) { t = target }
    return animateFloatAsState(t, tween(ms, easing = FastOutSlowInEasing), label = "countUp").value
}

/** Fade + slide-up entrance, staggered by [index]. Plays once per item. */
@Composable
fun Entrance(index: Int, content: @Composable () -> Unit) {
    var visible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(minOf(index, 6) * 40L)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(300, easing = FastOutSlowInEasing)) +
            slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 10 }
    ) { content() }
}

@Composable
fun PulseDot(color: Color = OkGreen) {
    val t = rememberInfiniteTransition(label = "pulse")
    val a by t.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alpha"
    )
    Box(Modifier.size(8.dp).clip(CircleShape).background(color.copy(alpha = a)))
}

@Composable
fun RefreshButton(busy: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        if (busy) {
            val t = rememberInfiniteTransition(label = "spin")
            val angle by t.animateFloat(
                initialValue = 0f, targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)), label = "angle"
            )
            Icon(Icons.Rounded.Refresh, "রিফ্রেশ", Modifier.rotate(angle))
        } else {
            Icon(Icons.Rounded.Refresh, "রিফ্রেশ")
        }
    }
}

@Composable
fun NavIcon(selected: Boolean, filled: ImageVector, outlined: ImageVector) {
    val scale by animateFloatAsState(
        if (selected) 1.18f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "navScale"
    )
    Icon(if (selected) filled else outlined, null, Modifier.scale(scale))
}

// --------------------------------------------------------- components
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    // Dark mode: depth comes from tone, not borders. Light mode: a hairline keeps white cards from floating away.
    val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = if (light) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

/** The one big card on a screen: gold-tinted gradient with a soft glow in the corner. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    val glow = cs.primary.copy(alpha = if (cs.background.luminance() > 0.5f) 0.18f else 0.22f)
    Box(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(cs.primaryContainer, cs.surfaceContainerHigh)))
            .background(Brush.radialGradient(listOf(glow, Color.Transparent), center = Offset(0f, 0f), radius = 700f))
    ) {
        Column(Modifier.padding(20.dp), content = content)
    }
}

/** Filter chip in the app's look: pill-shaped, no outline, gold-tinted when selected. */
@Composable
fun CocChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    FilterChip(
        selected = selected, onClick = onClick, label = label, leadingIcon = leadingIcon,
        shape = RoundedCornerShape(50), border = null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = cs.surfaceContainerHigh, labelColor = cs.onSurfaceVariant,
            selectedContainerColor = cs.primaryContainer, selectedLabelColor = cs.onPrimaryContainer,
            selectedLeadingIconColor = cs.onPrimaryContainer
        )
    )
}

@Composable
fun IconLabel(
    icon: ImageVector,
    text: String,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(20.dp), tint = tint)
        Spacer(Modifier.width(8.dp))
        Text(text, style = style)
    }
}

@Composable
fun ScreenTitle(icon: ImageVector, title: String, subtitle: String) {
    Row(Modifier.padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(44.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun Pill(
    text: String,
    bg: Color = MaterialTheme.colorScheme.primaryContainer,
    fg: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Surface(color = bg, contentColor = fg, shape = RoundedCornerShape(50)) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun AnimatedBar(percent: Float, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val v = rememberCountUp(percent.coerceIn(0f, 100f), 800)
    val c = progressColor(percent)
    Box(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
    ) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(v / 100f).clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(c.copy(alpha = 0.65f), c)))
        )
    }
}

@Composable
fun ProgressRing(percent: Float, diameter: Dp = 108.dp, stroke: Dp = 11.dp) {
    val v = rememberCountUp(percent.coerceIn(0f, 100f), 1100)
    val track = MaterialTheme.colorScheme.surfaceVariant
    val color = progressColor(percent)
    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val arcSize = Size(this.size.width - s, this.size.height - s)
            val topLeft = Offset(s / 2, s / 2)
            drawArc(track.copy(alpha = 0.6f), -90f, 360f, false, topLeft, arcSize, style = Stroke(s, cap = StrokeCap.Round))
            drawArc(
                Brush.linearGradient(listOf(color.copy(alpha = 0.6f), color)),
                -90f, 360f * v / 100f, false, topLeft, arcSize, style = Stroke(s, cap = StrokeCap.Round)
            )
        }
        Text("${"%.0f".format(v)}%", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun StatTile(icon: ImageVector, label: String, value: Int, modifier: Modifier = Modifier) {
    val v = rememberCountUp(value.toFloat(), 900).toInt()
    Surface(modifier, shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text("%,d".format(v), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val t = rememberInfiniteTransition(label = "float")
    val s by t.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "floatScale"
    )
    AppCard(padding = 24.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(72.dp).scale(s).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
fun ListRowSurface(highlight: Boolean = false, content: @Composable RowScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

@Composable
fun BoldText(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontWeight = FontWeight.SemiBold)
}
