package com.pattarinee.smartexpensetracker.data.repository

import com.pattarinee.smartexpensetracker.data.dao.TransactionDao
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val dao: TransactionDao
) {

    val transactions: Flow<List<TransactionEntity>> = dao.getAll()

    suspend fun insert(transaction: TransactionEntity) {
        dao.insert(transaction)
    }

}