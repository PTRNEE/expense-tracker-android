package com.pattarinee.smartexpensetracker.model

import com.pattarinee.smartexpensetracker.data.entity.*
import java.text.SimpleDateFormat
import java.util.*

enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER;

    companion object {
        fun fromString(value: String): TransactionType = when (value.lowercase()) {
            "income"   -> INCOME
            "transfer" -> TRANSFER
            else       -> EXPENSE
        }
    }
}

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

// ─── Extension function ────────────────────────────────────────────────────────
// แปลง TransactionEntity (Room) → Transaction (UI)
// เดิมทำ mapping ซ้ำๆ ใน TransactionsScreen — ย้ายมาไว้ที่นี่จุดเดียว
private val DATE_FORMAT = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

fun TransactionEntity.toUiModel(
    accounts: List<AccountEntity>,
    categoryName: String = "Category"    // TODO: เชื่อม CategoryDao เมื่อพร้อม
): Transaction {
    val accountName   = accounts.find { it.id == accountId }?.name ?: "Unknown"
    val toAccountName = toAccountId?.let { id ->
        accounts.find { it.id == id }?.name ?: "Unknown"
    }
    return Transaction(
        id        = id,
        title     = title,
        amount    = amount,
        type      = TransactionType.fromString(type),
        category  = categoryName,
        account   = accountName,
        toAccount = toAccountName,
        date      = DATE_FORMAT.format(Date(date))
    )
}