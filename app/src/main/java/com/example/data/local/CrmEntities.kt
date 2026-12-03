package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BookingDto
import com.example.model.ClientDto
import com.example.model.CourseDto
import com.example.model.CrmReferenceData
import com.example.model.PushStreamDto
import com.example.model.ReviewFeedbackDto
import com.example.model.SpecialistSlotDto
import com.example.model.SupportMessageDto
import com.example.model.VkProductDto

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String? = null,
    val age: Int? = null,
    val segment: String = "WOMEN_40_59",
    val testScore: Int = 0,
    val recommendedTariff: String? = null,
    val sleepDiaryProgress: Int = 0,
    val pdnConsentSigned: Boolean = false,
    val source: String = "CRM",
    val createdAt: String
) {
    fun toDto() = ClientDto(
        id = id,
        fullName = fullName,
        phone = phone,
        age = age,
        segment = segment,
        testScore = testScore,
        recommendedTariff = recommendedTariff,
        sleepDiaryProgress = sleepDiaryProgress,
        pdnConsentSigned = pdnConsentSigned,
        source = source,
        createdAt = createdAt
    )
}

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val clientId: String? = null,
    val clientName: String,
    val clientPhone: String? = null,
    val programName: String,
    val programPrice: Int = 0,
    val paymentType: String = "полная оплата",
    val paymentStatus: String = "ожидает",
    val locationCamp: String = "Онлайн",
    val specialistName: String = "Елена Морозова",
    val bookingDate: String? = null,
    val bookingTime: String? = null,
    val status: String = "новая",
    val createdAt: String
) {
    fun toDto() = BookingDto(
        id = id,
        clientId = clientId,
        clientName = clientName,
        clientPhone = clientPhone,
        programName = programName,
        programPrice = programPrice,
        paymentType = paymentType,
        paymentStatus = paymentStatus,
        locationCamp = locationCamp,
        specialistName = specialistName,
        bookingDate = bookingDate,
        bookingTime = bookingTime,
        status = status,
        createdAt = createdAt
    )
}

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String? = null,
    val price: Int = 0,
    val duration: String? = null,
    val hasInstallment0: Boolean = true,
    val isActive: Boolean = true,
    val createdAt: String
) {
    fun toDto() = CourseDto(
        id = id,
        title = title,
        description = description,
        price = price,
        duration = duration,
        hasInstallment0 = hasInstallment0,
        isActive = isActive,
        createdAt = createdAt
    )
}

@Entity(tableName = "push_streams")
data class PushStreamEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String? = null,
    val vkStreamUrl: String? = null,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val targetSegment: String = "ALL",
    val isActive: Boolean = true,
    val createdAt: String
) {
    fun toDto() = PushStreamDto(
        id = id,
        title = title,
        message = message,
        vkStreamUrl = vkStreamUrl,
        eventDate = eventDate,
        eventTime = eventTime,
        targetSegment = targetSegment,
        isActive = isActive,
        createdAt = createdAt
    )
}

@Entity(tableName = "vk_products")
data class VkProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val price: Int = 0,
    val description: String? = null,
    val vkUrl: String = CrmReferenceData.VK_COMMUNITY_URL,
    val inStock: Boolean = true,
    val createdAt: String
) {
    fun toDto() = VkProductDto(
        id = id,
        title = title,
        price = price,
        description = description,
        vkUrl = vkUrl,
        inStock = inStock
    )
}

@Entity(tableName = "reviews")
data class ReviewFeedbackEntity(
    @PrimaryKey val id: String,
    val clientName: String,
    val specialistName: String? = null,
    val rating: Int = 5,
    val comment: String? = null,
    val isPublished: Boolean = false,
    val createdAt: String
) {
    fun toDto() = ReviewFeedbackDto(
        id = id,
        clientName = clientName,
        specialistName = specialistName,
        rating = rating,
        comment = comment,
        isPublished = isPublished,
        createdAt = createdAt
    )
}

@Entity(tableName = "support_messages")
data class SupportMessageEntity(
    @PrimaryKey val id: String,
    val clientId: String? = null,
    val clientName: String,
    val sender: String = "client",
    val message: String,
    val isRead: Boolean = false,
    val createdAt: String
) {
    fun toDto() = SupportMessageDto(
        id = id,
        clientId = clientId,
        clientName = clientName,
        sender = sender,
        message = message,
        isRead = isRead,
        createdAt = createdAt
    )
}

@Entity(tableName = "specialist_slots")
data class SpecialistSlotEntity(
    @PrimaryKey val id: String,
    val specialistName: String,
    val slotDate: String,
    val slotTime: String,
    val isBlocked: Boolean = true,
    val note: String? = null,
    val createdAt: String
) {
    fun toDto() = SpecialistSlotDto(
        id = id,
        specialistName = specialistName,
        slotDate = slotDate,
        slotTime = slotTime,
        isBlocked = isBlocked,
        note = note,
        createdAt = createdAt
    )
}
