package com.pattarinee.smartexpensetracker.data.dao

import androidx.room.*
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // ─── Read ──────────────────────────────────────────────────────────────────

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAll(): Flow<List<TransactionEntity>>

    /** ดึงเฉพาะ type ที่ต้องการ เช่น "income" / "expense" */
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC")
    fun getByType(type: String): Flow<List<TransactionEntity>>

    /**
     * ดึง transaction ของ account ใดก็ได้ (ทั้ง from และ to)
     * ใช้สำหรับ filter ใน TransactionsScreen
     */
    @Query("""
        SELECT * FROM transactions
        WHERE accountId = :accountId OR toAccountId = :accountId
        ORDER BY date DESC
    """)
    fun getByAccount(accountId: Int): Flow<List<TransactionEntity>>

    /**
     * SUM รายรับ/รายจ่ายทั้งหมด — ใช้ใน HomeScreen
     * คืน null ถ้ายังไม่มีรายการ จึงใช้ Double? และ coerceAtLeast(0.0) ใน ViewModel
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type")
    fun getTotalByType(type: String): Flow<Double?>

    // ─── Write ─────────────────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Int)

}