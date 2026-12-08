package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandLavenderPill
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.GridLineSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

data class TrendPoint(
    val isoDate: String,
    val label: String,
    val count: Int
)

data class BarDatum(
    val label: String,
    val count: Int,
    val color: Color = BrandViolet
)

/**
 * Smooth cubic Bezier area spline chart matching "Tren Kehadiran 7 Hari" in the uploaded screenshot.
 */
@Composable
fun AttendanceTrendChartCard(
    points: List<TrendPoint>,
    title: String = "Tren Kehadiran 7 Hari",
    subtitle: String = "Jumlah presensi masuk per hari",
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(points) { mutableStateOf<Int?>(null) }

    HadirQuCard(modifier = modifier.fillMaxWidth(), contentPadding = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            val active = selectedIdx?.let { points.getOrNull(it) }
            if (active != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandLavenderPill
                ) {
                    Text(
                        text = "${active.label}: ${active.count} masuk",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrandViolet,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (points.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada data presensi 7 hari terakhir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        } else {
            val rawMax = points.maxOf { it.count }
            val step = when {
                rawMax <= 6 -> 1
                rawMax <= 12 -> 2
                rawMax <= 30 -> 5
                rawMax <= 60 -> 10
                else -> ceil(rawMax / 6f).toInt()
            }
            val yMax = max(6, ceil(rawMax.toFloat() / step).toInt() * step)
            val tickCount = (yMax / step).coerceIn(2, 6)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                // Y-Axis integer labels
                Column(
                    modifier = Modifier
                        .height(166.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    for (i in tickCount downTo 0) {
                        val v = (yMax * i) / tickCount
                        Text(
                            text = v.toString(),
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(points) {
                                    detectTapGestures { offset ->
                                        if (points.size == 1) {
                                            selectedIdx = 0
                                            return@detectTapGestures
                                        }
                                        val padX = 12.dp.toPx()
                                        val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                                        var nearest = 0
                                        var bestDist = Float.MAX_VALUE
                                        points.indices.forEach { i ->
                                            val px = padX + (usableW * i / (points.size - 1))
                                            val d = abs(offset.x - px)
                                            if (d < bestDist) {
                                                bestDist = d
                                                nearest = i
                                            }
                                        }
                                        selectedIdx = if (selectedIdx == nearest) null else nearest
                                    }
                                }
                        ) {
                            val padX = 10.dp.toPx()
                            val padTop = 8.dp.toPx()
                            val padBottom = 8.dp.toPx()
                            val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                            val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

                            // Horizontal gridlines
                            for (i in 0..tickCount) {
                                val y = padTop + chartH * i / tickCount
                                drawLine(
                                    color = GridLineSoft,
                                    start = Offset(padX, y),
                                    end = Offset(size.width - padX, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            val coords = points.mapIndexed { idx, p ->
                                val x = if (points.size == 1) {
                                    padX + chartW / 2f
                                } else {
                                    padX + chartW * idx / (points.size - 1)
                                }
                                val ratio = (p.count.toFloat() / yMax.toFloat()).coerceIn(0f, 1f)
                                val y = padTop + chartH * (1f - ratio)
                                Offset(x, y)
                            }

                            // Smooth monotone-like cubic Bezier path
                            val linePath = Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                for (i in 0 until coords.lastIndex) {
                                    val p0 = coords[i]
                                    val p1 = coords[i + 1]
                                    val midX = (p0.x + p1.x) / 2f
                                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                                }
                            }

                            // Vertical lavender area fill
                            val bottomY = padTop + chartH
                            val fillPath = Path().apply {
                                addPath(linePath)
                                lineTo(coords.last().x, bottomY)
                                lineTo(coords.first().x, bottomY)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        BrandViolet.copy(alpha = 0.24f),
                                        BrandViolet.copy(alpha = 0.03f)
                                    ),
                                    startY = padTop,
                                    endY = bottomY
                                )
                            )

                            // Violet spline stroke
                            drawPath(
                                path = linePath,
                                color = BrandViolet,
                                style = Stroke(
                                    width = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            // Hollow white points with violet outline
                            coords.forEachIndexed { idx, pt ->
                                val isSel = selectedIdx == idx
                                if (isSel) {
                                    drawCircle(
                                        color = BrandViolet.copy(alpha = 0.18f),
                                        radius = 10.dp.toPx(),
                                        center = pt
                                    )
                                }
                                drawCircle(
                                    color = Color.White,
                                    radius = if (isSel) 5.dp.toPx() else 4.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = BrandViolet,
                                    radius = if (isSel) 5.dp.toPx() else 4.dp.toPx(),
                                    center = pt,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // X-axis date labels (DD/MM)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        points.forEachIndexed { idx, pt ->
                            Text(
                                text = pt.label,
                                fontSize = 10.sp,
                                color = if (selectedIdx == idx) BrandViolet else InkMuted,
                                fontWeight = if (selectedIdx == idx) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Rounded-top vertical bar chart matching "Anggota per Group" in the uploaded screenshot.
 */
@Composable
fun RoundedBarChartCard(
    bars: List<BarDatum>,
    title: String,
    subtitle: String,
    emptyText: String = "Belum ada data untuk ditampilkan.",
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(bars) { mutableStateOf<Int?>(null) }

    HadirQuCard(modifier = modifier.fillMaxWidth(), contentPadding = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            val active = selectedIdx?.let { bars.getOrNull(it) }
            if (active != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandLavenderPill
                ) {
                    Text(
                        text = "${active.count}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrandViolet,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (bars.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        } else {
            val rawMax = bars.maxOf { it.count }
            val step = when {
                rawMax <= 6 -> 1
                rawMax <= 12 -> 2
                rawMax <= 30 -> 5
                rawMax <= 60 -> 10
                else -> ceil(rawMax / 6f).toInt()
            }
            val yMax = max(6, ceil(rawMax.toFloat() / step).toInt() * step)
            val tickCount = (yMax / step).coerceIn(2, 6)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(204.dp)
            ) {
                Column(
                    modifier = Modifier
                        .height(166.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    for (i in tickCount downTo 0) {
                        val v = (yMax * i) / tickCount
                        Text(
                            text = v.toString(),
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                            .pointerInput(bars) {
                                detectTapGestures { offset ->
                                    val slotW = size.width.toFloat() / bars.size.coerceAtLeast(1)
                                    val idx = (offset.x / slotW).toInt().coerceIn(0, bars.lastIndex)
                                    selectedIdx = if (selectedIdx == idx) null else idx
                                }
                            }
                    ) {
                        val padTop = 8.dp.toPx()
                        val padBottom = 4.dp.toPx()
                        val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

                        for (i in 0..tickCount) {
                            val y = padTop + chartH * i / tickCount
                            drawLine(
                                color = GridLineSoft,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val slotW = size.width / bars.size
                        val barW = (slotW * 0.44f).coerceIn(18.dp.toPx(), 42.dp.toPx())
                        val radius = 8.dp.toPx()

                        bars.forEachIndexed { idx, datum ->
                            if (datum.count > 0) {
                                val ratio = (datum.count.toFloat() / yMax.toFloat()).coerceIn(0f, 1f)
                                val barH = (chartH * ratio).coerceAtLeast(4.dp.toPx())
                                val left = slotW * idx + (slotW - barW) / 2f
                                val top = padTop + chartH - barH
                                val isSelected = selectedIdx == idx
                                drawRoundRect(
                                    color = if (selectedIdx == null || isSelected) {
                                        datum.color
                                    } else {
                                        datum.color.copy(alpha = 0.45f)
                                    },
                                    topLeft = Offset(left, top),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(radius, radius)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        bars.forEachIndexed { idx, datum ->
                            Text(
                                text = datum.label,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                color = if (selectedIdx == idx) BrandViolet else InkMuted,
                                fontWeight = if (selectedIdx == idx) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
