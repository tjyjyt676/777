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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ClientSegment
import com.example.model.CrmReferenceData
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState

@Composable
fun SpecialistCabinetScreen(
    uiState: CrmUiState,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    val specialistName = uiState.preferences.selectedSpecialistName
    val profile = remember(specialistName) {
        CrmReferenceData.SPECIALISTS.firstOrNull { it.name == specialistName }
            ?: CrmReferenceData.SPECIALISTS.first()
    }

    val myBookings = remember(uiState.bookings, specialistName) {
        uiState.bookings.filter {
            it.specialistName.equals(specialistName, ignoreCase = true) &&
                !it.status.equals("отмена", ignoreCase = true)
        }
    }

    val myReviews = remember(uiState.reviews, specialistName) {
        uiState.reviews.filter {
            it.specialistName.equals(specialistName, ignoreCase = true)
        }
    }

    val avgRating = remember(myReviews) {
        if (myReviews.isEmpty()) 0.0
        else myReviews.mapNotNull { it.rating }.average()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("specialist_cabinet_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Specialist Header Profile
        item {
            SilkCard(containerColor = ext.sageContainer.copy(alpha = 0.5f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(ext.sage),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.initials,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.sage)
                            Text(
                                text = "${profile.title} • Стаж ${profile.experienceYears} лет",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.sage,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = profile.education,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = "Мои записи: ${myBookings.size}",
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = ext.lavender
                    )
                    StatusPill(
                        text = if (myReviews.isEmpty()) "Отзывы: 0" else "Рейтинг: ${"%.1f".format(avgRating)} ★ (${myReviews.size})",
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = ext.peach
                    )
                }
            }
        }

        // Specialist's Assigned Clients (Express-test score + "4-7-8" Sleep Diary progress)
        item {
            Text(
                text = "Мои записанные клиенты и дневник «4–7–8»",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (myBookings.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Psychology,
                    title = "Записанных клиентов пока нет",
                    description = "Здесь отображаются только клиенты, записанные к специалисту $specialistName: их баллы экспресс-теста истощения нервной системы и прогресс дневника гигиены сна «4–7–8»."
                )
            }
        } else {
            items(myBookings, key = { it.id.ifBlank { "${it.clientName}_${it.bookingDate}" } }) { booking ->
                val client = uiState.findClientForBooking(booking)
                val testScore = client?.testScore ?: 0
                val diaryProgress = (client?.sleepDiaryProgress ?: 0).coerceIn(0, 100)
                val segment = ClientSegment.fromCode(client?.segment)

                SilkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = booking.clientName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${booking.programName} • ${booking.bookingDate ?: "—"} ${booking.bookingTime ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = segment.shortLabel,
                            containerColor = ext.lavenderContainer,
                            contentColor = ext.lavender
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Express Test of Nervous System Exhaustion
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, tint = ext.peach, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Экспресс-тест истощения НС",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        StatusPill(
                            text = "$testScore баллов",
                            containerColor = if (testScore >= 70) MaterialTheme.colorScheme.errorContainer else ext.peachContainer,
                            contentColor = if (testScore >= 70) MaterialTheme.colorScheme.error else ext.peach
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Sleep Hygiene Diary "4-7-8" Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Nightlight, contentDescription = null, tint = ext.sage, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Дневник гигиены сна «4–7–8»",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "$diaryProgress%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.sage,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { diaryProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = ext.sage,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    if (!client?.recommendedTariff.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Рекомендованный тариф: ${client?.recommendedTariff}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Personal Session Reviews
        item {
            Text(
                text = "Отзывы о моих сессиях (${myReviews.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (myReviews.isEmpty()) {
            item {
                SilkCard {
                    Text(
                        text = "Новые отзывы клиентов после ваших сессий появятся здесь автоматически.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(myReviews, key = { it.id.ifBlank { "${it.clientName}_${it.createdAt}" } }) { review ->
                SilkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(review.clientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row {
                            repeat((review.rating ?: 5).coerceIn(1, 5)) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = ext.peach, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(review.comment.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
    }
}
