package com.example.data.local

import com.example.model.BookingDto
import com.example.model.BookingInsertDto
import com.example.model.ClientDto
import com.example.model.ClientSegment
import com.example.model.CourseDto
import com.example.model.CourseInsertDto
import com.example.model.CrmReferenceData
import com.example.model.PushStreamDto
import com.example.model.PushStreamInsertDto
import com.example.model.ReviewFeedbackDto
import com.example.model.SpecialistSlotDto
import com.example.model.SupportMessageDto
import com.example.model.VkProductDto
import com.example.model.VkProductInsertDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LocalCrmRepository(
    private val dao: CrmDao
) {
    val clientsFlow: Flow<List<ClientDto>> = dao.observeClients().map { list -> list.map { it.toDto() } }
    val bookingsFlow: Flow<List<BookingDto>> = dao.observeBookings().map { list -> list.map { it.toDto() } }
    val coursesFlow: Flow<List<CourseDto>> = dao.observeCourses().map { list -> list.map { it.toDto() } }
    val pushStreamsFlow: Flow<List<PushStreamDto>> = dao.observePushStreams().map { list -> list.map { it.toDto() } }
    val vkProductsFlow: Flow<List<VkProductDto>> = dao.observeVkProducts().map { list -> list.map { it.toDto() } }
    val reviewsFlow: Flow<List<ReviewFeedbackDto>> = dao.observeReviews().map { list -> list.map { it.toDto() } }
    val supportMessagesFlow: Flow<List<SupportMessageDto>> = dao.observeSupportMessages().map { list -> list.map { it.toDto() } }
    val specialistSlotsFlow: Flow<List<SpecialistSlotDto>> = dao.observeSpecialistSlots().map { list -> list.map { it.toDto() } }

    suspend fun ensureDefaultCourses() {
        if (dao.getAllCoursesOnce().isEmpty()) {
            seedDefaultCourses()
        }
    }

    suspend fun ensureDefaultVkProducts() {
        if (dao.getAllVkProductsOnce().isEmpty()) {
            seedDefaultVkProducts()
        }
    }

    suspend fun seedDefaultVkProducts(): Int {
        val existingTitles = dao.getAllVkProductsOnce().map { it.title.lowercase() }.toSet()
        var created = 0
        for (item in CrmReferenceData.DEFAULT_VK_PRODUCTS) {
            if (item.title.lowercase() !in existingTitles) {
                dao.insertVkProduct(
                    VkProductEntity(
                        id = newId(),
                        title = item.title,
                        price = item.price,
                        description = item.description,
                        vkUrl = item.vkUrl,
                        inStock = item.inStock,
                        createdAt = nowIso()
                    )
                )
                created++
            }
        }
        return created
    }

    suspend fun seedDefaultCourses(): Int {
        val existingTitles = dao.getAllCoursesOnce().map { it.title.lowercase() }.toSet()
        var created = 0
        for (item in CrmReferenceData.DEFAULT_COURSES) {
            if (item.title.lowercase() !in existingTitles) {
                dao.insertCourse(
                    CourseEntity(
                        id = newId(),
                        title = item.title,
                        description = item.description,
                        price = item.price,
                        duration = item.duration,
                        hasInstallment0 = item.hasInstallment0,
                        isActive = item.isActive,
                        createdAt = nowIso()
                    )
                )
                created++
            }
        }
        return created
    }

    suspend fun createBooking(input: BookingInsertDto): String {
        val cleanName = input.clientName.trim()
        val cleanProgram = input.programName.trim()
        val digitsPhone = input.clientPhone.filter { it.isDigit() }
        require(cleanName.isNotEmpty() && cleanProgram.isNotEmpty()) {
            "Укажите ФИО клиента и программу"
        }
        require(digitsPhone.length == 11) {
            "Номер телефона должен содержать ровно 11 цифр"
        }

        val now = nowIso()
        val clientId = newId()
        dao.insertClient(
            ClientEntity(
                id = clientId,
                fullName = cleanName,
                phone = digitsPhone,
                segment = ClientSegment.fromCode(input.segment).code,
                testScore = input.testScore,
                recommendedTariff = cleanProgram,
                sleepDiaryProgress = 0,
                pdnConsentSigned = input.pdnConsentSigned,
                source = input.source.trim().ifBlank { "CRM" },
                createdAt = now
            )
        )

        val bookingId = newId()
        dao.insertBooking(
            BookingEntity(
                id = bookingId,
                clientId = clientId,
                clientName = cleanName,
                clientPhone = digitsPhone,
                programName = cleanProgram,
                programPrice = input.programPrice,
                paymentType = input.paymentType.trim().ifBlank { "полная оплата" },
                paymentStatus = input.paymentStatus.trim().ifBlank { "ожидает" },
                locationCamp = input.locationCamp.trim().ifBlank { "Онлайн" },
                specialistName = input.specialistName.trim().ifBlank { "Елена Морозова" },
                bookingDate = input.bookingDate.trim().ifBlank { null },
                bookingTime = input.bookingTime.trim().ifBlank { null },
                status = input.status.trim().ifBlank { "новая" },
                createdAt = now
            )
        )
        return bookingId
    }

    suspend fun updateBookingStatus(bookingId: String, newStatus: String, newPaymentStatus: String?) {
        if (newPaymentStatus.isNullOrBlank()) {
            dao.updateBookingStatusOnly(bookingId, newStatus)
        } else {
            dao.updateBookingStatusAndPayment(bookingId, newStatus, newPaymentStatus)
        }
    }

    suspend fun rescheduleBooking(bookingId: String, newDate: String, newTime: String, newSpecialist: String) {
        dao.rescheduleBooking(bookingId, newDate.trim(), newTime.trim(), newSpecialist.trim())
    }

    suspend fun createCourse(input: CourseInsertDto): String {
        val id = newId()
        dao.insertCourse(
            CourseEntity(
                id = id,
                title = input.title.trim(),
                description = input.description.trim().ifBlank { null },
                price = input.price,
                duration = input.duration.trim().ifBlank { null },
                hasInstallment0 = input.hasInstallment0,
                isActive = input.isActive,
                createdAt = nowIso()
            )
        )
        return id
    }

    suspend fun toggleCourseActive(courseId: String, active: Boolean) {
        dao.updateCourseActive(courseId, active)
    }

    suspend fun createPushStream(input: PushStreamInsertDto): String {
        val id = newId()
        dao.insertPushStream(
            PushStreamEntity(
                id = id,
                title = input.title.trim(),
                message = input.message.trim().ifBlank { null },
                vkStreamUrl = input.vkStreamUrl.trim().ifBlank { null },
                eventDate = input.eventDate.trim().ifBlank { null },
                eventTime = input.eventTime.trim().ifBlank { null },
                targetSegment = input.targetSegment.trim().ifBlank { "ALL" },
                isActive = input.isActive,
                createdAt = nowIso()
            )
        )
        return id
    }

    suspend fun deletePushStream(pushId: String) {
        dao.deletePushStream(pushId)
    }

    suspend fun createVkProduct(input: VkProductInsertDto): String {
        val id = newId()
        dao.insertVkProduct(
            VkProductEntity(
                id = id,
                title = input.title.trim(),
                price = input.price,
                description = input.description.trim().ifBlank { null },
                vkUrl = input.vkUrl.trim().ifBlank { CrmReferenceData.VK_COMMUNITY_URL },
                inStock = input.inStock,
                createdAt = nowIso()
            )
        )
        return id
    }

    suspend fun toggleVkProductStock(productId: String, inStock: Boolean) {
        dao.updateVkProductStock(productId, inStock)
    }

    suspend fun toggleReviewPublished(reviewId: String, published: Boolean) {
        dao.updateReviewPublished(reviewId, published)
    }

    suspend fun sendAdminReply(clientId: String?, clientName: String, message: String): String {
        val id = newId()
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = id,
                clientId = clientId,
                clientName = clientName.trim().ifBlank { "Клиент" },
                sender = "admin",
                message = message.trim(),
                isRead = true,
                createdAt = nowIso()
            )
        )
        return id
    }

    suspend fun markChatRead(unreadIds: List<String>) {
        if (unreadIds.isNotEmpty()) {
            dao.markMessagesRead(unreadIds)
        }
    }

    suspend fun blockSlot(
        specialistName: String,
        slotDate: String,
        slotTime: String,
        note: String = "Закрыто в CRM"
    ): String {
        val id = newId()
        dao.insertSpecialistSlot(
            SpecialistSlotEntity(
                id = id,
                specialistName = specialistName.trim(),
                slotDate = slotDate.trim(),
                slotTime = slotTime.trim(),
                isBlocked = true,
                note = note,
                createdAt = nowIso()
            )
        )
        return id
    }

    suspend fun unblockSlot(slotId: String) {
        dao.deleteSpecialistSlot(slotId)
    }

    private fun newId(): String = UUID.randomUUID().toString()

    private fun nowIso(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())

    companion object {
        fun isAtLeast24HoursAhead(dateStr: String?, timeStr: String?): Boolean? {
            if (dateStr.isNullOrBlank()) return null
            val normalizedTime = timeStr?.takeIf { it.isNotBlank() }?.take(5) ?: "12:00"
            return try {
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                val target = sdf.parse("$dateStr $normalizedTime") ?: return null
                val diffMillis = target.time - System.currentTimeMillis()
                diffMillis >= 24L * 60L * 60L * 1000L
            } catch (_: Exception) {
                null
            }
        }
    }
}
