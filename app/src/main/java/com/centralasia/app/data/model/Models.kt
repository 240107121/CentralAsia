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
        title = "Translation",
        subtitle = "Chinese · Russian · Kazakh for business and daily life",
        subCategories = listOf("Business escort", "Conference interpreting", "Business negotiation", "Exhibition", "Daily life interpreting", "Travel escort"),
        bookingKind = BookingKind.BOOKING,
        actionLabel = "Book now",
    ),
    FLEET(
        key = "fleet",
        title = "Fleet",
        subtitle = "Airport transfers · Business reception · Private & charter",
        subCategories = listOf("Airport transfer", "Business reception", "Private car", "Charter", "City rides", "Intercity inquiry"),
        bookingKind = BookingKind.BOOKING,
        actionLabel = "Book now",
    ),
    PROPERTY(
        key = "property",
        title = "Featured Properties",
        subtitle = "Premium apartments · Rentals · Commercial",
        subCategories = listOf("Premium apartment", "Rental", "Commercial property", "Property advice", "On-site viewing"),
        bookingKind = BookingKind.CONSULT,
        actionLabel = "Contact advisor",
    ),
    LOCAL(
        key = "local",
        title = "Local Services",
        subtitle = "Business trips · Connections · Living advice",
        subCategories = listOf("Local life", "Business trip", "Business connections", "Travel Advice", "Daily life services"),
        bookingKind = BookingKind.CONSULT,
        actionLabel = "Ask now",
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
        "almaty", "Almaty", "Almaty", "Kazakhstan", 43.2389, 76.8897, true,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cc/Wv_Almaty_banner.jpg/960px-Wv_Almaty_banner.jpg",
    ),
    ASTANA(
        "astana", "Astana", "Astana", "Kazakhstan", 51.1694, 71.4491, true,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a5/Night_at_Esil_District%2C_Astana_%28P1190721%29.jpg/960px-Night_at_Esil_District%2C_Astana_%28P1190721%29.jpg",
    ),
    TASHKENT(
        "tashkent", "Tashkent", "Tashkent", "Uzbekistan", 41.2995, 69.2401, false,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/2/28/Tashkent_2023.jpg/960px-Tashkent_2023.jpg",
    ),
    BISHKEK(
        "bishkek", "Bishkek", "Bishkek", "Kyrgyzstan", 42.8746, 74.5698, false,
        "https://upload.wikimedia.org/wikipedia/commons/thumb/3/31/Bishkek_City.jpg/960px-Bishkek_City.jpg",
    );

    companion object {
        val serviceCities: List<City> = entries.filter { it.available }
        fun fromKey(key: String?): City? = entries.firstOrNull { it.key == key }
    }
}

/** A single labelled attribute shown on detail pages (e.g. Seats · 5 seats). */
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
    val price: Int?,                // example price in CNY, null → "Price on request"
    val priceUnit: String,
    val rating: Double? = null,     // null → no real reviews yet
    val reviewCount: Int = 0,
    val specs: List<Spec>,
    val description: String,
    val highlights: List<String>,
)

enum class SortOrder(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_ASC("Price: low to high"),
    PRICE_DESC("Price: high to low"),
}

enum class BookingKind(val label: String) {
    BOOKING("Booking"),
    CONSULT("Inquiry"),
}

enum class BookingStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled");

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
