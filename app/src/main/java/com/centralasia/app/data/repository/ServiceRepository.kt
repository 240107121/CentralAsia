package com.centralasia.app.data.repository

import com.centralasia.app.data.local.FavoriteDao
import com.centralasia.app.data.local.FavoriteEntity
import com.centralasia.app.data.mock.MockData
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Service catalogue (demo data for now) + favorites stored in Room.
 * When a real backend exists, only this class needs to change.
 */
class ServiceRepository(private val favoriteDao: FavoriteDao) {

    private val items: List<ServiceItem> = MockData.items

    fun getItem(id: String): ServiceItem? = items.firstOrNull { it.id == id }

    /** Items for the home page: current city first. */
    fun recommended(category: ServiceCategory, city: City, limit: Int = 6): List<ServiceItem> =
        items.filter { it.category == category }
            .sortedByDescending { it.city == city }
            .take(limit)

    /** Search + filter + sort used by the Listing and Search screens. */
    fun query(
        category: ServiceCategory? = null,
        query: String = "",
        city: City? = null,
        tag: String? = null,
        sortOrder: SortOrder = SortOrder.RECOMMENDED,
    ): List<ServiceItem> {
        val q = query.trim()
        val filtered = items.filter { item ->
            (category == null || item.category == category) &&
                (city == null || item.city == city) &&
                (tag == null || tag in item.tags) &&
                (q.isEmpty() || item.matches(q))
        }
        return when (sortOrder) {
            SortOrder.RECOMMENDED -> filtered
            // Items without a price ("price on request") always go last.
            SortOrder.PRICE_ASC -> filtered.sortedWith(compareBy(nullsLast<Int>()) { it.price })
            SortOrder.PRICE_DESC -> filtered.sortedWith(compareByDescending<ServiceItem> { it.price != null }.thenByDescending { it.price })
        }
    }

    private fun ServiceItem.matches(q: String): Boolean =
        title.contains(q, ignoreCase = true) ||
            subtitle.contains(q, ignoreCase = true) ||
            category.title.contains(q) ||
            city.zh.contains(q) ||
            tags.any { it.contains(q) } ||
            specs.any { it.value.contains(q, ignoreCase = true) }

    // ----- Favorites (Room) -----

    val favoriteIds: Flow<Set<String>> =
        favoriteDao.observeAll().map { list -> list.map { it.itemId }.toSet() }

    val favoriteItems: Flow<List<ServiceItem>> =
        favoriteDao.observeAll().map { list -> list.mapNotNull { getItem(it.itemId) } }

    fun isFavorite(itemId: String): Flow<Boolean> = favoriteDao.observeIsFavorite(itemId)

    suspend fun toggleFavorite(item: ServiceItem) {
        if (favoriteDao.isFavorite(item.id)) {
            favoriteDao.delete(item.id)
        } else {
            favoriteDao.insert(FavoriteEntity(itemId = item.id, category = item.category.key))
        }
    }
}
