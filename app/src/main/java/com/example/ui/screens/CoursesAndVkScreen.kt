package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.CourseDto
import com.example.model.CourseInsertDto
import com.example.model.CrmReferenceData
import com.example.model.VkProductDto
import com.example.model.VkProductInsertDto
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LegalDisclaimerFooter
import com.example.ui.components.SilkCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRubles
import com.example.ui.theme.LocalKrinzhColors
import com.example.viewmodel.CrmUiState

@Composable
fun CoursesAndVkScreen(
    uiState: CrmUiState,
    onCreateCourse: (CourseInsertDto) -> Unit,
    onToggleCourseActive: (CourseDto) -> Unit,
    onSeedDefaultCourses: () -> Unit,
    onCreateVkProduct: (VkProductInsertDto) -> Unit,
    onToggleVkProductStock: (VkProductDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalKrinzhColors.current
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Courses, 1 = VK Products
    var showAddCourseDialog by remember { mutableStateOf(false) }
    var showAddVkDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("courses_vk_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    label = { Text("Программы (${uiState.courses.size})") },
                    leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_courses")
                )
                FilterChip(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    label = { Text("Товары ВК (${uiState.vkProducts.size})") },
                    leadingIcon = { Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_vk_products")
                )
            }
            Button(
                onClick = { if (activeTab == 0) showAddCourseDialog = true else showAddVkDialog = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_catalog_item_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Добавить")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeTab == 0) {
                item {
                    SilkCard(containerColor = ext.lavenderContainer.copy(alpha = 0.55f)) {
                        Text(
                            text = "Конструктор курсов и интенсивов",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Все добавленные или обновлённые программы сразу публикуются в каталоге клиентского приложения «Кринж & Co».",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.courses.isEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onSeedDefaultCourses,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("seed_default_courses_button")
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Загрузить 3 базовые программы (14 / 28 / 48 тыс. ₽)")
                            }
                        }
                    }
                }

                if (uiState.courses.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.School,
                            title = "Таблица courses пока пуста",
                            description = "Нажмите кнопку выше, чтобы добавить 3 базовые программы центра, или создайте новую авторскую программу."
                        )
                    }
                } else {
                    items(uiState.courses, key = { it.id.ifBlank { it.title } }) { course ->
                        SilkCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = course.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = course.duration ?: "Длительность не указана",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = course.isActive ?: true,
                                    onCheckedChange = { onToggleCourseActive(course) }
                                )
                            }
                            if (!course.description.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = course.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (course.hasInstallment0 == true) {
                                        StatusPill("Рассрочка 0%", ext.sageContainer, ext.sage)
                                    }
                                    StatusPill(
                                        text = if (course.isActive == true) "В приложении" else "Скрыт",
                                        containerColor = if (course.isActive == true) ext.lavenderContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (course.isActive == true) ext.lavender else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatRubles(course.price),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.sage
                                )
                            }
                        }
                    }
                }
            } else {
                // VK Products Tab
                item {
                    SilkCard(containerColor = ext.peachContainer.copy(alpha = 0.55f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Витрина сообщества ВК",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = CrmReferenceData.VK_COMMUNITY_URL,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CrmReferenceData.VK_COMMUNITY_URL))
                                        context.startActivity(intent)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Открыть ВК")
                            }
                        }
                    }
                }

                if (uiState.vkProducts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.ShoppingBag,
                            title = "Товары ВК не добавлены",
                            description = "Добавьте товары сообщества ВК (маски для сна, травяные сборы, дневники «4–7–8») для синхронизации продаж с клиентским приложением."
                        )
                    }
                } else {
                    items(uiState.vkProducts, key = { it.id.ifBlank { it.title } }) { product ->
                        SilkCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!product.description.isNullOrBlank()) {
                                        Text(
                                            text = product.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = product.inStock ?: true,
                                    onCheckedChange = { onToggleVkProductStock(product) }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = if (product.inStock == true) "В наличии" else "Нет в наличии",
                                    containerColor = if (product.inStock == true) ext.sageContainer else MaterialTheme.colorScheme.errorContainer,
                                    contentColor = if (product.inStock == true) ext.sage else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = formatRubles(product.price),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ext.peach,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    val url = product.vkUrl?.takeIf { it.isNotBlank() } ?: CrmReferenceData.VK_MARKET_URL
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Открыть товар в ВК")
                            }
                        }
                    }
                }
            }

            item { LegalDisclaimerFooter(modifier = Modifier.clip(RoundedCornerShape(18.dp))) }
        }
    }

    if (showAddCourseDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var priceText by remember { mutableStateOf("14000") }
        var duration by remember { mutableStateOf("8 модулей") }
        var hasInstallment by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddCourseDialog = false },
            shape = RoundedCornerShape(22.dp),
            title = { Text("Новая программа / курс") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Название программы") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Описание") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Цена (₽)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            label = { Text("Длительность") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Доступна рассрочка 0%", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = hasInstallment, onCheckedChange = { hasInstallment = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCourse(
                            CourseInsertDto(
                                title = title.trim(),
                                description = description.trim(),
                                price = priceText.toIntOrNull() ?: 0,
                                duration = duration.trim(),
                                hasInstallment0 = hasInstallment,
                                isActive = true
                            )
                        )
                        showAddCourseDialog = false
                    },
                    enabled = title.isNotBlank()
                ) { Text("Опубликовать") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCourseDialog = false }) { Text("Отмена") }
            }
        )
    }

    if (showAddVkDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var priceText by remember { mutableStateOf("1900") }
        var vkUrl by remember { mutableStateOf(CrmReferenceData.VK_COMMUNITY_URL) }

        AlertDialog(
            onDismissRequest = { showAddVkDialog = false },
            shape = RoundedCornerShape(22.dp),
            title = { Text("Новый товар сообщества ВК") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Название товара") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Описание") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Цена (₽)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = vkUrl,
                        onValueChange = { vkUrl = it },
                        label = { Text("Ссылка на товар в ВК") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateVkProduct(
                            VkProductInsertDto(
                                title = title.trim(),
                                price = priceText.toIntOrNull() ?: 0,
                                description = description.trim(),
                                vkUrl = vkUrl.trim().ifBlank { CrmReferenceData.VK_COMMUNITY_URL },
                                inStock = true
                            )
                        )
                        showAddVkDialog = false
                    },
                    enabled = title.isNotBlank()
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddVkDialog = false }) { Text("Отмена") }
            }
        )
    }
}
