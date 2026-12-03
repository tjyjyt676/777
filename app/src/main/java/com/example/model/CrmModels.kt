package com.example.model

enum class CrmRole(val label: String, val shortLabel: String, val description: String) {
    ADMIN("Администратор", "Админ", "Полный доступ: сводка, финансы, курсы, расписание, Push, аналитика"),
    MANAGER("Менеджер", "Менеджер", "Воронка заявок, рассрочки 0%, 12 турбаз, отмены и чат поддержки"),
    SPECIALIST("Специалист", "Врач", "Персональный кабинет врача: свои клиенты, календарь, тесты и дневник «4–7–8»")
}

enum class CrmSection(val title: String, val shortTitle: String) {
    DASHBOARD("Сводка", "Сводка"),
    BOOKINGS("Воронка заявок", "Заявки"),
    CALENDAR("Календарь", "Календарь"),
    COURSES_VK("Курсы и ВК", "Курсы/ВК"),
    PUSH_STREAMS("Push и Эфиры", "Push/ВК"),
    ANALYTICS("Аналитика", "Аналитика"),
    CHAT_REVIEWS("Чат и Отзывы", "Чат"),
    SPECIALIST_CABINET("Мой кабинет", "Кабинет")
}

enum class ClientSegment(val code: String, val label: String, val shortLabel: String) {
    WOMEN_40_59("WOMEN_40_59", "Женщины 40–59 лет", "Жен. 40–59"),
    SENIORS_60_PLUS("SENIORS_60_PLUS", "Пожилые 60–70+ лет", "60–70+ лет"),
    SPECIALISTS_25_45("SPECIALISTS_25_45", "Специалисты 25–45 лет", "Спец. 25–45");

    companion object {
        fun fromCode(code: String?): ClientSegment {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: WOMEN_40_59
        }
    }
}

enum class AnalyticsPeriod(val label: String, val days: Int) {
    WEEK("Неделя", 7),
    MONTH("Месяц", 30),
    YEAR("Год", 365)
}

data class SpecialistProfile(
    val name: String,
    val initials: String,
    val title: String,
    val experienceYears: Int,
    val education: String,
    val specialization: String,
    val accentIndex: Int
)

object CrmReferenceData {
    const val VK_COMMUNITY_URL = "https://vk.ru/club241842043"

    val VOLGOGRAD_CAMPS: List<String> = listOf(
        "Онлайн",
        "Турбаза «Волжская жемчужина» (Среднеахтубинский р-н)",
        "Турбаза «Сосновый бор» (Волго-Ахтубинская пойма)",
        "Турбаза «Донские зори» (Иловлинский р-н)",
        "Турбаза «Тихая Ахтуба» (Ленинский р-н)",
        "Турбаза «Дубрава у Волги» (Городищенский р-н)",
        "Турбаза «Берег надежды» (Дубовский р-н)",
        "Турбаза «Степной ветер» (Калачёвский р-н)",
        "Турбаза «Лесная сказка» (Светлоярский р-н)",
        "Турбаза «Хвойный причал» (Среднеахтубинский р-н)",
        "Турбаза «Затон спокойствия» (Быковский р-н)",
        "Турбаза «Медведицкие плёсы» (Даниловский р-н)",
        "Турбаза «Чистые пруды Волгограда» (Волго-Ахтубинская пойма)"
    )

    val SPECIALISTS: List<SpecialistProfile> = listOf(
        SpecialistProfile(
            name = "Елена Морозова",
            initials = "ЕМ",
            title = "Врач-сомнолог, невролог",
            experienceYears = 15,
            education = "ВолгГМУ, лечебное дело • Повышение квалификации по сомнологии",
            specialization = "Реваншистская прокрастинация сна и КПТ-Б",
            accentIndex = 0
        ),
        SpecialistProfile(
            name = "Андрей Волков",
            initials = "АВ",
            title = "Врач-психотерапевт, к.м.н.",
            experienceYears = 12,
            education = "ВолгГМУ • Клиническая психотерапия",
            specialization = "Истощение нервной системы у специалистов 25–45 лет и дыхание «4–7–8»",
            accentIndex = 1
        ),
        SpecialistProfile(
            name = "Ольга Соколова",
            initials = "ОС",
            title = "Врач-терапевт, гериатр",
            experienceYears = 14,
            education = "ВолгГМУ • Гериатрия и восстановительный сон",
            specialization = "Мягкие программы сна для женщин 40–59 лет и клиентов 60+",
            accentIndex = 2
        ),
        SpecialistProfile(
            name = "Дмитрий Лебедев",
            initials = "ДЛ",
            title = "Врач восстановительной медицины",
            experienceYears = 10,
            education = "ВолгГМУ • Курортология и сомнология",
            specialization = "Выездные 3-дневные интенсивы на 12 турбазах Волгоградской области",
            accentIndex = 0
        )
    )

    val DEFAULT_HOURS: List<String> = listOf(
        "09:00", "10:30", "12:00", "14:00", "15:30", "17:00", "18:30", "20:00"
    )

    val DEFAULT_COURSES: List<CourseInsertDto> = listOf(
        CourseInsertDto(
            title = "Онлайн-курс «Здоровый сон»",
            description = "8 структурированных модулей по преодолению реваншистской прокрастинации сна, ведению дневника гигиены сна и практике «4–7–8».",
            price = 14000,
            duration = "8 модулей",
            hasInstallment0 = true,
            isActive = true
        ),
        CourseInsertDto(
            title = "Групповой выездной интенсив на турбазе",
            description = "3 дня перезагрузки нервной системы в мини-группе на одной из 12 партнёрских турбаз Волгоградской области.",
            price = 28000,
            duration = "3 дня",
            hasInstallment0 = true,
            isActive = true
        ),
        CourseInsertDto(
            title = "Индивидуальный VIP-интенсив со специалистом с медобразованием",
            description = "Персональное 3-дневное сопровождение врача-сомнолога с индивидуальным протоколом восстановления сна и пост-поддержкой.",
            price = 48000,
            duration = "3 дня",
            hasInstallment0 = true,
            isActive = true
        )
    )

    val PAYMENT_TYPES: List<String> = listOf("полная оплата", "рассрочка 0%")

    const val CENTER_ADDRESS = "г. Волгоград, ул. Волгодонская, 12"
    const val VK_MARKET_URL = "https://vk.ru/market-241842043"

    val DEFAULT_VK_PRODUCTS: List<VkProductInsertDto> = listOf(
        VkProductInsertDto(
            title = "Подушка «пельмешик»",
            price = 450,
            description = "Мягкая анатомическая подушка-пельмешка для комфортного отдыха (старая цена 600 ₽).",
            vkUrl = "https://vk.ru/market-241842043?q=%D0%BF%D0%B5%D0%BB%D1%8C%D0%BC%D0%B5%D1%88%D0%B8%D0%BA",
            inStock = true
        ),
        VkProductInsertDto(
            title = "Подушка антистресс",
            price = 3400,
            description = "Большая обнимательная подушка-антистресс для снятия вечернего напряжения (старая цена 5 400 ₽).",
            vkUrl = "https://vk.ru/market-241842043?q=%D0%9F%D0%BE%D0%B4%D1%83%D1%88%D0%BA%D0%B0%20%D0%B0%D0%BD%D1%82%D0%B8%D1%81%D1%82%D1%80%D0%B5%D1%81%D1%81",
            inStock = true
        ),
        VkProductInsertDto(
            title = "Подушка-воротник для сна",
            price = 2500,
            description = "Эргономичная подушка-воротник с поддержкой шеи для сна и поездок (старая цена 4 333 ₽).",
            vkUrl = "https://vk.ru/market-241842043?q=%D0%9F%D0%BE%D0%B4%D1%83%D1%88%D0%BA%D0%B0-%D0%B2%D0%BE%D1%80%D0%BE%D1%82%D0%BD%D0%B8%D0%BA",
            inStock = true
        ),
        VkProductInsertDto(
            title = "Маска для сна (зелёная плюшевая)",
            price = 1400,
            description = "Мягкая светонепроницаемая маска «Лягушка» для глубокого сна (старая цена 2 500 ₽).",
            vkUrl = "https://vk.ru/market-241842043?q=%D0%9C%D0%B0%D1%81%D0%BA%D0%B0%20%D0%B4%D0%BB%D1%8F%20%D1%81%D0%BD%D0%B0",
            inStock = true
        ),
        VkProductInsertDto(
            title = "Маска для сна (мятная)",
            price = 1100,
            description = "Лёгкая дышащая маска для сна мятного оттенка с мягкой резинкой (старая цена 2 300 ₽).",
            vkUrl = "https://vk.ru/market-241842043?q=%D0%9C%D0%B0%D1%81%D0%BA%D0%B0%20%D0%B4%D0%BB%D1%8F%20%D1%81%D0%BD%D0%B0",
            inStock = true
        ),
        VkProductInsertDto(
            title = "Маска для сна (розовая с бантиком)",
            price = 1200,
            description = "Нежная пушистая маска для сна с лавандовым бантиком (старая цена 2 300 ₽).",
            vkUrl = "https://vk.ru/market-241842043?q=%D0%9C%D0%B0%D1%81%D0%BA%D0%B0%20%D0%B4%D0%BB%D1%8F%20%D1%81%D0%BD%D0%B0",
            inStock = true
        )
    )
}

// --- CRM Domain Models ---

data class ClientDto(
    val id: String = "",
    val fullName: String = "",
    val phone: String? = null,
    val age: Int? = null,
    val segment: String? = "WOMEN_40_59",
    val testScore: Int? = 0,
    val recommendedTariff: String? = null,
    val sleepDiaryProgress: Int? = 0,
    val pdnConsentSigned: Boolean? = false,
    val source: String? = "CRM",
    val createdAt: String? = null
)

data class BookingDto(
    val id: String = "",
    val clientId: String? = null,
    val clientName: String = "",
    val clientPhone: String? = null,
    val programName: String = "",
    val programPrice: Int = 0,
    val paymentType: String? = "полная оплата",
    val paymentStatus: String? = "ожидает",
    val locationCamp: String? = "Онлайн",
    val specialistName: String? = "Елена Морозова",
    val bookingDate: String? = null,
    val bookingTime: String? = null,
    val status: String? = "новая",
    val createdAt: String? = null
)

data class BookingInsertDto(
    val clientName: String,
    val clientPhone: String,
    val programName: String,
    val programPrice: Int,
    val paymentType: String,
    val paymentStatus: String,
    val locationCamp: String,
    val specialistName: String,
    val bookingDate: String,
    val bookingTime: String,
    val status: String = "новая",
    val segment: String = ClientSegment.WOMEN_40_59.code,
    val pdnConsentSigned: Boolean = true,
    val testScore: Int = 0,
    val source: String = "CRM"
)

data class CourseDto(
    val id: String = "",
    val title: String = "",
    val description: String? = null,
    val price: Int = 0,
    val duration: String? = null,
    val hasInstallment0: Boolean? = true,
    val isActive: Boolean? = true,
    val createdAt: String? = null
)

data class CourseInsertDto(
    val title: String,
    val description: String,
    val price: Int,
    val duration: String,
    val hasInstallment0: Boolean,
    val isActive: Boolean = true
)

data class PushStreamDto(
    val id: String = "",
    val title: String = "",
    val message: String? = null,
    val vkStreamUrl: String? = null,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val targetSegment: String? = "ALL",
    val isActive: Boolean? = true,
    val createdAt: String? = null
)

data class PushStreamInsertDto(
    val title: String,
    val message: String,
    val vkStreamUrl: String,
    val eventDate: String,
    val eventTime: String,
    val targetSegment: String,
    val isActive: Boolean = true
)

data class VkProductDto(
    val id: String = "",
    val title: String = "",
    val price: Int = 0,
    val description: String? = null,
    val vkUrl: String? = CrmReferenceData.VK_COMMUNITY_URL,
    val inStock: Boolean? = true
)

data class VkProductInsertDto(
    val title: String,
    val price: Int,
    val description: String,
    val vkUrl: String,
    val inStock: Boolean = true
)

data class ReviewFeedbackDto(
    val id: String = "",
    val clientName: String = "",
    val specialistName: String? = null,
    val rating: Int? = 5,
    val comment: String? = null,
    val isPublished: Boolean? = false,
    val createdAt: String? = null
)

data class SupportMessageDto(
    val id: String = "",
    val clientId: String? = null,
    val clientName: String = "",
    val sender: String? = "client",
    val message: String = "",
    val isRead: Boolean? = false,
    val createdAt: String? = null
)

data class SpecialistSlotDto(
    val id: String = "",
    val specialistName: String = "",
    val slotDate: String = "",
    val slotTime: String = "",
    val isBlocked: Boolean? = true,
    val note: String? = null,
    val createdAt: String? = null
)
