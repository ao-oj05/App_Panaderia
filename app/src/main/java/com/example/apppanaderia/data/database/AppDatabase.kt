package com.example.apppanaderia.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.apppanaderia.data.dao.ProductDao
import com.example.apppanaderia.data.dao.TicketDao
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.data.model.Ticket

@Database(entities = [Product::class, Ticket::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun ticketDao(): TicketDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        private const val DB_NAME = "panaderia_db"

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration() // en dev; cambiar en prod
                .build()
    }
}
