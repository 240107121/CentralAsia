package com.centralasia.app.data.repository

import com.centralasia.app.data.local.BookingDao
import com.centralasia.app.data.local.BookingEntity
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.model.BookingStatus
import kotlinx.coroutines.flow.Flow

/** Requirement 9 – Repository for local CRUD on booking / consultation records. */
class BookingRepository(private val bookingDao: BookingDao) {

    fun observeBookings(kind: BookingKind? = null): Flow<List<BookingEntity>> =
        if (kind == null) bookingDao.observeAll() else bookingDao.observeByKind(kind.name)

    /** Active (not cancelled) records whose service date is one of [dates] ("yyyy-MM-dd"). */
    suspend fun activeOn(dates: List<String>): List<BookingEntity> = bookingDao.getActiveOn(dates)

    suspend fun getBooking(id: Long): BookingEntity? = bookingDao.getById(id)

    /** Create when id == 0, otherwise Update. Returns the record id. */
    suspend fun save(booking: BookingEntity): Long =
        if (booking.id == 0L) {
            bookingDao.insert(booking)
        } else {
            bookingDao.update(booking.copy(updatedAt = System.currentTimeMillis()))
            booking.id
        }

    suspend fun cancel(id: Long) =
        bookingDao.updateStatus(id, BookingStatus.CANCELLED.name, System.currentTimeMillis())

    suspend fun delete(id: Long) = bookingDao.delete(id)
}
