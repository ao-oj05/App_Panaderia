package com.example.apppanaderia.data.database

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.apppanaderia.data.model.TicketItem

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun ticketItemsToString(items: List<TicketItem>): String = gson.toJson(items)

    @TypeConverter
    fun stringToTicketItems(value: String): List<TicketItem> {
        val listType = object : TypeToken<List<TicketItem>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }
}
