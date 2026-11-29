package com.centralasia.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A service item the user has saved to favorites. */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val itemId: String,
    val category: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * A booking or consultation request submitted from the Booking form.
 * kind = BookingKind.name, status = BookingStatus.name.
 */
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val category: String,
    val serviceType: String,
    val itemId: String?,
    val itemTitle: String?,
    val city: String,
    val date: String,
    val time: String,
    val location: String,
    val requirement: String,
    val contactName: String,
    val contactPhone: String,
    val status: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
