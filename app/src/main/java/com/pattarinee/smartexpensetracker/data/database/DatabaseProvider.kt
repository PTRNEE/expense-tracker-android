package com.pattarinee.smartexpensetracker.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    private var instance: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {

        return instance ?: synchronized(this) {

            val db = Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "expense_db"
            ).build()

            instance = db
            db
        }
    }
}