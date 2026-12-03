package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CrmRole
import com.example.model.ReviewFeedbackDto
import com.example.model.SupportMessageDto
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatShortTimestamp
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState

@Composable
fun ChatAndReviewsScreen(
    uiState: CrmUiState,
    isWideScreen: Boolean,
    onSendChatReply: (String?, String, String) -> Unit,
    onMarkThreadRead: (String) -> Unit,
    onToggleReviewPublished: (ReviewFeedbackDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    val isSpecialist = uiState.preferences.role == CrmRole.SPECIALIST
    var activeTab by remember(isSpecialist) { mutableIntStateOf(if (isSpecialist) 1 else 0) }
    var selectedClientThread by remember { mutableStateOf<String?>(null) }

    // Group chat messages by client_name
    val threads = remember(uiState.supportMessages) {
        uiState.supportMessages
            .groupBy { it.clientName.ifBlank { "Клиент" } }
            .entries
            .sortedByDescending { (_, msgs) -> msgs.lastOrNull()?.createdAt.orEmpty() }
            .map { it.key to it.value }
    }

    val visibleReviews = remember(uiState.reviews, isSpecialist, uiState.preferences.selectedSpecialistName) {
        if (isSpecialist) {
            uiState.reviews.filter {
                it.specialistName.equals(uiState.preferences.selectedSpecialistName, ignoreCase = true)
            }
        } else {
            uiState.reviews
        }
    }

    if (selectedClientThread != null && !isWideScreen && activeTab == 0) {
        BackHandler { selectedClientThread = null }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("chat_reviews_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isSpecialist) {
                FilterChip(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    label = { Text("Чат поддержки (${uiState.unreadClientMessagesCount})") },
                    leadingIcon = { Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_support_chat")
                )
            }
            FilterChip(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                label = {
                    Text(
                        if (isSpecialist) "Мои отзывы (${visibleReviews.size})"
                        else "Отзывы (${visibleReviews.size})"
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.RateReview, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_reviews")
            )
        }

        if (activeTab == 0 && !isSpecialist) {
            if (threads.isEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Forum,
                            title = "Обращений в чате пока нет",
                            description = "Когда клиент напишет в поддержку из мобильного приложения «Кринж & Co», диалог мгновенно откроется здесь."
                        )
                    }
                    item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
                }
            } else if (isWideScreen) {
                val activeName = selectedClientThread ?: threads.first().first
                val activeMsgs = threads.firstOrNull { it.first == activeName }?.second.orEmpty()
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.width(300.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(threads, key = { it.first }) { (name, msgs) ->
                            ChatThreadItemCard(
                                clientName = name,
                                messages = msgs,
                                isSelected = name == activeName,
                                onClick = {
                                    selectedClientThread = name
                                    onMarkThreadRead(name)
                                }
                            )
                        }
                    }
                    ChatConversationPane(
                        clientName = activeName,
                        messages = activeMsgs,
                        showBackButton = false,
                        onBack = {},
                        onSendReply = { text ->
                            onSendChatReply(activeMsgs.firstOrNull()?.clientId, activeName, text)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                LegalDisclaimerFooter()
            } else {
                // Compact screen: either thread list or conversation view
                if (selectedClientThread == null) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(threads, key = { it.first }) { (name, msgs) ->
                            ChatThreadItemCard(
                                clientName = name,
                                messages = msgs,
                                isSelected = false,
                                onClick = {
                                    selectedClientThread = name
                                    onMarkThreadRead(name)
                                }
                            )
                        }
                        item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
                    }
                } else {
                    val activeName = selectedClientThread!!
                    val activeMsgs = threads.firstOrNull { it.first == activeName }?.second.orEmpty()
                    ChatConversationPane(
                        clientName = activeName,
                        messages = activeMsgs,
                        showBackButton = true,
                        onBack = { selectedClientThread = null },
                        onSendReply = { text ->
                            onSendChatReply(activeMsgs.firstOrNull()?.clientId, activeName, text)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            // Reviews Moderation Tab
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (visibleReviews.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.RateReview,
                            title = "Отзывов пока нет",
                            description = "Анкеты обратной связи после сессий и интенсивов будут отображаться здесь для модерации и публикации в приложении."
                        )
                    }
                } else {
                    items(visibleReviews, key = { it.id.ifBlank { "${it.clientName}_${it.createdAt}" } }) { review ->
                        SilkCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = review.clientName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Специалист: ${review.specialistName ?: "Центр Кринж & Co"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val rating = (review.rating ?: 5).coerceIn(1, 5)
                                    repeat(rating) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = ext.peach,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            if (!review.comment.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = if (review.isPublished == true) "Опубликован в приложении" else "На модерации",
                                    containerColor = if (review.isPublished == true) ext.sageContainer else ext.lavenderContainer,
                                    contentColor = if (review.isPublished == true) ext.sage else ext.lavender
                                )
                                if (!isSpecialist) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Показать клиентам",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Switch(
                                            checked = review.isPublished == true,
                                            onCheckedChange = { onToggleReviewPublished(review) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
            }
        }
    }
}

@Composable
private fun ChatThreadItemCard(
    clientName: String,
    messages: List<SupportMessageDto>,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalKrinzhColors.current
    val unread = messages.count { it.sender.equals("client", ignoreCase = true) && it.isRead != true }
    val lastMsg = messages.lastOrNull()

    SilkCard(
        containerColor = if (isSelected) ext.lavenderContainer else MaterialTheme.colorScheme.surface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = clientName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (unread > 0) {
                StatusPill(
                    text = "$unread нов.",
                    containerColor = ext.peach,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = lastMsg?.message.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = formatShortTimestamp(lastMsg?.createdAt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChatConversationPane(
    clientName: String,
    messages: List<SupportMessageDto>,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onSendReply: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    var draft by remember(clientName) { mutableStateOf("") }

    SilkCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "К списку диалогов")
                }
            }
            Column {
                Text(text = clientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Диалог техподдержки центра «Кринж & Co»",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id.ifBlank { "${it.sender}_${it.createdAt}_${it.message.hashCode()}" } }) { msg ->
                val isAdmin = msg.sender.equals("admin", ignoreCase = true)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isAdmin) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isAdmin) ext.lavenderContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (isAdmin) "CRM Кринж & Co" else msg.clientName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAdmin) ext.lavender else ext.sage,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = msg.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = formatShortTimestamp(msg.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Ответить клиенту…") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_reply_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendReply(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(ext.lavender)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.Send,
                    contentDescription = "Отправить ответ",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
