package com.pattarinee.smartexpensetracker.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pattarinee.smartexpensetracker.data.dao.*
import com.pattarinee.smartexpensetracker.data.entity.*

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
}