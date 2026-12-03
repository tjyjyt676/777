package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AnalyticsPeriod
import com.example.model.ClientSegment
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState

@Composable
fun AnalyticsScreen(
    uiState: CrmUiState,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    val snapshot = remember(uiState.bookings, uiState.clients, uiState.analyticsPeriod) {
        uiState.computeAnalytics()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("analytics_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Аналитика и статистика переходов",
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalyticsPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = uiState.analyticsPeriod == period,
                            onClick = { onSelectPeriod(period) },
                            label = { Text(period.label) },
                            modifier = Modifier.testTag("analytics_period_${period.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Summary Row
        item {
            SilkCard(containerColor = ext.lavenderContainer.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Записей за период (${uiState.analyticsPeriod.label.lowercase()})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${snapshot.totalBookings}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPill(
                            text = "Клиентов в базе: ${uiState.clients.size}",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = ext.lavender
                        )
                        Spacer(Modifier.height(6.dp))
                        StatusPill(
                            text = "Отзывов: ${uiState.reviews.size}",
                            containerColor = ext.sageContainer,
                            contentColor = ext.sage
                        )
                    }
                }
            }
        }

        // Segment Donut Chart (Women 40-59, Seniors 60+, Specialists 25-45)
        item {
            SilkCard {
                Text(
                    text = "Кто чаще всего записывается (сегменты аудитории)",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(14.dp))

                val segValues = listOf(
                    Triple(ClientSegment.WOMEN_40_59, snapshot.segmentCounts[ClientSegment.WOMEN_40_59] ?: 0, ext.lavender),
                    Triple(ClientSegment.SENIORS_60_PLUS, snapshot.segmentCounts[ClientSegment.SENIORS_60_PLUS] ?: 0, ext.sage),
                    Triple(ClientSegment.SPECIALISTS_25_45, snapshot.segmentCounts[ClientSegment.SPECIALISTS_25_45] ?: 0, ext.peach)
                )
                val totalSeg = segValues.sumOf { it.second }

                if (totalSeg == 0) {
                    Text(
                        text = "Данных по сегментам за выбранный период пока нет. Как только клиенты пройдут экспресс-тест или оформят бронь, график построится автоматически.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 22.dp.toPx()
                                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                                var startAngle = -90f
                                segValues.forEach { (_, count, color) ->
                                    if (count > 0) {
                                        val sweep = 360f * (count.toFloat() / totalSeg.toFloat())
                                        drawArc(
                                            color = color,
                                            startAngle = startAngle,
                                            sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                        startAngle += sweep
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$totalSeg",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "всего",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            segValues.forEach { (seg, count, color) ->
                                val pct = if (totalSeg > 0) (count * 100) / totalSeg else 0
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Column {
                                        Text(
                                            text = seg.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "$count зап. ($pct%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (snapshot.totalBookings == 0) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.BarChart,
                    title = "Графики ожидают записей",
                    description = "Статистика по специалистам, пиковым часам, программам и 12 турбазам рассчитывается автоматически по всем заявкам в CRM."
                )
            }
        } else {
            // Specialists Bar Chart
            item {
                HorizontalBarChartCard(
                    title = "Загрузка специалистов",
                    items = snapshot.specialistCounts,
                    barColor = ext.lavender
                )
            }

            // Peak Booking Hours
            item {
                HorizontalBarChartCard(
                    title = "Самое популярное время записи",
                    items = snapshot.peakHours,
                    barColor = ext.peach
                )
            }

            // Top Programs
            item {
                HorizontalBarChartCard(
                    title = "Востребованные программы",
                    items = snapshot.topPrograms,
                    barColor = ext.sage
                )
            }

            // Top Volgograd Camps
            item {
                HorizontalBarChartCard(
                    title = "Популярные турбазы Волгоградской области и Онлайн",
                    items = snapshot.topCamps,
                    barColor = ext.lavender
                )
            }
        }

        item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
    }
}

@Composable
private fun HorizontalBarChartCard(
    title: String,
    items: List<Pair<String, Int>>,
    barColor: Color
) {
    val maxVal = items.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    SilkCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            Text(
                text = "Нет данных за выбранный период",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.take(8).forEach { (label, count) ->
                    val fraction = count.toFloat() / maxVal.toFloat()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction.coerceIn(0.06f, 1f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}
