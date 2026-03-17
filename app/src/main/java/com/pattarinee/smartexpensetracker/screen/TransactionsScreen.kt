package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.pattarinee.smartexpensetracker.model.Transaction
import com.pattarinee.smartexpensetracker.model.TransactionType
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.AccountViewModel
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    transactionViewModel: TransactionViewModel,
    accountViewModel: AccountViewModel
) {

    var selectedAccount by remember { mutableStateOf("All") }
    var expanded by remember { mutableStateOf(false) }

    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }

    val accountsList by accountViewModel.accounts.collectAsState(initial = emptyList())
    val accounts = listOf("All") + accountsList.map { it.name }.distinct()

    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val dayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    // 1. ดึงข้อมูลจาก Database ผ่าน ViewModel
    val databaseTransactions by transactionViewModel.transactions.collectAsState(initial = emptyList())

    // 2. แปลง TransactionEntity (DB) เป็น Transaction (UI Model)
    // โดยหาชื่อบัญชีจาก ID
    val uiTransactions = databaseTransactions.map { entity ->
        val accountName = accountsList.find { it.id == entity.accountId }?.name ?: "Unknown"
        val toAccountName = if (entity.toAccountId != null) {
            accountsList.find { it.id == entity.toAccountId }?.name ?: "Unknown"
        } else null

        Transaction(
            id = entity.id,
            title = entity.title,
            amount = entity.amount,
            type = when (entity.type.lowercase()) {
                "income" -> TransactionType.INCOME
                "transfer" -> TransactionType.TRANSFER
                else -> TransactionType.EXPENSE
            },
            category = "Category", // ในอนาคตควรดึงชื่อหมวดหมู่จาก DB
            account = accountName,
            toAccount = toAccountName,
            date = sdf.format(Date(entity.date))
        )
    }

    // 3. กรองข้อมูลตามเดือนและบัญชีที่เลือก
    val filteredTransactions = uiTransactions.filter {
        val date = try { sdf.parse(it.date) } catch (e: Exception) { null }
        if (date == null) return@filter false
        val cal = Calendar.getInstance()
        cal.time = date

        val isSameMonth = cal.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
                cal.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR)

        val isSelectedAccount = selectedAccount == "All" || 
                                it.account == selectedAccount || 
                                it.toAccount == selectedAccount

        isSameMonth && isSelectedAccount
    }

    // 4. จัดกลุ่มตามวันที่
    val groupedTransactions = filteredTransactions
        .sortedByDescending { try { sdf.parse(it.date) } catch (e: Exception) { Date(0) } }
        .groupBy { try { dayFormat.format(sdf.parse(it.date)!!) } catch (e: Exception) { "Unknown" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {

            IconButton(
                onClick = {
                    val newMonth = Calendar.getInstance()
                    newMonth.time = currentMonth.time
                    newMonth.add(Calendar.MONTH, -1)
                    currentMonth = newMonth
                }
            ) {
                Text("<")
            }

            Text(
                text = monthFormat.format(currentMonth.time),
                style = MaterialTheme.typography.titleMedium
            )

            IconButton(
                onClick = {
                    val newMonth = Calendar.getInstance()
                    newMonth.time = currentMonth.time
                    newMonth.add(Calendar.MONTH, 1)
                    currentMonth = newMonth
                }
            ) {
                Text(">")
            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {

            OutlinedTextField(
                value = selectedAccount,
                onValueChange = {},
                readOnly = true,
                label = { Text("Account") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                accounts.forEach {

                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            selectedAccount = it
                            expanded = false
                        }
                    )

                }

            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. แสดงผลรายการ
        if (filteredTransactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No transactions for this month")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groupedTransactions.forEach { (date, items) ->
                    item {
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(items) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            selectedAccount = selectedAccount
                        )
                    }
                }
            }
        }

    }
}

@Composable
fun TransactionItem(transaction: Transaction, selectedAccount: String) {

    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    val date = try { sdf.parse(transaction.date) } catch (e: Exception) { null }

    val fmt = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val formattedAmount = "฿${fmt.format(transaction.amount)}"

    if (transaction.type == TransactionType.TRANSFER) {

        val showOut =
            selectedAccount == "All" ||
                    transaction.account == selectedAccount

        val showIn =
            selectedAccount == "All" ||
                    transaction.toAccount == selectedAccount

        Column {

            if (showOut) {
                // Transfer Out
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(transaction.account)
                            Text(
                                text = "Transfer to ${transaction.toAccount}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = if (date != null) timeFormat.format(date) else "--:--",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(
                            text = "-$formattedAmount",
                            color = Color(0xFF1565C0)
                        )
                    }
                }
            }

            if (showOut && showIn) {
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (showIn) {
                // Transfer In
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(transaction.toAccount ?: "")
                            Text(
                                text = "Transfer from ${transaction.account}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = if (date != null) timeFormat.format(date) else "--:--",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(
                            text = "+$formattedAmount",
                            color = Color(0xFF1565C0)
                        )
                    }
                }
            }

        }

    } else {
        val amountText =
            if (transaction.type == TransactionType.INCOME)
                "+$formattedAmount"
            else
                "-$formattedAmount"

        val color =
            if (transaction.type == TransactionType.INCOME)
                Color(0xFF2E7D32)
            else
                Color(0xFFC62828)

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {

                    Text(transaction.title)

                    Text(
                        text = "${transaction.category} • ${transaction.account}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = if (date != null) timeFormat.format(date) else "--:--",
                        style = MaterialTheme.typography.labelSmall
                    )

                }

                Text(
                    text = amountText,
                    color = color
                )

            }

        }
    }

}
