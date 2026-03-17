package com.pattarinee.smartexpensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import com.pattarinee.smartexpensetracker.data.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransactionViewModel(private val repository: TransactionRepository) : ViewModel() {

    /** รายการธุรกรรมทั้งหมด — TransactionsScreen ใช้ */
    val transactions = repository.transactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * ยอดรวมรายรับ — HomeScreen ใช้
     * map null → 0.0 เพื่อไม่ต้อง handle null ใน UI
     */
    val totalIncome = repository.getTotalByType("income")
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /** ยอดรวมรายจ่าย — HomeScreen ใช้ */
    val totalExpense = repository.getTotalByType("expense")
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /** ยอดคงเหลือ = income - expense */
    val balance = repository.getTotalByType("income")
        .map { income ->
            // รวม income และ expense ใน flow เดียวไม่ได้โดยตรง
            // จึงใช้ totalIncome.value และ totalExpense.value แทน
            // (ค่า stateIn จะพร้อมใช้แล้ว)
            (income ?: 0.0) - totalExpense.value
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // ─── Actions ──────────────────────────────────────────────────────────────

    fun addTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.insert(transaction)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.update(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    fun deleteTransactionById(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

}