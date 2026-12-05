package com.centralasia.app.data.model

/** The four core business lines of the platform. */
enum class ServiceCategory(
    val key: String,
    val title: String,
    val subtitle: String,
    val subCategories: List<String>,
    val bookingKind: BookingKind,
    val actionLabel: String,
) {
    TRANSLATION(
        key = "translation",
        title = "专业翻译",
        subtitle = "中文 · 俄语 · 哈萨克语 商务与生活翻译",
        subCategories = listOf("商务陪同", "会议翻译", "商务谈判", "展会翻译", "生活翻译", "出行陪同"),
        bookingKind = BookingKind.BOOKING,
        actionLabel = "立即预约",
    ),
    FLEET(
        key = "fleet",
        title = "品牌车队",
        subtitle = "机场接送 · 商务接待 · 专车与包车",
        subCategories = listOf("机场接送", "商务接待", "专车服务", "包车服务", "市内用车", "跨城咨询"),
        bookingKind = BookingKind.BOOKING,
        actionLabel = "立即预约",
    ),
    PROPERTY(
        key = "property",
        title = "精选房产",
        subtitle = "高品质公寓 · 租赁 · 商业地产",
        subCategories = listOf("高品质公寓", "房屋租赁", "商业地产", "房产咨询", "实地看房"),
        bookingKind = BookingKind.CONSULT,
        actionLabel = "联系顾问",
    ),
    LOCAL(
        key = "local",
        title = "本地服务",
        subtitle = "商务考察 · 资源对接 · 生活咨询",
        subCategories = listOf("本地生活", "商务考察", "资源对接", "出行咨询", "生活服务"),
        bookingKind = BookingKind.CONSULT,
        actionLabel = "立即咨询",
    );

    companion object {
        fun fromKey(key: String?): ServiceCategory? = entries.firstOrNull { it.key == key }
    }
}

/** Cities. Phase 1 serves Kazakhstan only; other cities are shown as "coming soon". */
enum class City(
    val key: String,
    val zh: String,
    val en: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val available: Boolean,
    val imageUrl: String,
) {
    ALMATY(
        "almaty", "阿拉木图", "Almaty", "哈萨克斯坦", 43.2389, 76.8897, true,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cc/Wv_Almaty_banner.jpg/960px-Wv_Almaty_banner.jpg",
    ),
    ASTANA(
        "astana", "阿斯塔纳", "Astana", "哈萨克斯坦", 51.1694, 71.4491, true,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a5/Night_at_Esil_District%2C_Astana_%28P1190721%29.jpg/960px-Night_at_Esil_District%2C_Astana_%28P1190721%29.jpg",
    ),
    TASHKENT(
        "tashkent", "塔什干", "Tashkent", "乌兹别克斯坦", 41.2995, 69.2401, false,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/2/28/Tashkent_2023.jpg/960px-Tashkent_2023.jpg",
    ),
    BISHKEK(
        "bishkek", "比什凯克", "Bishkek", "吉尔吉斯斯坦", 42.8746, 74.5698, false,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/3/31/Bishkek_City.jpg/960px-Bishkek_City.jpg",
    );

    companion object {
        val serviceCities: List<City> = entries.filter { it.available }
        fun fromKey(key: String?): City? = entries.firstOrNull { it.key == key }
    }
}

/** A single labelled attribute shown on detail pages (e.g. 座位数量 · 5 座). */
data class Spec(val label: String, val value: String)

/**
 * One bookable item: a translator, a vehicle, a property or a local service.
 * All items in phase 1 are demo data (see MockData) and are labelled as such in the UI.
 */
data class ServiceItem(
    val id: String,
    val category: ServiceCategory,
    val title: String,
    val subtitle: String,
    val city: City,
    val imageUrl: String?,          // null → initials avatar (used for translators)
    val avatarText: String? = null,
    val tags: List<String>,         // sub-categories this item belongs to
    val price: Int?,                // example price in CNY, null → "价格面议"
    val priceUnit: String,
    val rating: Double? = null,     // null → no real reviews yet
    val reviewCount: Int = 0,
    val specs: List<Spec>,
    val description: String,
    val highlights: List<String>,
)

enum class SortOrder(val label: String) {
    RECOMMENDED("推荐排序"),
    PRICE_ASC("价格从低到高"),
    PRICE_DESC("价格从高到低"),
}

enum class BookingKind(val label: String) {
    BOOKING("预约"),
    CONSULT("咨询"),
}

enum class BookingStatus(val label: String) {
    PENDING("待确认"),
    CONFIRMED("已确认"),
    CANCELLED("已取消");

    companion object {
        fun fromName(name: String): BookingStatus = entries.firstOrNull { it.name == name } ?: PENDING
    }
}

/** Requirement 8 domain models (mapped from API DTOs). */
data class TravelInfo(
    val city: City,
    val temperature: Double,
    val weatherText: String,
    val windSpeed: Double,
    val cnyToKzt: Double?,
    val rateUpdatedAt: String?,
    /** Set when this value comes from the offline cache written by the background worker. */
    val cachedAt: Long? = null,
)

data class Country(
    val iso2: String,
    val nameZh: String,
    val nameEn: String,
    val capital: String,
    val region: String,
    val incomeLevel: String,
    val population: Long?,
    val populationYear: String?,
    val flagUrl: String,
)
