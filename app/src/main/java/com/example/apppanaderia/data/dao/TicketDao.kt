package com.example.apppanaderia.data.dao

import androidx.room.*
import com.example.apppanaderia.data.model.Ticket
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {

    @Query("SELECT * FROM tickets ORDER BY createdAt DESC")
    fun getAllTickets(): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE status = :status ORDER BY createdAt DESC")
    fun getTicketsByStatus(status: String = "pending"): Flow<List<Ticket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: Ticket): Long

    @Update
    suspend fun update(ticket: Ticket)

    @Delete
    suspend fun delete(ticket: Ticket)

    @Query("DELETE FROM tickets")
    suspend fun clearAll()
}
