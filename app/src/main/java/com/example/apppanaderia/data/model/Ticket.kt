package com.example.apppanaderia.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.apppanaderia.data.database.Converters

@Entity(tableName = "tickets")
@TypeConverters(Converters::class)
data class Ticket(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ticketNumber: Int = 0,
    val clientId: String = "",
    val clientName: String = "",
    val items: List<TicketItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "pending", // "pending" | "paid"
    val createdAt: Long = System.currentTimeMillis()
)
