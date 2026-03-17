package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import com.pattarinee.smartexpensetracker.ui.viewmodel.AccountViewModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.CategoryViewModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * หน้าเดียวสำหรับบันทึกทั้ง Income และ Expense
 * แยกกันด้วย parameter [isIncome]
 *
 * ก่อนหน้านี้มี AddIncomeScreen.kt และ AddExpenseScreen.kt แยกกัน
 * แต่โค้ดซ้ำกัน ~90% จึงรวมเป็นไฟล์เดียว
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    isIncome: Boolean,
    transactionViewModel: TransactionViewModel,
    accountViewModel: AccountViewModel,
    categoryViewModel: CategoryViewModel  // ใช้ Room แทน FakeDatabase
) {
    // ---------- form state ----------
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedAccountName by remember { mutableStateOf("") }

    // ---------- dropdown expand state ----------
    var categoryExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }

    // ---------- dialog state ----------
    var showCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var showAccountDialog by remember { mutableStateOf(false) }
    var newAccountName by remember { mutableStateOf("") }

    // ---------- date/time state ----------
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    var displayDate by remember { mutableStateOf(dateFormat.format(Date())) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // ---------- data from Room ----------
    val accounts by accountViewModel.accounts.collectAsState(initial = emptyList())

    // ดึง category ตาม type จาก Room ผ่าน CategoryViewModel
    val transactionType = if (isIncome) "income" else "expense"
    val categories by categoryViewModel.getCategoriesByType(transactionType)
        .collectAsState(initial = emptyList())

    // ---------- UI ----------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = if (isIncome) "Add Income" else "Add Expense",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Amount
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Dropdown (ข้อมูลจาก Room)
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = !categoryExpanded }
        ) {
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            selectedCategory = cat.name
                            categoryExpanded = false
                        }
                    )
                }
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("+ Add Category") },
                    onClick = {
                        categoryExpanded = false
                        showCategoryDialog = true
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Account Dropdown
        ExposedDropdownMenuBox(
            expanded = accountExpanded,
            onExpandedChange = { accountExpanded = !accountExpanded }
        ) {
            OutlinedTextField(
                value = selectedAccountName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select account") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accountExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = accountExpanded,
                onDismissRequest = { accountExpanded = false }
            ) {
                accounts.forEach { acc ->
                    DropdownMenuItem(
                        text = { Text(acc.name) },
                        onClick = {
                            selectedAccountName = acc.name
                            accountExpanded = false
                        }
                    )
                }
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("+ Add Account") },
                    onClick = {
                        accountExpanded = false
                        showAccountDialog = true
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Date field
        OutlinedTextField(
            value = displayDate,
            onValueChange = {},
            label = { Text("Date") },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pick date")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Save Button
        Button(
            onClick = {
                val accountId = accounts.find { it.name == selectedAccountName }?.id ?: return@Button
                if (title.isBlank() || amount.isBlank()) return@Button

                transactionViewModel.addTransaction(
                    TransactionEntity(
                        title = title,
                        amount = amount.toDouble(),
                        type = transactionType,
                        categoryId = null, // TODO: เชื่อม Category ID เมื่อ CategoryDao พร้อม
                        accountId = accountId,
                        toAccountId = null,
                        date = selectedDateMillis ?: System.currentTimeMillis()
                    )
                )

                // reset form
                title = ""
                amount = ""
                selectedCategory = ""
                selectedAccountName = ""
                displayDate = dateFormat.format(Date())
                selectedDateMillis = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isIncome) "Save Income" else "Save Expense")
        }

        // ─── Date Picker Dialog ────────────────────────────────────────────────
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                        showTimePicker = true
                    }) { Text("OK") }
                }
            ) { DatePicker(state = datePickerState) }
        }

        // ─── Time Picker Dialog ────────────────────────────────────────────────
        if (showTimePicker) {
            val timePickerState = rememberTimePickerState()
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val calendar = Calendar.getInstance()
                        selectedDateMillis?.let {
                            // DatePicker ส่งค่าเป็น UTC midnight จึงต้องแปลงก่อน
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            utcCal.timeInMillis = it
                            calendar.set(
                                utcCal.get(Calendar.YEAR),
                                utcCal.get(Calendar.MONTH),
                                utcCal.get(Calendar.DAY_OF_MONTH)
                            )
                        }
                        calendar.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        calendar.set(Calendar.MINUTE, timePickerState.minute)
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)

                        selectedDateMillis = calendar.timeInMillis
                        displayDate = dateFormat.format(calendar.time)
                        showTimePicker = false
                    }) { Text("OK") }
                },
                text = { TimePicker(state = timePickerState) }
            )
        }

        // ─── Add Category Dialog ───────────────────────────────────────────────
        if (showCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showCategoryDialog = false },
                title = { Text("Add Category") },
                text = {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("Category name") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newCategoryName.isNotBlank()) {
                            // บันทึกลง Room ผ่าน CategoryViewModel
                            categoryViewModel.addCategory(newCategoryName, transactionType)
                        }
                        newCategoryName = ""
                        showCategoryDialog = false
                    }) { Text("Add") }
                },
                dismissButton = {
                    TextButton(onClick = { showCategoryDialog = false }) { Text("Cancel") }
                }
            )
        }

        // ─── Add Account Dialog ────────────────────────────────────────────────
        if (showAccountDialog) {
            AlertDialog(
                onDismissRequest = { showAccountDialog = false },
                title = { Text("Add Account") },
                text = {
                    OutlinedTextField(
                        value = newAccountName,
                        onValueChange = { newAccountName = it },
                        label = { Text("Account name") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newAccountName.isNotBlank()) {
                            accountViewModel.addAccount(newAccountName)
                        }
                        newAccountName = ""
                        showAccountDialog = false
                    }) { Text("Add") }
                },
                dismissButton = {
                    TextButton(onClick = { showAccountDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}