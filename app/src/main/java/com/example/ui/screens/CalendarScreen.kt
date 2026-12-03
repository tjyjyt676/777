package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BookingDto
import com.example.model.CrmReferenceData
import com.example.model.CrmRole
import com.example.model.SpecialistProfile
import com.example.model.SpecialistSlotDto
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(
    uiState: CrmUiState,
    onToggleSlotBlock: (String, String, String, SpecialistSlotDto?) -> Unit,
    onRescheduleBooking: (BookingDto, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    val isSpecialistMode = uiState.preferences.role == CrmRole.SPECIALIST

    val upcomingDates = remember {
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("dd MMM (EE)", Locale("ru", "RU"))
        List(14) { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            isoFmt.format(cal.time) to labelFmt.format(cal.time)
        }
    }

    var selectedDateIso by remember { mutableStateOf(upcomingDates.first().first) }
    var selectedSpecialist by remember(isSpecialistMode, uiState.preferences.selectedSpecialistName) {
        mutableStateOf(
            if (isSpecialistMode) uiState.preferences.selectedSpecialistName
            else CrmReferenceData.SPECIALISTS.first().name
        )
    }
    var bookingToReschedule by remember { mutableStateOf<BookingDto?>(null) }

    val specialistsToShow = if (isSpecialistMode) {
        CrmReferenceData.SPECIALISTS.filter { it.name == uiState.preferences.selectedSpecialistName }
    } else {
        CrmReferenceData.SPECIALISTS
    }

    val activeProfile: SpecialistProfile = CrmReferenceData.SPECIALISTS.firstOrNull {
        it.name == selectedSpecialist
    } ?: CrmReferenceData.SPECIALISTS.first()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("calendar_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isSpecialistMode) "Мой синхронизированный календарь" else "Единый календарь специалистов (1-в-1)",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Любая бронь клиента из приложения сразу закрывает слот здесь; блокировка или перенос в CRM мгновенно обновляется у клиентов.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Specialist Selector Chips (Admin / Manager can switch all specialists)
        if (!isSpecialistMode) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    specialistsToShow.forEach { spec ->
                        FilterChip(
                            selected = selectedSpecialist == spec.name,
                            onClick = { selectedSpecialist = spec.name },
                            label = { Text(spec.name) }
                        )
                    }
                }
            }
        }

        // Active Specialist Medical Profile Card
        item {
            val accent = when (activeProfile.accentIndex) {
                1 -> ext.sage
                2 -> ext.peach
                else -> ext.lavender
            }
            val accentBg = when (activeProfile.accentIndex) {
                1 -> ext.sageContainer
                2 -> ext.peachContainer
                else -> ext.lavenderContainer
            }
            SilkCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(accentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeProfile.initials,
                            style = MaterialTheme.typography.titleLarge,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = activeProfile.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.sage)
                            Text(
                                text = "${activeProfile.title} • Стаж ${activeProfile.experienceYears} лет",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.sage,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = activeProfile.education,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = activeProfile.specialization,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Date Strip Picker
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                upcomingDates.forEach { (iso, label) ->
                    val countForDay = uiState.bookings.count {
                        it.specialistName.equals(selectedSpecialist, ignoreCase = true) &&
                            it.bookingDate == iso &&
                            !it.status.equals("отмена", ignoreCase = true)
                    }
                    FilterChip(
                        selected = selectedDateIso == iso,
                        onClick = { selectedDateIso = iso },
                        label = {
                            Text(if (countForDay > 0) "$label • $countForDay" else label)
                        }
                    )
                }
            }
        }

        // Legend
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill("Свободно (нажмите чтобы закрыть)", ext.sageContainer, ext.sage)
                StatusPill("Занято клиентом (перенос)", ext.lavenderContainer, ext.lavender)
                StatusPill("Закрыто в CRM (открыть)", ext.peachContainer, ext.peach)
            }
        }

        // Hourly Slots for selected date & specialist
        item {
            val dayBookings = uiState.bookings.filter {
                it.specialistName.equals(selectedSpecialist, ignoreCase = true) &&
                    it.bookingDate == selectedDateIso &&
                    !it.status.equals("отмена", ignoreCase = true)
            }
            val dayBlockedSlots = uiState.specialistSlots.filter {
                it.specialistName.equals(selectedSpecialist, ignoreCase = true) &&
                    it.slotDate == selectedDateIso &&
                    it.isBlocked == true
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CrmReferenceData.DEFAULT_HOURS.forEach { hour ->
                    val matchedBooking = dayBookings.firstOrNull {
                        it.bookingTime?.startsWith(hour) == true
                    }
                    val matchedBlock = dayBlockedSlots.firstOrNull {
                        it.slotTime.startsWith(hour)
                    }

                    val cardBg = when {
                        matchedBooking != null -> ext.lavenderContainer.copy(alpha = 0.65f)
                        matchedBlock != null -> ext.peachContainer.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    SilkCard(
                        containerColor = cardBg,
                        onClick = {
                            if (matchedBooking != null) {
                                bookingToReschedule = matchedBooking
                            } else {
                                onToggleSlotBlock(selectedSpecialist, selectedDateIso, hour, matchedBlock)
                            }
                        },
                        modifier = Modifier.testTag("calendar_slot_$hour")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = hour,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Column {
                                    when {
                                        matchedBooking != null -> {
                                            Text(
                                                text = matchedBooking.clientName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${matchedBooking.programName} • ${matchedBooking.locationCamp ?: "Онлайн"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        matchedBlock != null -> {
                                            Text(
                                                text = "Слот закрыт в CRM",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ext.peach
                                            )
                                            Text(
                                                text = "Недоступен в приложении • Нажмите, чтобы открыть",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        else -> {
                                            Text(
                                                text = "Свободное окно",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ext.sage
                                            )
                                            Text(
                                                text = "Открыто в приложении • Нажмите, чтобы закрыть слот",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Icon(
                                imageVector = when {
                                    matchedBooking != null -> Icons.Outlined.Person
                                    matchedBlock != null -> Icons.Outlined.Block
                                    else -> Icons.Outlined.CheckCircle
                                },
                                contentDescription = null,
                                tint = when {
                                    matchedBooking != null -> ext.lavender
                                    matchedBlock != null -> ext.peach
                                    else -> ext.sage
                                }
                            )
                        }
                    }
                }
            }
        }

        item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
    }

    bookingToReschedule?.let { target ->
        var newDate by remember { mutableStateOf(target.bookingDate ?: selectedDateIso) }
        var newTime by remember { mutableStateOf(target.bookingTime ?: "14:00") }
        var newSpec by remember { mutableStateOf(target.specialistName ?: selectedSpecialist) }

        AlertDialog(
            onDismissRequest = { bookingToReschedule = null },
            shape = RoundedCornerShape(22.dp),
            title = { Text("Перенос записи: ${target.clientName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Программа: ${target.programName}\nЛокация: ${target.locationCamp ?: "Онлайн"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it },
                        label = { Text("Новая дата (ГГГГ-ММ-ДД)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTime,
                        onValueChange = { newTime = it },
                        label = { Text("Новое время (ЧЧ:ММ)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newSpec,
                        onValueChange = { newSpec = it },
                        label = { Text("Специалист") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRescheduleBooking(target, newDate.trim(), newTime.trim(), newSpec.trim())
                        bookingToReschedule = null
                    }
                ) {
                    Text("Сохранить перенос")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToReschedule = null }) { Text("Закрыть") }
            }
        )
    }
}
