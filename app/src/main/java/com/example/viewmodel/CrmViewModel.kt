package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CrmUserPreferences
import com.example.data.PreferencesRepository
import com.example.data.local.LocalCrmRepository
import com.example.model.AnalyticsPeriod
import com.example.model.BookingDto
import com.example.model.BookingInsertDto
import com.example.model.ClientDto
import com.example.model.ClientSegment
import com.example.model.CourseDto
import com.example.model.CourseInsertDto
import com.example.model.CrmRole
import com.example.model.CrmSection
import com.example.model.PushStreamDto
import com.example.model.PushStreamInsertDto
import com.example.model.ReviewFeedbackDto
import com.example.model.SpecialistSlotDto
import com.example.model.SupportMessageDto
import com.example.model.VkProductDto
import com.example.model.VkProductInsertDto
import com.example.util.AdminNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class AnalyticsSnapshot(
    val totalBookings: Int = 0,
    val segmentCounts: Map<ClientSegment, Int> = emptyMap(),
    val specialistCounts: List<Pair<String, Int>> = emptyList(),
    val peakHours: List<Pair<String, Int>> = emptyList(),
    val topPrograms: List<Pair<String, Int>> = emptyList(),
    val topCamps: List<Pair<String, Int>> = emptyList()
)

data class CrmUiState(
    val preferences: CrmUserPreferences = CrmUserPreferences(),
    val activeSection: CrmSection = CrmSection.DASHBOARD,
    val toastMessage: String? = null,
    val clients: List<ClientDto> = emptyList(),
    val bookings: List<BookingDto> = emptyList(),
    val courses: List<CourseDto> = emptyList(),
    val pushStreams: List<PushStreamDto> = emptyList(),
    val vkProducts: List<VkProductDto> = emptyList(),
    val reviews: List<ReviewFeedbackDto> = emptyList(),
    val supportMessages: List<SupportMessageDto> = emptyList(),
    val specialistSlots: List<SpecialistSlotDto> = emptyList(),
    val analyticsPeriod: AnalyticsPeriod = AnalyticsPeriod.MONTH
) {
    val allowedSections: List<CrmSection>
        get() = when (preferences.role) {
            CrmRole.ADMIN -> listOf(
                CrmSection.DASHBOARD,
                CrmSection.BOOKINGS,
                CrmSection.CALENDAR,
                CrmSection.COURSES_VK,
                CrmSection.PUSH_STREAMS,
                CrmSection.ANALYTICS,
                CrmSection.CHAT_REVIEWS
            )
            CrmRole.MANAGER -> listOf(
                CrmSection.DASHBOARD,
                CrmSection.BOOKINGS,
                CrmSection.CALENDAR,
                CrmSection.CHAT_REVIEWS
            )
            CrmRole.SPECIALIST -> listOf(
                CrmSection.SPECIALIST_CABINET,
                CrmSection.CALENDAR,
                CrmSection.CHAT_REVIEWS
            )
        }

    val newBookingsCount: Int
        get() = bookings.count { it.status.equals("новая", ignoreCase = true) }

    val activeBookingsCount: Int
        get() = bookings.count {
            val s = it.status.orEmpty().lowercase()
            s == "новая" || s == "подтверждена" || s == "в работе"
        }

    val cancelledBookingsCount: Int
        get() = bookings.count {
            it.status.equals("отмена", ignoreCase = true) ||
                it.paymentStatus.equals("отменено", ignoreCase = true)
        }

    val coursesRevenue: Int
        get() = bookings
            .filter {
                it.paymentStatus.equals("оплачено", ignoreCase = true) &&
                    !it.status.equals("отмена", ignoreCase = true) &&
                    !isVkProductBooking(it)
            }
            .sumOf { it.programPrice }

    val vkRevenue: Int
        get() = bookings
            .filter {
                it.paymentStatus.equals("оплачено", ignoreCase = true) &&
                    !it.status.equals("отмена", ignoreCase = true) &&
                    isVkProductBooking(it)
            }
            .sumOf { it.programPrice }

    val installmentPendingCount: Int
        get() = bookings.count {
            it.paymentType.orEmpty().contains("рассрочка", ignoreCase = true) &&
                it.paymentStatus.equals("ожидает", ignoreCase = true) &&
                !it.status.equals("отмена", ignoreCase = true)
        }

    val unreadClientMessagesCount: Int
        get() = supportMessages.count {
            it.sender.equals("client", ignoreCase = true) && it.isRead != true
        }

    private fun isVkProductBooking(booking: BookingDto): Boolean {
        val vkTitles = vkProducts.map { it.title.lowercase() }.toSet()
        val p = booking.programName.lowercase()
        return p.contains("вк") || p.contains("vk") || p.contains("товар") || vkTitles.contains(p)
    }

    fun findClientForBooking(booking: BookingDto): ClientDto? {
        return clients.firstOrNull { c ->
            (!booking.clientId.isNullOrBlank() && c.id == booking.clientId) ||
                c.fullName.equals(booking.clientName, ignoreCase = true) ||
                (!booking.clientPhone.isNullOrBlank() && c.phone == booking.clientPhone)
        }
    }

    fun computeAnalytics(): AnalyticsSnapshot {
        val cutoffMillis = System.currentTimeMillis() - analyticsPeriod.days * 24L * 60L * 60L * 1000L
        val filteredBookings = bookings.filter { b ->
            val ts = parseIsoTimestamp(b.createdAt)
            ts == null || ts >= cutoffMillis
        }

        val segmentCounts = ClientSegment.entries.associateWith { seg ->
            val fromBookings = filteredBookings.count { b ->
                val client = findClientForBooking(b)
                if (client != null) ClientSegment.fromCode(client.segment) == seg
                else false
            }
            val fromClients = clients.count { ClientSegment.fromCode(it.segment) == seg }
            if (fromBookings > 0) fromBookings else fromClients
        }

        val specialistCounts = filteredBookings
            .groupingBy { it.specialistName?.takeIf { s -> s.isNotBlank() } ?: "Не назначен" }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        val peakHours = filteredBookings
            .mapNotNull { it.bookingTime?.take(5)?.takeIf { t -> t.isNotBlank() } }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        val topPrograms = filteredBookings
            .groupingBy { it.programName.ifBlank { "Без названия" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        val topCamps = filteredBookings
            .groupingBy { it.locationCamp?.takeIf { l -> l.isNotBlank() } ?: "Онлайн" }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        return AnalyticsSnapshot(
            totalBookings = filteredBookings.size,
            segmentCounts = segmentCounts,
            specialistCounts = specialistCounts,
            peakHours = peakHours,
            topPrograms = topPrograms,
            topCamps = topCamps
        )
    }

    private fun parseIsoTimestamp(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val clean = iso.substringBefore(".").substringBefore("+").substringBefore("Z")
        val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd")
        for (p in patterns) {
            runCatching {
                val parsed = SimpleDateFormat(p, Locale.US).parse(clean)
                if (parsed != null) return parsed.time
            }
        }
        return null
    }
}

class CrmViewModel(
    private val repository: LocalCrmRepository,
    private val prefsRepository: PreferencesRepository,
    private val notificationHelper: AdminNotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(CrmUiState())
    val uiState: StateFlow<CrmUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        observeLocalDatabase()
        viewModelScope.launch {
            runCatching { repository.ensureDefaultCourses() }
            runCatching { repository.ensureDefaultVkProducts() }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    val nextAllowed = when (prefs.role) {
                        CrmRole.ADMIN -> listOf(
                            CrmSection.DASHBOARD,
                            CrmSection.BOOKINGS,
                            CrmSection.CALENDAR,
                            CrmSection.COURSES_VK,
                            CrmSection.PUSH_STREAMS,
                            CrmSection.ANALYTICS,
                            CrmSection.CHAT_REVIEWS
                        )
                        CrmRole.MANAGER -> listOf(
                            CrmSection.DASHBOARD,
                            CrmSection.BOOKINGS,
                            CrmSection.CALENDAR,
                            CrmSection.CHAT_REVIEWS
                        )
                        CrmRole.SPECIALIST -> listOf(
                            CrmSection.SPECIALIST_CABINET,
                            CrmSection.CALENDAR,
                            CrmSection.CHAT_REVIEWS
                        )
                    }
                    val targetSection = if (state.activeSection in nextAllowed) {
                        state.activeSection
                    } else {
                        nextAllowed.first()
                    }
                    state.copy(
                        preferences = prefs,
                        activeSection = targetSection
                    )
                }
            }
        }
    }

    private fun observeLocalDatabase() {
        viewModelScope.launch {
            repository.clientsFlow.collect { list ->
                _uiState.update { it.copy(clients = list) }
            }
        }
        viewModelScope.launch {
            repository.bookingsFlow.collect { list ->
                _uiState.update { it.copy(bookings = list) }
            }
        }
        viewModelScope.launch {
            repository.coursesFlow.collect { list ->
                _uiState.update { it.copy(courses = list) }
            }
        }
        viewModelScope.launch {
            repository.pushStreamsFlow.collect { list ->
                _uiState.update { it.copy(pushStreams = list) }
            }
        }
        viewModelScope.launch {
            repository.vkProductsFlow.collect { list ->
                _uiState.update { it.copy(vkProducts = list) }
            }
        }
        viewModelScope.launch {
            repository.reviewsFlow.collect { list ->
                _uiState.update { it.copy(reviews = list) }
            }
        }
        viewModelScope.launch {
            repository.supportMessagesFlow.collect { list ->
                _uiState.update { it.copy(supportMessages = list) }
            }
        }
        viewModelScope.launch {
            repository.specialistSlotsFlow.collect { list ->
                _uiState.update { it.copy(specialistSlots = list) }
            }
        }
    }

    // --- UI Preferences & Navigation ---

    fun selectSection(section: CrmSection) {
        _uiState.update { it.copy(activeSection = section) }
    }

    fun selectRole(role: CrmRole) {
        viewModelScope.launch { prefsRepository.setRole(role) }
    }

    fun selectSpecialist(name: String) {
        viewModelScope.launch { prefsRepository.setSelectedSpecialist(name) }
    }

    fun toggleTheme() {
        val current = _uiState.value.preferences.isDarkTheme
        viewModelScope.launch { prefsRepository.setDarkTheme(!current) }
    }

    fun increaseFontScale() {
        val current = _uiState.value.preferences.fontScale
        viewModelScope.launch { prefsRepository.setFontScale((current + 0.1f).coerceAtMost(1.38f)) }
    }

    fun decreaseFontScale() {
        val current = _uiState.value.preferences.fontScale
        viewModelScope.launch { prefsRepository.setFontScale((current - 0.1f).coerceAtLeast(0.88f)) }
    }

    fun toggleSoundAlerts(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setSoundAlerts(enabled) }
    }

    fun selectAnalyticsPeriod(period: AnalyticsPeriod) {
        _uiState.update { it.copy(analyticsPeriod = period) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    // --- Bookings Operations ---

    fun createBooking(input: BookingInsertDto) {
        viewModelScope.launch {
            val phoneDigits = input.clientPhone.filter { it.isDigit() }
            if (phoneDigits.length != 11) {
                _uiState.update {
                    it.copy(toastMessage = "Введите корректный номер телефона — ровно 11 цифр")
                }
                return@launch
            }
            val ruleCheck = LocalCrmRepository.isAtLeast24HoursAhead(input.bookingDate, input.bookingTime)
            if (ruleCheck == false) {
                _uiState.update {
                    it.copy(toastMessage = "Правило центра: бронь возможна минимум за 24 часа до начала занятия")
                }
                return@launch
            }
            runCatching { repository.createBooking(input.copy(clientPhone = phoneDigits)) }
                .onSuccess {
                    val fromSite = input.source.contains("Сайт", ignoreCase = true)
                    notificationHelper.notifyAdminEvent(
                        title = if (fromSite) "Заявка с сайта — Кринж & Co" else "Новая заявка — Кринж & Co",
                        body = "${input.clientName} • ${input.programName}",
                        playSound = _uiState.value.preferences.soundAlertsEnabled
                    )
                    _uiState.update {
                        it.copy(
                            toastMessage = if (fromSite) {
                                "Заявка с сайта от ${input.clientName} поступила в CRM"
                            } else {
                                "Заявка сохранена"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось создать заявку") }
                }
        }
    }

    fun updateBookingStatus(booking: BookingDto, newStatus: String, newPaymentStatus: String? = null) {
        viewModelScope.launch {
            runCatching { repository.updateBookingStatus(booking.id, newStatus, newPaymentStatus) }
                .onSuccess {
                    _uiState.update { it.copy(toastMessage = "Статус заявки обновлён: $newStatus") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось обновить статус") }
                }
        }
    }

    fun cancelPaidBooking(booking: BookingDto) {
        viewModelScope.launch {
            runCatching { repository.updateBookingStatus(booking.id, "отмена", "отменено") }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            toastMessage = "Занятие отменено (${booking.clientName}), выручка и статистика пересчитаны"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось отменить занятие") }
                }
        }
    }

    fun rescheduleBooking(booking: BookingDto, newDate: String, newTime: String, newSpecialist: String) {
        viewModelScope.launch {
            runCatching { repository.rescheduleBooking(booking.id, newDate, newTime, newSpecialist) }
                .onSuccess {
                    _uiState.update { it.copy(toastMessage = "Слот перенесён на $newDate $newTime") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось перенести слот") }
                }
        }
    }

    // --- Calendar Slot Management ---

    fun toggleSpecialistSlotBlock(
        specialistName: String,
        slotDate: String,
        slotTime: String,
        existingSlot: SpecialistSlotDto?
    ) {
        viewModelScope.launch {
            if (existingSlot != null) {
                runCatching { repository.unblockSlot(existingSlot.id) }
                    .onSuccess {
                        _uiState.update { it.copy(toastMessage = "Слот $slotDate $slotTime снова открыт для записи") }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось открыть слот") }
                    }
            } else {
                runCatching { repository.blockSlot(specialistName, slotDate, slotTime) }
                    .onSuccess {
                        _uiState.update { it.copy(toastMessage = "Слот $slotDate $slotTime закрыт в расписании") }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось закрыть слот") }
                    }
            }
        }
    }

    // --- Courses & VK Products ---

    fun createCourse(input: CourseInsertDto) {
        viewModelScope.launch {
            runCatching { repository.createCourse(input) }
                .onSuccess {
                    _uiState.update { it.copy(toastMessage = "Программа «${input.title}» сохранена") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось добавить курс") }
                }
        }
    }

    fun toggleCourseActive(course: CourseDto) {
        viewModelScope.launch {
            val next = !(course.isActive ?: true)
            runCatching { repository.toggleCourseActive(course.id, next) }
                .onSuccess {
                    _uiState.update {
                        it.copy(toastMessage = if (next) "Курс активирован" else "Курс скрыт из каталога")
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось обновить курс") }
                }
        }
    }

    fun seedDefaultCourses() {
        viewModelScope.launch {
            runCatching { repository.seedDefaultCourses() }
                .onSuccess { count ->
                    _uiState.update {
                        it.copy(
                            toastMessage = if (count > 0) "Загружено базовых программ: $count"
                            else "Базовые программы уже загружены"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось загрузить программы") }
                }
        }
    }

    fun createVkProduct(input: VkProductInsertDto) {
        viewModelScope.launch {
            runCatching { repository.createVkProduct(input) }
                .onSuccess {
                    _uiState.update { it.copy(toastMessage = "Товар ВК «${input.title}» добавлен") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось добавить товар ВК") }
                }
        }
    }

    fun toggleVkProductStock(product: VkProductDto) {
        viewModelScope.launch {
            val next = !(product.inStock ?: true)
            runCatching { repository.toggleVkProductStock(product.id, next) }
                .onSuccess {
                    _uiState.update {
                        it.copy(toastMessage = if (next) "Товар снова в наличии" else "Товар отмечен как распроданный")
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось обновить товар") }
                }
        }
    }

    // --- Push & VK Streams ---

    fun sendPushStream(input: PushStreamInsertDto) {
        viewModelScope.launch {
            runCatching { repository.createPushStream(input) }
                .onSuccess {
                    notificationHelper.notifyAdminEvent(
                        title = "Push создан: ${input.title}",
                        body = "Сегмент: ${input.targetSegment} • Эфир ${input.eventDate} ${input.eventTime}",
                        playSound = _uiState.value.preferences.soundAlertsEnabled
                    )
                    _uiState.update { it.copy(toastMessage = "Уведомление «${input.title}» сохранено") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось создать уведомление") }
                }
        }
    }

    fun deletePushStream(push: PushStreamDto) {
        viewModelScope.launch {
            runCatching { repository.deletePushStream(push.id) }
                .onSuccess {
                    _uiState.update { it.copy(toastMessage = "Запись Push удалена") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось удалить Push") }
                }
        }
    }

    // --- Reviews & Support Chat ---

    fun toggleReviewPublished(review: ReviewFeedbackDto) {
        viewModelScope.launch {
            val next = !(review.isPublished ?: false)
            runCatching { repository.toggleReviewPublished(review.id, next) }
                .onSuccess {
                    _uiState.update {
                        it.copy(toastMessage = if (next) "Отзыв опубликован" else "Отзыв снят с публикации")
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось обновить отзыв") }
                }
        }
    }

    fun sendChatReply(clientId: String?, clientName: String, message: String) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            runCatching { repository.sendAdminReply(clientId, clientName, clean) }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Не удалось отправить сообщение") }
                }
        }
    }

    fun markThreadRead(clientName: String) {
        val unreadIds = _uiState.value.supportMessages
            .filter {
                it.clientName == clientName &&
                    it.sender.equals("client", ignoreCase = true) &&
                    it.isRead != true &&
                    it.id.isNotBlank()
            }
            .map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            runCatching { repository.markChatRead(unreadIds) }
        }
    }

    fun updateBookingStatusById(bookingId: String, newStatus: String, newPaymentStatus: String?) {
        val target = _uiState.value.bookings.firstOrNull { it.id == bookingId } ?: return
        updateBookingStatus(target, newStatus, newPaymentStatus)
    }

    fun toggleCourseActiveById(courseId: String) {
        val target = _uiState.value.courses.firstOrNull { it.id == courseId } ?: return
        toggleCourseActive(target)
    }

    fun toggleVkProductStockById(productId: String) {
        val target = _uiState.value.vkProducts.firstOrNull { it.id == productId } ?: return
        toggleVkProductStock(target)
    }

    fun buildWebCrmSnapshotJson(): String {
        val state = _uiState.value
        val root = org.json.JSONObject()

        val bookingsArr = org.json.JSONArray()
        state.bookings.forEach { b ->
            bookingsArr.put(
                org.json.JSONObject().apply {
                    put("id", b.id)
                    put("clientId", b.clientId ?: "")
                    put("clientName", b.clientName)
                    put("clientPhone", b.clientPhone ?: "")
                    put("programName", b.programName)
                    put("programPrice", b.programPrice)
                    put("paymentType", b.paymentType ?: "рассрочка 0%")
                    put("paymentStatus", b.paymentStatus ?: "ожидает")
                    put("locationCamp", b.locationCamp ?: "Онлайн")
                    put("specialistName", b.specialistName ?: "Елена Морозова")
                    put("bookingDate", b.bookingDate ?: "")
                    put("bookingTime", b.bookingTime ?: "")
                    put("status", b.status ?: "новая")
                    put("createdAt", b.createdAt ?: "")
                }
            )
        }
        root.put("bookings", bookingsArr)

        val clientsArr = org.json.JSONArray()
        state.clients.forEach { c ->
            clientsArr.put(
                org.json.JSONObject().apply {
                    put("id", c.id)
                    put("fullName", c.fullName)
                    put("phone", c.phone ?: "")
                    put("segment", c.segment ?: "WOMEN_40_59")
                    put("testScore", c.testScore ?: 0)
                    put("recommendedTariff", c.recommendedTariff ?: "")
                    put("pdnConsentSigned", c.pdnConsentSigned == true)
                    put("source", c.source ?: "Сайт Кринж & Co")
                    put("createdAt", c.createdAt ?: "")
                }
            )
        }
        root.put("clients", clientsArr)

        val coursesArr = org.json.JSONArray()
        state.courses.forEach { c ->
            coursesArr.put(
                org.json.JSONObject().apply {
                    put("id", c.id)
                    put("title", c.title)
                    put("description", c.description ?: "")
                    put("price", c.price)
                    put("duration", c.duration ?: "")
                    put("hasInstallment0", c.hasInstallment0 == true)
                    put("isActive", c.isActive == true)
                }
            )
        }
        root.put("courses", coursesArr)

        val vkArr = org.json.JSONArray()
        state.vkProducts.forEach { p ->
            vkArr.put(
                org.json.JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("price", p.price)
                    put("description", p.description ?: "")
                    put("vkUrl", p.vkUrl ?: "")
                    put("inStock", p.inStock == true)
                }
            )
        }
        root.put("vkProducts", vkArr)

        return root.toString()
    }
}
