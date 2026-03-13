package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.pattarinee.smartexpensetracker.data.FakeDatabase
import com.pattarinee.smartexpensetracker.model.Transaction
import com.pattarinee.smartexpensetracker.model.TransactionType
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    transactionViewModel: TransactionViewModel
) {

    var selectedAccount by remember { mutableStateOf("All") }
    var expanded by remember { mutableStateOf(false) }

    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }

    val accounts = listOf("All") + FakeDatabase.accounts

    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    val filteredTransactions =
        FakeDatabase.transactions.filter {

            val date = sdf.parse(it.date)

            val cal = Calendar.getInstance()
            cal.time = date!!

            cal.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
            cal.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
            (
                selectedAccount == "All" ||
                it.account == selectedAccount ||
                it.toAccount == selectedAccount
            )

        }

    val sortedTransactions =
        filteredTransactions.sortedByDescending { sdf.parse(it.date) }

    val dayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    val groupedTransactions =
        sortedTransactions.groupBy {
            dayFormat.format(sdf.parse(it.date)!!)
        }

    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    val transactions by transactionViewModel.transactions.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            IconButton(
                onClick = {
                    currentMonth = Calendar.getInstance().apply {
                        time = currentMonth.time
                        add(Calendar.MONTH, -1)
                    }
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
                    currentMonth = Calendar.getInstance().apply {
                        time = currentMonth.time
                        add(Calendar.MONTH, 1)
                    }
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
                modifier = Modifier.menuAnchor()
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

        LazyColumn {

            items(transactions) { transaction ->

                Row {
                    Text(transaction.title)

                    Spacer(modifier = Modifier.weight(1f))

                    Text(transaction.amount.toString())
                }

            }

        }

    }
}

@Composable
fun TransactionItem(transaction: Transaction, selectedAccount: String) {

    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    val date = sdf.parse(transaction.date)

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
                                text = "Transfer Out",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Text(
                                text = timeFormat.format(date!!),
                                style = MaterialTheme.typography.labelSmall
                            )

                        }

                        Text(
                            text = "-${transaction.amount}",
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
                                text = "Transfer In",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Text(
                                text = timeFormat.format(date!!),
                                style = MaterialTheme.typography.labelSmall
                            )

                        }

                        Text(
                            text = "+${transaction.amount}",
                            color = Color(0xFF1565C0)
                        )

                    }

                }
            }

        }

    } else {
        val amountText =
            if (transaction.type == TransactionType.INCOME)
                "+${transaction.amount}"
            else
                "-${transaction.amount}"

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
                        text = timeFormat.format(date!!),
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