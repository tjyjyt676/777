package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ViewColumn
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.local.LocalCrmRepository
import com.example.model.BookingDto
import com.example.model.BookingInsertDto
import com.example.model.ClientDto
import com.example.model.ClientSegment
import com.example.model.CrmReferenceData
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRubles
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class FunnelColumn(val title: String) {
    NEW("Новая из приложения"),
    AWAITING_PAYMENT("Ожидает оплату / Рассрочка 0%"),
    PAID("Оплачено"),
    COMPLETED("Завершено"),
    CANCELLED("Отменено")
}

private fun classifyBookingColumn(booking: BookingDto): FunnelColumn {
    val status = booking.status.orEmpty().lowercase()
    val pay = booking.paymentStatus.orEmpty().lowercase()
    return when {
        status == "отмена" || pay == "отменено" -> FunnelColumn.CANCELLED
        status == "завершена" -> FunnelColumn.COMPLETED
        pay == "оплачено" -> FunnelColumn.PAID
        status == "подтверждена" || status == "в работе" || booking.paymentType.orEmpty().contains("рассрочка", true) ->
            FunnelColumn.AWAITING_PAYMENT
        else -> FunnelColumn.NEW
    }
}

@Composable
fun BookingsScreen(
    uiState: CrmUiState,
    onCreateBooking: (BookingInsertDto) -> Unit,
    onUpdateBookingStatus: (BookingDto, String, String?) -> Unit,
    onCancelPaidBooking: (BookingDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    var isKanbanMode by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf<FunnelColumn?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var bookingToCancel by remember { mutableStateOf<BookingDto?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("bookings_screen")
    ) {
        // Toolbar: Kanban / List toggle + Create Booking button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isKanbanMode,
                    onClick = { isKanbanMode = true },
                    label = { Text("Канбан") },
                    leadingIcon = { Icon(Icons.Outlined.ViewColumn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("bookings_kanban_toggle")
                )
                FilterChip(
                    selected = !isKanbanMode,
                    onClick = { isKanbanMode = false },
                    label = { Text("Список") },
                    leadingIcon = { Icon(Icons.Outlined.ViewList, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("bookings_list_toggle")
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("bookings_add_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Новая бронь")
            }
        }

        if (uiState.bookings.isEmpty()) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.EventAvailable,
                        title = "Воронка заявок пуста",
                        description = "Создайте первую заявку вручную, чтобы отслеживать оплаты, рассрочку 0% и бронирования на 12 турбазах Волгоградской области."
                    ) {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Создать заявку (правило ≥ 24 ч)")
                        }
                    }
                }
                item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
            }
        } else if (isKanbanMode) {
            // Horizontal Kanban board across all 5 funnel stages
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FunnelColumn.entries.forEach { column ->
                    val columnBookings = uiState.bookings.filter { classifyBookingColumn(it) == column }
                    Column(
                        modifier = Modifier.width(320.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SilkCard(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            containerColor = when (column) {
                                FunnelColumn.NEW -> ext.lavenderContainer
                                FunnelColumn.AWAITING_PAYMENT -> ext.peachContainer
                                FunnelColumn.PAID -> ext.sageContainer
                                FunnelColumn.COMPLETED -> MaterialTheme.colorScheme.surfaceVariant
                                FunnelColumn.CANCELLED -> MaterialTheme.colorScheme.errorContainer
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = column.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = columnBookings.size.toString(),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(columnBookings, key = { it.id.ifBlank { "${it.clientName}_${it.createdAt}" } }) { booking ->
                                BookingFunnelCard(
                                    booking = booking,
                                    client = uiState.findClientForBooking(booking),
                                    onUpdateStatus = onUpdateBookingStatus,
                                    onRequestCancel = { bookingToCancel = booking }
                                )
                            }
                        }
                    }
                }
            }
            LegalDisclaimerFooter()
        } else {
            // Filterable List mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("Все (${uiState.bookings.size})") },
                    leadingIcon = { Icon(Icons.Outlined.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FunnelColumn.entries.forEach { col ->
                    val count = uiState.bookings.count { classifyBookingColumn(it) == col }
                    FilterChip(
                        selected = selectedFilter == col,
                        onClick = { selectedFilter = col },
                        label = { Text("${col.title} ($count)") }
                    )
                }
            }

            val visibleList = if (selectedFilter == null) uiState.bookings
            else uiState.bookings.filter { classifyBookingColumn(it) == selectedFilter }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visibleList, key = { it.id.ifBlank { "${it.clientName}_${it.createdAt}" } }) { booking ->
                    BookingFunnelCard(
                        booking = booking,
                        client = uiState.findClientForBooking(booking),
                        onUpdateStatus = onUpdateBookingStatus,
                        onRequestCancel = { bookingToCancel = booking }
                    )
                }
                item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
            }
        }
    }

    if (showCreateDialog) {
        CreateBookingDialog(
            courses = uiState.courses.map { it.title to it.price }
                .ifEmpty { CrmReferenceData.DEFAULT_COURSES.map { it.title to it.price } },
            onDismiss = { showCreateDialog = false },
            onSubmit = {
                onCreateBooking(it)
                showCreateDialog = false
            }
        )
    }

    bookingToCancel?.let { target ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            shape = RoundedCornerShape(22.dp),
            title = { Text("Отменить оплаченное занятие?") },
            text = {
                Text(
                    "Клиент: ${target.clientName}\nПрограмма: ${target.programName} (${formatRubles(target.programPrice)})\n\n" +
                        "Статус заявки перейдёт в «Отменено», оплата будет отмечена как возврат/отмена, а статистика выручки мгновенно пересчитается и синхронизируется с приложением."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelPaidBooking(target)
                        bookingToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_cancel_booking_button")
                ) {
                    Text("Оформить отмену")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) { Text("Назад") }
            }
        )
    }
}

@Composable
private fun BookingFunnelCard(
    booking: BookingDto,
    client: ClientDto?,
    onUpdateStatus: (BookingDto, String, String?) -> Unit,
    onRequestCancel: () -> Unit
) {
    val ext = LocalKrinzhColors.current
    val segment = ClientSegment.fromCode(client?.segment)
    val rule24hOk = LocalCrmRepository.isAtLeast24HoursAhead(booking.bookingDate, booking.bookingTime)
    val isCancelled = booking.status.equals("отмена", ignoreCase = true) ||
        booking.paymentStatus.equals("отменено", ignoreCase = true)
    val isPaid = booking.paymentStatus.equals("оплачено", ignoreCase = true)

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
                if (!booking.clientPhone.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = booking.clientPhone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text(
                text = formatRubles(booking.programPrice),
                style = MaterialTheme.typography.titleMedium,
                color = if (isCancelled) MaterialTheme.colorScheme.error else ext.sage,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = booking.programName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))

        // Badges: Segment, Test Score, 152-FZ PDn Consent, 24h Rule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusPill(
                text = segment.shortLabel,
                containerColor = ext.lavenderContainer,
                contentColor = ext.lavender
            )
            if (client?.testScore != null) {
                StatusPill(
                    text = "Тест: ${client.testScore} б.",
                    containerColor = ext.peachContainer,
                    contentColor = ext.peach
                )
            }
            val pdnSigned = client?.pdnConsentSigned == true
            StatusPill(
                text = if (pdnSigned) "152-ФЗ ✓" else "152-ФЗ: проверка",
                containerColor = if (pdnSigned) ext.sageContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (pdnSigned) ext.sage else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (rule24hOk != null) {
                StatusPill(
                    text = if (rule24hOk) "≥ 24ч ✓" else "< 24ч!",
                    containerColor = if (rule24hOk) ext.sageContainer else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (rule24hOk) ext.sage else MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.lavender)
            Text(
                text = booking.locationCamp ?: "Онлайн",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.sage)
            Text(
                text = "${booking.bookingDate ?: "Дата не указана"} • ${booking.bookingTime ?: "—"} • ${booking.specialistName ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.peach)
            Text(
                text = "${booking.paymentType ?: "полная оплата"} • Статус оплаты: ${booking.paymentStatus ?: "ожидает"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!isCancelled) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isPaid) {
                    Button(
                        onClick = { onUpdateStatus(booking, "подтверждена", "оплачено") },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Оплачено")
                    }
                } else if (!booking.status.equals("завершена", ignoreCase = true)) {
                    Button(
                        onClick = { onUpdateStatus(booking, "завершена", "оплачено") },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.sage),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Завершить")
                    }
                }

                OutlinedButton(
                    onClick = onRequestCancel,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Outlined.Cancel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Отмена", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun CreateBookingDialog(
    courses: List<Pair<String, Int>>,
    onDismiss: () -> Unit,
    onSubmit: (BookingInsertDto) -> Unit
) {
    val defaultDate = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 2) // Default +48h to satisfy >=24h rule
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var selectedProgram by remember { mutableStateOf(courses.first()) }
    var selectedCamp by remember { mutableStateOf(CrmReferenceData.VOLGOGRAD_CAMPS.first()) }
    var selectedSpecialist by remember { mutableStateOf(CrmReferenceData.SPECIALISTS.first().name) }
    var selectedPaymentType by remember { mutableStateOf(CrmReferenceData.PAYMENT_TYPES.first()) }
    var bookingDate by remember { mutableStateOf(defaultDate) }
    var bookingTime by remember { mutableStateOf("14:00") }

    var progMenu by remember { mutableStateOf(false) }
    var campMenu by remember { mutableStateOf(false) }
    var specMenu by remember { mutableStateOf(false) }

    val phoneValid = clientPhone.length == 11

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Новая заявка (правило ≥ 24 часа)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("ФИО клиента") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { input ->
                        clientPhone = input.filter { it.isDigit() }.take(11)
                    },
                    label = { Text("Телефон (только 11 цифр)") },
                    placeholder = { Text("89001234567") },
                    supportingText = {
                        Text(
                            if (phoneValid) "✓ Введено ровно 11 цифр"
                            else "Введите ровно 11 цифр (${clientPhone.length}/11)"
                        )
                    },
                    isError = clientPhone.isNotEmpty() && !phoneValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crm_booking_phone_input")
                )

                // Program dropdown
                Column {
                    OutlinedButton(
                        onClick = { progMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("${selectedProgram.first} (${formatRubles(selectedProgram.second)})")
                    }
                    DropdownMenu(expanded = progMenu, onDismissRequest = { progMenu = false }) {
                        courses.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.first} — ${formatRubles(item.second)}") },
                                onClick = {
                                    selectedProgram = item
                                    progMenu = false
                                }
                            )
                        }
                    }
                }

                // Location / 12 Volgograd camps dropdown
                Column {
                    OutlinedButton(
                        onClick = { campMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Локация: $selectedCamp")
                    }
                    DropdownMenu(expanded = campMenu, onDismissRequest = { campMenu = false }) {
                        CrmReferenceData.VOLGOGRAD_CAMPS.forEach { camp ->
                            DropdownMenuItem(
                                text = { Text(camp) },
                                onClick = {
                                    selectedCamp = camp
                                    campMenu = false
                                }
                            )
                        }
                    }
                }

                // Specialist dropdown
                Column {
                    OutlinedButton(
                        onClick = { specMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Специалист: $selectedSpecialist")
                    }
                    DropdownMenu(expanded = specMenu, onDismissRequest = { specMenu = false }) {
                        CrmReferenceData.SPECIALISTS.forEach { spec ->
                            DropdownMenuItem(
                                text = { Text("${spec.name} (${spec.title})") },
                                onClick = {
                                    selectedSpecialist = spec.name
                                    specMenu = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CrmReferenceData.PAYMENT_TYPES.forEach { type ->
                        FilterChip(
                            selected = selectedPaymentType == type,
                            onClick = { selectedPaymentType = type },
                            label = { Text(type) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bookingDate,
                        onValueChange = { bookingDate = it },
                        label = { Text("Дата (ГГГГ-ММ-ДД)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bookingTime,
                        onValueChange = { bookingTime = it },
                        label = { Text("Время") },
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (clientName.isNotBlank() && phoneValid) {
                        onSubmit(
                            BookingInsertDto(
                                clientName = clientName.trim(),
                                clientPhone = clientPhone,
                                programName = selectedProgram.first,
                                programPrice = selectedProgram.second,
                                paymentType = selectedPaymentType,
                                paymentStatus = "ожидает",
                                locationCamp = selectedCamp,
                                specialistName = selectedSpecialist,
                                bookingDate = bookingDate.trim(),
                                bookingTime = bookingTime.trim(),
                                status = "новая"
                            )
                        )
                    }
                },
                enabled = clientName.isNotBlank() && phoneValid
            ) {
                Text("Создать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
