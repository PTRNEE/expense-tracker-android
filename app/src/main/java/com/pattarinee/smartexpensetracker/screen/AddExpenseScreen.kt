package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import com.pattarinee.smartexpensetracker.data.FakeDatabase
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import com.pattarinee.smartexpensetracker.model.Transaction
import com.pattarinee.smartexpensetracker.model.TransactionType
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    transactionViewModel: TransactionViewModel
) {

    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    var category by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }

    var account by remember { mutableStateOf("") }
    var accountExpanded by remember { mutableStateOf(false) }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var newCategory by remember { mutableStateOf("") }

    var showAccountDialog by remember { mutableStateOf(false) }
    var newAccount by remember { mutableStateOf("") }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    var date by remember { mutableStateOf(dateFormat.format(Date())) }

    var showDatePicker by remember { mutableStateOf(false) }

    var showTimePicker by remember { mutableStateOf(false) }

    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Add Expense",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = !categoryExpanded }
        ) {

            OutlinedTextField(
                value = category,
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

                FakeDatabase.expenseCategories.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            category = it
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

        ExposedDropdownMenuBox(
            expanded = accountExpanded,
            onExpandedChange = { accountExpanded = !accountExpanded }
        ) {

            OutlinedTextField(
                value = account,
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

                FakeDatabase.accounts.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            account = it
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

        OutlinedTextField(
            value = date,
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

        Button(
            onClick = {

                if (title.isNotEmpty() && amount.isNotEmpty()) {

                    val transaction = Transaction(
                        id = FakeDatabase.transactions.size + 1,
                        title = title,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        type = TransactionType.EXPENSE,
                        category = category,
                        account = account,
                        date = date
                    )

                    transactionViewModel.addTransaction(
                        TransactionEntity(
                            title = title,
                            amount = amount.toDouble(),
                            type = "expense",
                            categoryId = null,
                            accountId = 1,
                            toAccountId = null,
                            date = System.currentTimeMillis()
                        )
                    )

                    title = ""
                    amount = ""
                    category = ""
                    account = ""
                    date = dateFormat.format(Date())
                }

            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Save Expense")

        }

        if (showDatePicker) {

            val datePickerState = rememberDatePickerState()

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {

                    TextButton(
                        onClick = {

                            selectedDateMillis = datePickerState.selectedDateMillis

                            showDatePicker = false
                            showTimePicker = true

                        }
                    ) {
                        Text("OK")
                    }

                }
            ) {

                DatePicker(state = datePickerState)

            }

        }

        if (showTimePicker) {

            val timePickerState = rememberTimePickerState()

            AlertDialog(
                onDismissRequest = { showTimePicker = false },

                confirmButton = {

                    TextButton(
                        onClick = {

                            val calendar = Calendar.getInstance()

                            selectedDateMillis?.let {
                                calendar.timeInMillis = it
                            }

                            calendar.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            calendar.set(Calendar.MINUTE, timePickerState.minute)

                            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            date = sdf.format(calendar.time)

                            showTimePicker = false

                        }
                    ) {
                        Text("OK")
                    }

                },
                text = {
                    TimePicker(state = timePickerState)
                }

            )

        }

        if (showCategoryDialog) {

            AlertDialog(
                onDismissRequest = { showCategoryDialog = false },
                confirmButton = {

                    TextButton(
                        onClick = {

                            if (newCategory.isNotBlank()) {
                                FakeDatabase.expenseCategories.add(newCategory)
                            }

                            newCategory = ""
                            showCategoryDialog = false

                        }
                    ) {
                        Text("Add")
                    }

                },
                dismissButton = {

                    TextButton(
                        onClick = { showCategoryDialog = false }
                    ) {
                        Text("Cancel")
                    }

                },
                title = { Text("Add Category") },

                text = {

                    OutlinedTextField(
                        value = newCategory,
                        onValueChange = { newCategory = it },
                        label = { Text("Category name") }
                    )

                }
            )

        }

        if (showAccountDialog) {

            AlertDialog(
                onDismissRequest = { showAccountDialog = false },
                confirmButton = {

                    TextButton(
                        onClick = {

                            if (newAccount.isNotBlank()) {
                                FakeDatabase.accounts.add(newAccount)
                            }

                            newAccount = ""
                            showAccountDialog = false

                        }
                    ) {
                        Text("Add")
                    }

                },
                dismissButton = {

                    TextButton(
                        onClick = { showAccountDialog = false }
                    ) {
                        Text("Cancel")
                    }

                },
                title = { Text("Add Account") },

                text = {

                    OutlinedTextField(
                        value = newAccount,
                        onValueChange = { newAccount = it },
                        label = { Text("Account name") }
                    )

                }
            )

        }

    }

}