package com.pattarinee.smartexpensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pattarinee.smartexpensetracker.data.entity.AccountEntity
import com.pattarinee.smartexpensetracker.data.repository.AccountRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(
    private val repository: AccountRepository
) : ViewModel() {

    // stateIn ทำให้ collect ครั้งเดียวแม้มีหลาย subscriber
    val accounts = repository.accounts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAccount(name: String) {
        viewModelScope.launch {
            repository.addAccount(name)
        }
    }

    fun updateAccount(account: AccountEntity) {
        viewModelScope.launch {
            repository.update(account)
        }
    }

    fun deleteAccount(account: AccountEntity) {
        viewModelScope.launch {
            repository.delete(account)
        }
    }

}