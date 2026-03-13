package com.pattarinee.smartexpensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pattarinee.smartexpensetracker.data.entity.AccountEntity
import com.pattarinee.smartexpensetracker.data.repository.AccountRepository
import kotlinx.coroutines.launch

class AccountViewModel(
    private val repository: AccountRepository
) : ViewModel() {

    val accounts = repository.accounts

    fun addAccount(name: String) {

        viewModelScope.launch {

            repository.insert(
                AccountEntity(name = name)
            )

        }

    }

}