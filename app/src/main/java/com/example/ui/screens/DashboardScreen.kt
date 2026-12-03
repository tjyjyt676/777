package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CrmRole
import com.example.model.CrmSection
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRubles
import com.example.ui.components.formatShortTimestamp
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState

@Composable
fun DashboardScreen(
    uiState: CrmUiState,
    isWideScreen: Boolean,
    onNavigate: (CrmSection) -> Unit,
    onExportExcel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner with Warm Lavender Mist gradient
        item {
            SilkCard(
                contentPadding = PaddingValues(0.dp),
                borderColor = ext.lavender.copy(alpha = 0.28f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    ext.lavenderContainer,
                                    ext.peachContainer.copy(alpha = 0.7f),
                                    ext.sageContainer.copy(alpha = 0.65f)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = stringResource(R.string.local_db_active),
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                contentColor = ext.sage,
                                dotColor = ext.sage
                            )
                            if (uiState.unreadClientMessagesCount > 0) {
                                StatusPill(
                                    text = "${uiState.unreadClientMessagesCount} новых в чате",
                                    containerColor = ext.peach,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            }
                        }
                        Text(
                            text = if (uiState.preferences.role == CrmRole.MANAGER) {
                                "Операционная сводка менеджера"
                            } else {
                                "Сводка центра «Кринж & Co»"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Локальная CRM-база на устройстве: заявки, расписание врачей, 12 турбаз Волгоградской области, программы и товары ВК сохраняются мгновенно и работают офлайн.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // KPI Grid — Adaptive 2 or 4 columns
        item {
            val kpiRow1: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                KpiMetricCard(
                    title = "Новые заявки",
                    value = uiState.newBookingsCount.toString(),
                    subtitle = "Из приложения • ожидают обработки",
                    icon = Icons.Outlined.MarkEmailUnread,
                    accentColor = ext.lavender,
                    containerTint = ext.lavenderContainer,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Выручка (курсы)",
                    value = formatRubles(uiState.coursesRevenue),
                    subtitle = "Оплаченные программы без отмен",
                    icon = Icons.Outlined.AccountBalanceWallet,
                    accentColor = ext.sage,
                    containerTint = ext.sageContainer,
                    modifier = Modifier.weight(1f)
                )
            }
            val kpiRow2: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                KpiMetricCard(
                    title = "Продажи ВК",
                    value = formatRubles(uiState.vkRevenue),
                    subtitle = "${uiState.vkProducts.size} товаров синхронизировано",
                    icon = Icons.Outlined.ShoppingBag,
                    accentColor = ext.peach,
                    containerTint = ext.peachContainer,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Активные брони",
                    value = uiState.activeBookingsCount.toString(),
                    subtitle = "Отмены: ${uiState.cancelledBookingsCount} • Рассрочка 0%: ${uiState.installmentPendingCount}",
                    icon = Icons.Outlined.CalendarMonth,
                    accentColor = ext.lavender,
                    containerTint = ext.lavenderContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    kpiRow1()
                    kpiRow2()
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) { kpiRow1() }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) { kpiRow2() }
                }
            }
        }

        // Quick Actions Card
        item {
            SilkCard {
                Text(
                    text = "Быстрые действия",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onNavigate(CrmSection.BOOKINGS) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_bookings_button")
                    ) {
                        Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Заявки")
                    }
                    OutlinedButton(
                        onClick = { onNavigate(CrmSection.CALENDAR) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_calendar_button")
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Слоты")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.preferences.role == CrmRole.ADMIN) {
                        OutlinedButton(
                            onClick = { onNavigate(CrmSection.PUSH_STREAMS) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_push_button")
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Push / ВК")
                        }
                    }
                    OutlinedButton(
                        onClick = { onNavigate(CrmSection.CHAT_REVIEWS) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_chat_button")
                    ) {
                        Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Чат (${uiState.unreadClientMessagesCount})")
                    }
                }
                Spacer(Modifier.height(10.dp))
                val totalDbRows = uiState.bookings.size + uiState.clients.size +
                    uiState.courses.size + uiState.vkProducts.size +
                    uiState.specialistSlots.size + uiState.pushStreams.size +
                    uiState.reviews.size + uiState.supportMessages.size
                Button(
                    onClick = onExportExcel,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.sage,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_export_excel_button")
                ) {
                    Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Выгрузить всю БД в Excel (.xlsx • 8 листов, $totalDbRows зап.)")
                }
            }
        }

        // Latest Bookings Snapshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Последние заявки из приложения",
                    style = MaterialTheme.typography.titleLarge
                )
                if (uiState.cancelledBookingsCount > 0) {
                    StatusPill(
                        text = "Отмен: ${uiState.cancelledBookingsCount}",
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (uiState.bookings.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Timeline,
                    title = "Заявок пока нет",
                    description = "Как только клиент запишется на курс или выездной интенсив в мобильном приложении, заявка мгновенно появится здесь."
                ) {
                    Button(
                        onClick = { onNavigate(CrmSection.BOOKINGS) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.lavender)
                    ) {
                        Text("Перейти в воронку заявок")
                    }
                }
            }
        } else {
            items(uiState.bookings.take(5).size) { idx ->
                val booking = uiState.bookings[idx]
                SilkCard(onClick = { onNavigate(CrmSection.BOOKINGS) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = booking.clientName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = booking.programName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = booking.status ?: "новая",
                            containerColor = when (booking.status?.lowercase()) {
                                "отмена" -> MaterialTheme.colorScheme.errorContainer
                                "завершена" -> ext.sageContainer
                                else -> ext.lavenderContainer
                            },
                            contentColor = when (booking.status?.lowercase()) {
                                "отмена" -> MaterialTheme.colorScheme.error
                                "завершена" -> ext.sage
                                else -> ext.lavender
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${booking.locationCamp ?: "Онлайн"} • ${booking.bookingDate ?: "—"} ${booking.bookingTime ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatRubles(booking.programPrice),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.sage
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Специалист: ${booking.specialistName ?: "Не назначен"} • ${booking.paymentType ?: "—"} (${booking.paymentStatus ?: "—"}) • ${formatShortTimestamp(booking.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Legal Disclaimer at bottom of scrollable dashboard
        item {
            Spacer(Modifier.height(4.dp))
            LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp)))
        }
    }
}
