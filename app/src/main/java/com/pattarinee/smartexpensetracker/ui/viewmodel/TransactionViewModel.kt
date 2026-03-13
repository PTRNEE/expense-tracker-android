package com.pattarinee.smartexpensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import com.pattarinee.smartexpensetracker.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    val transactions = repository.transactions

    fun addTransaction(transaction: TransactionEntity) {

        viewModelScope.launch {
            repository.insert(transaction)
        }

    }
}