package com.pattarinee.smartexpensetracker.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pattarinee.smartexpensetracker.data.dao.*
import com.pattarinee.smartexpensetracker.data.entity.*

/**
 * เพิ่ม CategoryEntity และ CategoryDao
 * version เพิ่มจาก 1 → 2 เพราะเพิ่มตารางใหม่
 *
 * ถ้ามี production data อยู่แล้วให้ทำ Migration แทน fallbackToDestructiveMigration
 */
@Database(
    entities = [
        TransactionEntity::class,
        AccountEntity::class,
        CategoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
}
