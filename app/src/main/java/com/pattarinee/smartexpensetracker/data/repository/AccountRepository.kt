package com.pattarinee.smartexpensetracker.data.repository

import com.pattarinee.smartexpensetracker.data.dao.AccountDao
import com.pattarinee.smartexpensetracker.data.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(
    private val accountDao: AccountDao
) {

    val accounts = accountDao.getAllAccounts()

    suspend fun insert(account: AccountEntity) {
        accountDao.insert(account)
    }

}