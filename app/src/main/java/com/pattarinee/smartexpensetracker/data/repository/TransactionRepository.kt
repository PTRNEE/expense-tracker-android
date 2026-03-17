package com.pattarinee.smartexpensetracker.data.repository

import com.pattarinee.smartexpensetracker.data.dao.TransactionDao
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {

    val transactions: Flow<List<TransactionEntity>> = dao.getAll()

    fun getByType(type: String): Flow<List<TransactionEntity>> = dao.getByType(type)

    fun getByAccount(accountId: Int): Flow<List<TransactionEntity>> = dao.getByAccount(accountId)

    /** Flow<Double?> — null หมายความว่ายังไม่มีรายการ */
    fun getTotalByType(type: String): Flow<Double?> = dao.getTotalByType(type)

    suspend fun insert(transaction: TransactionEntity) = dao.insert(transaction)

    suspend fun update(transaction: TransactionEntity) = dao.update(transaction)

    suspend fun delete(transaction: TransactionEntity) = dao.delete(transaction)

    suspend fun deleteById(id: Int) = dao.deleteById(id)

}