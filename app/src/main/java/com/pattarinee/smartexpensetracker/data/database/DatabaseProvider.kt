package com.pattarinee.smartexpensetracker.data.database

import android.content.Context
import androidx.room.Room
import com.pattarinee.smartexpensetracker.data.repository.AccountRepository
import com.pattarinee.smartexpensetracker.data.repository.CategoryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Singleton ที่สร้าง AppDatabase เพียงครั้งเดียว
 *
 * เพิ่ม [seedInitialData] เพื่อ:
 * 1. ใส่ default accounts (Cash, Bank, Wallet)
 * 2. ใส่ default categories แทน FakeDatabase
 *
 * ใช้ IGNORE strategy ใน Dao ทำให้เรียกซ้ำได้โดยไม่ duplicate
 */
object DatabaseProvider {

    @Volatile
    private var instance: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return instance ?: synchronized(this) {

            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "expense_db"
            )
            .fallbackToDestructiveMigration()
            .build().also { instance = it }
        }
    }

    /**
     * Seed ข้อมูลเริ่มต้น — เรียกจาก MainActivity ใน LaunchedEffect(Unit)
     * ปลอดภัยที่จะเรียกซ้ำเพราะ Dao ใช้ OnConflictStrategy.IGNORE
     */
    fun seedInitialData(context: Context) {
        val db = getDatabase(context)
        CoroutineScope(Dispatchers.IO).launch {
            // Default accounts
            AccountRepository(db.accountDao()).apply {
                addAccount("Cash")
                addAccount("Bank")
                addAccount("Wallet")
            }
            // Default categories (แทน FakeDatabase)
            CategoryRepository(db.categoryDao()).seedDefaults()
        }
    }
}
