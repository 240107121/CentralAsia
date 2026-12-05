package com.centralasia.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    /** Read: observed as a Flow so the UI updates automatically when favorites change. */
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId)")
    fun observeIsFavorite(itemId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId)")
    suspend fun isFavorite(itemId: String): Boolean

    /** Create */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    /** Delete */
    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun delete(itemId: String)
}

@Dao
interface BookingDao {
    /** Read (all records, newest first) */
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE kind = :kind ORDER BY createdAt DESC")
    fun observeByKind(kind: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getById(id: Long): BookingEntity?

    /** Requirement 10 – used by BookingReminderWorker: records on [dates] that are not cancelled. */
    @Query("SELECT * FROM bookings WHERE date IN (:dates) AND status != 'CANCELLED' ORDER BY date, time")
    suspend fun getActiveOn(dates: List<String>): List<BookingEntity>

    /** Create – returns the generated row id */
    @Insert
    suspend fun insert(booking: BookingEntity): Long

    /** Update */
    @Update
    suspend fun update(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long)

    /** Delete */
    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun delete(id: Long)
}
