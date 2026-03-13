package com.pattarinee.smartexpensetracker.data

import androidx.compose.runtime.mutableStateListOf
import com.pattarinee.smartexpensetracker.model.Transaction

object FakeDatabase {

    val transactions = mutableListOf<Transaction>()

    val incomeCategories = mutableStateListOf(
        "Salary",
        "Bonus",
        "Investment",
        "Gift"
    )

    val expenseCategories = mutableStateListOf(
        "Food",
        "Transport",
        "Shopping",
        "Bills"
    )

    val accounts = mutableStateListOf(
        "Cash",
        "Bank",
        "Wallet"
    )

}