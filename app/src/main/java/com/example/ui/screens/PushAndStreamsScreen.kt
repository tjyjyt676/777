package com.example.ui.screens

import android.content.Intent
import android.provider.CalendarContract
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ClientSegment
import com.example.model.CrmReferenceData
import com.example.model.PushStreamDto
import com.example.model.PushStreamInsertDto
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PushAndStreamsScreen(
    uiState: CrmUiState,
    onSendPush: (PushStreamInsertDto) -> Unit,
    onDeletePush: (PushStreamDto) -> Unit,
    onToggleSoundAlerts: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    val context = LocalContext.current
    val defaultDate = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var vkStreamUrl by remember { mutableStateOf(CrmReferenceData.VK_COMMUNITY_URL) }
    var eventDate by remember { mutableStateOf(defaultDate) }
    var eventTime by remember { mutableStateOf("19:00") }
    var targetSegment by remember { mutableStateOf("ALL") }

    val segmentOptions = listOf(
        "ALL" to "Вся аудитория",
        ClientSegment.WOMEN_40_59.code to ClientSegment.WOMEN_40_59.label,
        ClientSegment.SENIORS_60_PLUS.code to ClientSegment.SENIORS_60_PLUS.label,
        ClientSegment.SPECIALISTS_25_45.code to ClientSegment.SPECIALISTS_25_45.label
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("push_streams_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin Alert Settings
        item {
            SilkCard(containerColor = ext.sageContainer.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = ext.sage)
                            Text(
                                text = "Звуковые и системные алерты админа",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Мгновенный сигнал и системное уведомление при поступлении новой заявки или сообщения клиента.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.preferences.soundAlertsEnabled,
                        onCheckedChange = onToggleSoundAlerts,
                        modifier = Modifier.testTag("admin_sound_alerts_switch")
                    )
                }
            }
        }

        // Composer Form
        item {
            SilkCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.Campaign, contentDescription = null, tint = ext.lavender)
                    Text(
                        text = "Создать Push-уведомление и эфир ВК",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Создавайте анонсы прямых эфиров ВК и уведомления по сегментам аудитории с добавлением события в календарь.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок Push") },
                    placeholder = { Text("Прямой эфир: как остановить прокрастинацию сна") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("push_title_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Текст уведомления") },
                    placeholder = { Text("Разбираем технику «4–7–8» с врачом-сомнологом в прямом эфире ВК…") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("push_message_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = vkStreamUrl,
                    onValueChange = { vkStreamUrl = it },
                    label = { Text("Ссылка на трансляцию ВК") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = eventDate,
                        onValueChange = { eventDate = it },
                        label = { Text("Дата эфира") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = eventTime,
                        onValueChange = { eventTime = it },
                        label = { Text("Время") },
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Целевой сегмент аудитории:",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    segmentOptions.forEach { (code, label) ->
                        FilterChip(
                            selected = targetSegment == code,
                            onClick = { targetSegment = code },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSendPush(
                            PushStreamInsertDto(
                                title = title.trim(),
                                message = message.trim(),
                                vkStreamUrl = vkStreamUrl.trim().ifBlank { CrmReferenceData.VK_COMMUNITY_URL },
                                eventDate = eventDate.trim(),
                                eventTime = eventTime.trim(),
                                targetSegment = targetSegment,
                                isActive = true
                            )
                        )
                        title = ""
                        message = ""
                    },
                    enabled = title.isNotBlank() && message.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_push_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Создать и отправить Push")
                }
            }
        }

        // Sent Pushes & Scheduled VK Streams List
        item {
            Text(
                text = "Активные Push-рассылки и эфиры (${uiState.pushStreams.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (uiState.pushStreams.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Videocam,
                    title = "Рассылок пока нет",
                    description = "Отправьте первый анонс эфира ВК или напоминание о гигиене сна — оно мгновенно синхронизируется с клиентским приложением."
                )
            }
        } else {
            items(uiState.pushStreams, key = { it.id.ifBlank { it.title } }) { item ->
                SilkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.message.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeletePush(item) }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "Удалить рассылку",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "${item.eventDate ?: "—"} ${item.eventTime ?: ""}",
                            containerColor = ext.lavenderContainer,
                            contentColor = ext.lavender
                        )
                        StatusPill(
                            text = item.targetSegment ?: "ALL",
                            containerColor = ext.peachContainer,
                            contentColor = ext.peach
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                data = CalendarContract.Events.CONTENT_URI
                                putExtra(CalendarContract.Events.TITLE, "Эфир Кринж & Co: ${item.title}")
                                putExtra(
                                    CalendarContract.Events.DESCRIPTION,
                                    "${item.message.orEmpty()}\nСсылка ВК: ${item.vkStreamUrl.orEmpty()}"
                                )
                            }
                            runCatching { context.startActivity(calIntent) }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Добавить эфир в календарь")
                    }
                }
            }
        }

        item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
    }
}
