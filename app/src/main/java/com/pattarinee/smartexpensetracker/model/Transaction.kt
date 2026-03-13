package com.pattarinee.smartexpensetracker.model

data class Transaction(
    val id: Int,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val account: String,
    val toAccount: String? = null,
    val date: String
)