package com.centralasia.app.ui.navigation

import android.net.Uri
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.model.ServiceCategory

/** All navigation routes and helpers that build them with arguments. */
object Routes {
    // Bottom-bar tabs
    const val HOME = "home"
    const val SERVICES = "services"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"

    // Secondary screens
    const val LISTING = "listing/{category}?query={query}"
    const val DETAIL = "detail/{itemId}"
    const val BOOKING = "booking?itemId={itemId}&category={category}&bookingId={bookingId}"
    const val RECORDS = "records/{kind}"
    const val LOGIN = "login"
    const val SEARCH = "search"
    const val COUNTRIES = "countries"
    const val INFO = "info/{doc}"
    const val BACKGROUND_TASKS = "background_tasks"

    object Args {
        const val CATEGORY = "category"
        const val QUERY = "query"
        const val ITEM_ID = "itemId"
        const val BOOKING_ID = "bookingId"
        const val KIND = "kind"
        const val DOC = "doc"
    }

    fun listing(category: ServiceCategory, query: String = "") =
        "listing/${category.key}?query=${Uri.encode(query)}"

    /** Passes the item ID to the detail screen (navigation argument requirement). */
    fun detail(itemId: String) = "detail/$itemId"

    fun booking(itemId: String? = null, category: ServiceCategory? = null, bookingId: Long = 0L): String =
        buildString {
            append("booking?bookingId=$bookingId")
            if (itemId != null) append("&itemId=$itemId")
            if (category != null) append("&category=${category.key}")
        }

    fun records(kind: BookingKind) = "records/${kind.name}"

    fun info(doc: InfoDoc) = "info/${doc.name}"
}

enum class InfoDoc(val title: String) {
    AGREEMENT("Terms of Service"),
    PRIVACY("Privacy Policy"),
    ABOUT("About Us"),
}
