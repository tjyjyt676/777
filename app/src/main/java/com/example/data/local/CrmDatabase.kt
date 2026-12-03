package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClientEntity::class,
        BookingEntity::class,
        CourseEntity::class,
        PushStreamEntity::class,
        VkProductEntity::class,
        ReviewFeedbackEntity::class,
        SupportMessageEntity::class,
        SpecialistSlotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CrmDatabase : RoomDatabase() {
    abstract fun crmDao(): CrmDao

    companion object {
        @Volatile
        private var INSTANCE: CrmDatabase? = null

        fun getInstance(context: Context): CrmDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CrmDatabase::class.java,
                    "krinzh_co_crm.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
