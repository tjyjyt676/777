package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CrmDao {
    // Clients
    @Query("SELECT * FROM clients ORDER BY createdAt DESC")
    fun observeClients(): Flow<List<ClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity)

    // Bookings
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateBookingStatusOnly(id: String, status: String)

    @Query("UPDATE bookings SET status = :status, paymentStatus = :paymentStatus WHERE id = :id")
    suspend fun updateBookingStatusAndPayment(id: String, status: String, paymentStatus: String)

    @Query("UPDATE bookings SET bookingDate = :date, bookingTime = :time, specialistName = :specialist WHERE id = :id")
    suspend fun rescheduleBooking(id: String, date: String, time: String, specialist: String)

    // Courses
    @Query("SELECT * FROM courses ORDER BY price ASC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses")
    suspend fun getAllCoursesOnce(): List<CourseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Query("UPDATE courses SET isActive = :active WHERE id = :id")
    suspend fun updateCourseActive(id: String, active: Boolean)

    // Push & Streams
    @Query("SELECT * FROM push_streams ORDER BY createdAt DESC")
    fun observePushStreams(): Flow<List<PushStreamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPushStream(push: PushStreamEntity)

    @Query("DELETE FROM push_streams WHERE id = :id")
    suspend fun deletePushStream(id: String)

    // VK Products
    @Query("SELECT * FROM vk_products ORDER BY createdAt DESC")
    fun observeVkProducts(): Flow<List<VkProductEntity>>

    @Query("SELECT * FROM vk_products")
    suspend fun getAllVkProductsOnce(): List<VkProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVkProduct(product: VkProductEntity)

    @Query("UPDATE vk_products SET inStock = :inStock WHERE id = :id")
    suspend fun updateVkProductStock(id: String, inStock: Boolean)

    // Reviews
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeReviews(): Flow<List<ReviewFeedbackEntity>>

    @Query("UPDATE reviews SET isPublished = :published WHERE id = :id")
    suspend fun updateReviewPublished(id: String, published: Boolean)

    // Support Chat
    @Query("SELECT * FROM support_messages ORDER BY createdAt ASC")
    fun observeSupportMessages(): Flow<List<SupportMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(message: SupportMessageEntity)

    @Query("UPDATE support_messages SET isRead = 1 WHERE id IN (:ids)")
    suspend fun markMessagesRead(ids: List<String>)

    // Specialist Slots
    @Query("SELECT * FROM specialist_slots ORDER BY slotDate ASC, slotTime ASC")
    fun observeSpecialistSlots(): Flow<List<SpecialistSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpecialistSlot(slot: SpecialistSlotEntity)

    @Query("DELETE FROM specialist_slots WHERE id = :id")
    suspend fun deleteSpecialistSlot(id: String)
}
