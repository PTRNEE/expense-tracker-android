package com.pattarinee.smartexpensetracker.data.repository

import com.pattarinee.smartexpensetracker.data.dao.AccountDao
import com.pattarinee.smartexpensetracker.data.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val dao: AccountDao) {

    val accounts: Flow<List<AccountEntity>> = dao.getAllAccounts()

    suspend fun insert(account: AccountEntity) = dao.insert(account)

    suspend fun update(account: AccountEntity) = dao.update(account)

    suspend fun delete(account: AccountEntity) = dao.delete(account)

    suspend fun addAccount(name: String) {
        dao.insert(AccountEntity(name = name))
    }
}