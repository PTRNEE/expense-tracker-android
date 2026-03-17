package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pattarinee.smartexpensetracker.model.toUiModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.AccountViewModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    transactionViewModel: TransactionViewModel,
    accountViewModel: AccountViewModel
) {

    // ─── State ────────────────────────────────────────────────────────────────
    var selectedAccount by remember { mutableStateOf("All") }
    var accountDropdownExpanded by remember { mutableStateOf(false) }

    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }

    // ─── Data จาก ViewModel (ข้อมูลจริงจาก Room) ─────────────────────────────
    val accountsList by accountViewModel.accounts.collectAsState(initial = emptyList())
    val rawTransactions by transactionViewModel.transactions.collectAsState()
    val totalIncome by transactionViewModel.totalIncome.collectAsState()
    val totalExpense by transactionViewModel.totalExpense.collectAsState()
    val balance = totalIncome - totalExpense

    val accountOptions = listOf("All") + accountsList.map { it.name }

    // ─── Format helpers ───────────────────────────────────────────────────────
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val dayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val thaiCurrency = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    // ─── แปลง Entity → UI model ด้วย extension function ──────────────────────
    val uiTransactions = rawTransactions.map { it.toUiModel(accountsList) }

    // ─── Filter ตามเดือน + account ────────────────────────────────────────────
    val filteredTransactions = uiTransactions.filter { tx ->
        val date = runCatching { sdf.parse(tx.date) }.getOrNull() ?: return@filter false
        val cal = Calendar.getInstance().apply { time = date }

        val sameMonth = cal.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
                cal.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR)
        val matchAccount = selectedAccount == "All" ||
                tx.account == selectedAccount ||
                tx.toAccount == selectedAccount

        sameMonth && matchAccount
    }

    // ─── จัดกลุ่มตามวัน เรียงล่าสุดก่อน ─────────────────────────────────────
    val groupedTransactions = filteredTransactions
        .sortedByDescending { runCatching { sdf.parse(it.date) }.getOrElse { Date(0) } }
        .groupBy { runCatching { dayFormat.format(sdf.parse(it.date)!!) }.getOrElse { "Unknown" } }

    // ─── UI ───────────────────────────────────────────────────────────────────
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ── Summary Card ──────────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Balance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "฿${thaiCurrency.format(balance)}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Income / Expense แถวเดียวกัน
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Income
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Income",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "฿${thaiCurrency.format(totalIncome)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        // Divider กลาง
                        VerticalDivider(
                            modifier = Modifier.height(40.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                        // Expense
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Expense",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "฿${thaiCurrency.format(totalExpense)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFC62828)
                            )
                        }
                    }
                }
            }
        }


        // ── Month Navigator ───────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    currentMonth = Calendar.getInstance().also {
                        it.time = currentMonth.time
                        it.add(Calendar.MONTH, -1)
                    }
                }) { Text("<") }

                Text(
                    text = monthFormat.format(currentMonth.time),
                    style = MaterialTheme.typography.titleMedium
                )

                IconButton(onClick = {
                    currentMonth = Calendar.getInstance().also {
                        it.time = currentMonth.time
                        it.add(Calendar.MONTH, 1)
                    }
                }) { Text(">") }
            }
        }

        // ── Account Filter Dropdown ───────────────────────────────────────────
        item {
            ExposedDropdownMenuBox(
                expanded = accountDropdownExpanded,
                onExpandedChange = { accountDropdownExpanded = !accountDropdownExpanded }
            ) {

                OutlinedTextField(
                    value = selectedAccount,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Account") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(accountDropdownExpanded)
                    },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = accountDropdownExpanded,
                    onDismissRequest = { accountDropdownExpanded = false }
                ) {

                    accountOptions.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedAccount = name
                                accountDropdownExpanded = false
                            }
                        )
                    }

                }

            }
        }

        // ── Section header ────────────────────────────────────────────────────
        item {
            Text(
                text = "Recent Transactions",
                style = MaterialTheme.typography.titleMedium
            )
        }

        // ── Transactions (grouped by day) ─────────────────────────────────────
        if (filteredTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions for this month",
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            groupedTransactions.forEach { (date, txList) ->
                item {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(txList) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        selectedAccount = selectedAccount
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

}