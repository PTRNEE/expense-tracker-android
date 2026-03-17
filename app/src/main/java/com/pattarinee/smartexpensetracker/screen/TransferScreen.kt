package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
//import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import com.pattarinee.smartexpensetracker.data.entity.TransactionEntity
import com.pattarinee.smartexpensetracker.ui.viewmodel.AccountViewModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    transactionViewModel: TransactionViewModel,
    accountViewModel: AccountViewModel
) {

    var fromAccount by remember { mutableStateOf("") }
    var toAccount by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    var expandedFrom by remember { mutableStateOf(false) }
    var expandedTo by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    var date by remember { mutableStateOf(dateFormat.format(Date())) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }

    val accounts by accountViewModel.accounts.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Transfer",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            Column{

                // FROM ACCOUNT
                ExposedDropdownMenuBox(
                    expanded = expandedFrom,
                    onExpandedChange = { expandedFrom = !expandedFrom }
                ) {

                    OutlinedTextField(
                        value = fromAccount,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("From Account") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expandedFrom)
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedFrom,
                        onDismissRequest = { expandedFrom = false }
                    ) {

                        accounts.forEach { account ->

                            DropdownMenuItem(
                                text = { Text(account.name) },
                                onClick = {
                                    fromAccount = account.name
                                    expandedFrom = false
                                }
                            )

                        }

                    }

                }

                Spacer(modifier = Modifier.height(12.dp))

                // TO ACCOUNT
                ExposedDropdownMenuBox(
                    expanded = expandedTo,
                    onExpandedChange = { expandedTo = !expandedTo }
                ) {

                    OutlinedTextField(
                        value = toAccount,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("To Account") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expandedTo)
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedTo,
                        onDismissRequest = { expandedTo = false }
                    ) {

                        accounts.forEach { account ->

                            DropdownMenuItem(
                                text = { Text(account.name) },
                                onClick = {
                                    toAccount = account.name
                                    expandedTo = false
                                }
                            )

                        }

                    }

                }

            }
        }

        // AMOUNT
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = date,
            onValueChange = {},
            readOnly = true,
            label = { Text("Date") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.DateRange, null)
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                if (fromAccount.isBlank() ||
                    toAccount.isBlank() ||
                    amount.isBlank()
                ) return@Button

                if (fromAccount == toAccount) return@Button

                val fromId = accounts.first { it.name == fromAccount }.id
                val toId = accounts.first { it.name == toAccount } .id

                val dateMillis = selectedDateMillis ?: System.currentTimeMillis()

                transactionViewModel.addTransaction(
                    TransactionEntity(
                        title = "Transfer",
                        amount = amount.toDouble(),
                        type = "transfer",
                        categoryId = null,
                        accountId = fromId,
                        toAccountId = toId,
                        date = dateMillis
                    )
                )

                fromAccount = ""
                toAccount = ""
                amount = ""

            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Save Transfer")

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

    }

}