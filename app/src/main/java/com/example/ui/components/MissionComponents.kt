package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHigh
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SteelMuted
import java.util.Locale

@Composable
fun TacticalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = NavyBorder,
    backgroundColor: Color = NavySurfaceElevated,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp
        ) { content() }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp
        ) { content() }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = GoldAccent,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .background(accentColor, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun CompletionRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = NavySurfaceHigh,
    progressColor: Color = OlivePrimary,
    centerLabel: String = "${(progress * 100).toInt()}%"
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "ring"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(progressColor, GoldAccent, progressColor)),
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = stroke
            )
        }
        Text(
            text = centerLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WeeklyDistanceBarChart(
    dayValues: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val maxVal = (dayValues.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            val count = dayValues.size.coerceAtLeast(1)
            val gap = size.width / (count * 2.4f)
            val barWidth = (size.width - gap * (count + 1)) / count
            val maxBarH = size.height - 20f

            // Horizontal guide lines
            for (i in 0..2) {
                val y = (maxBarH / 2f) * i + 10f
                drawLine(
                    color = NavyBorder.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f
                )
            }

            dayValues.forEachIndexed { idx, (_, km) ->
                val x = gap + idx * (barWidth + gap)
                val h = ((km / maxVal) * maxBarH).toFloat().coerceAtLeast(if (km > 0) 8f else 4f)
                val top = size.height - h
                val color = when {
                    idx == count - 1 && km > 0 -> GoldAccent
                    km > 0 -> OlivePrimary
                    else -> NavySurfaceHigh
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, top),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            dayValues.forEach { (label, km) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (km > 0) String.format(Locale.US, "%.1f", km) else "-",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (km > 0) OlivePrimary else SteelMuted
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelMuted
                    )
                }
            }
        }
    }
}

@Composable
fun GpsRouteCanvas(
    points: List<Pair<Double, Double>>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(NavySurface, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            // Subtle tactical radar grid
            val step = 4
            for (i in 0..step) {
                val y = size.height * (i / step.toFloat())
                val x = size.width * (i / step.toFloat())
                drawLine(NavyBorder.copy(alpha = 0.35f), Offset(0f, y), Offset(size.width, y), 1f)
                drawLine(NavyBorder.copy(alpha = 0.35f), Offset(x, 0f), Offset(x, size.height), 1f)
            }

            if (points.size >= 2) {
                val minLat = points.minOf { it.first }
                val maxLat = points.maxOf { it.first }
                val minLng = points.minOf { it.second }
                val maxLng = points.maxOf { it.second }
                val latSpan = (maxLat - minLat).coerceAtLeast(0.0002)
                val lngSpan = (maxLng - minLng).coerceAtLeast(0.0002)

                fun mapOffset(p: Pair<Double, Double>): Offset {
                    val x = ((p.second - minLng) / lngSpan * size.width).toFloat()
                    val y = (size.height - ((p.first - minLat) / latSpan * size.height)).toFloat()
                    return Offset(x, y)
                }

                val path = Path()
                points.forEachIndexed { i, p ->
                    val off = mapOffset(p)
                    if (i == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                drawPath(
                    path = path,
                    color = OlivePrimary,
                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                val startOff = mapOffset(points.first())
                val endOff = mapOffset(points.last())
                drawCircle(color = GoldAccent, radius = 9f, center = startOff)
                drawCircle(color = OlivePrimary, radius = 11f, center = endOff)
                drawCircle(color = ObsidianBlack, radius = 4f, center = endOff)
            }
        }
        if (points.size < 2) {
            Text(
                text = "GPS ROUTE • READY",
                style = MaterialTheme.typography.labelSmall,
                color = SteelMuted,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    TacticalCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(NavySurfaceHigh, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = SteelMuted, modifier = Modifier.size(26.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = SteelMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    retryLabel: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SignalRed.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = SignalRed)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            if (retryLabel != null && onRetry != null) {
                Surface(
                    onClick = onRetry,
                    color = SignalRed,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = retryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AiCoachQuickChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = GoldAccent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = GoldAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatMiniTile(
    label: String,
    value: String,
    accent: Color = OlivePrimary,
    modifier: Modifier = Modifier
) {
    TacticalCard(modifier = modifier, backgroundColor = NavySurface) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SteelMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
