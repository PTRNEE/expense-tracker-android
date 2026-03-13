package com.pattarinee.smartexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pattarinee.smartexpensetracker.ui.theme.SmartExpenseTrackerTheme
import com.pattarinee.smartexpensetracker.screen.HomeScreen
import com.pattarinee.smartexpensetracker.screen.TransactionsScreen
import com.pattarinee.smartexpensetracker.screen.AddScreen
import com.pattarinee.smartexpensetracker.screen.AddIncomeScreen
import com.pattarinee.smartexpensetracker.screen.AddExpenseScreen
import com.pattarinee.smartexpensetracker.screen.StatisticsScreen
import com.pattarinee.smartexpensetracker.screen.SettingsScreen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.pattarinee.smartexpensetracker.data.database.DatabaseProvider
import com.pattarinee.smartexpensetracker.data.repository.TransactionRepository
import com.pattarinee.smartexpensetracker.data.repository.AccountRepository
import com.pattarinee.smartexpensetracker.screen.TransferScreen
import com.pattarinee.smartexpensetracker.ui.viewmodel.TransactionViewModel
import com.pattarinee.smartexpensetracker.ui.viewmodel.AccountViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            SmartExpenseTrackerTheme {

                var currentScreen by remember { mutableStateOf("home") }

                val db = DatabaseProvider.getDatabase(applicationContext)

                val transactionRepository = TransactionRepository(db.transactionDao())
                val transactionViewModel = TransactionViewModel(transactionRepository)

                val accountRepository = AccountRepository(db.accountDao())
                val accountViewModel = AccountViewModel(accountRepository)

                LaunchedEffect(Unit) {

                    accountViewModel.addAccount("Cash")
                    accountViewModel.addAccount("Bank")
                    accountViewModel.addAccount("Wallet")

                }

                Scaffold(

                    bottomBar = {

                        NavigationBar {

                            NavigationBarItem(
                                selected = currentScreen == "home",
                                onClick = { currentScreen = "home" },
                                label = { Text("Home") },
                                icon = { }
                            )

                            NavigationBarItem(
                                selected = currentScreen == "transactions",
                                onClick = { currentScreen = "transactions" },
                                label = { Text("Transactions") },
                                icon = { }
                            )

                            NavigationBarItem(
                                selected = currentScreen == "add",
                                onClick = { currentScreen = "add" },
                                label = { Text("Add") },
                                icon = { }
                            )

                            NavigationBarItem(
                                selected = currentScreen == "statistics",
                                onClick = { currentScreen = "statistics" },
                                label = { Text("Stats") },
                                icon = { }
                            )

                            NavigationBarItem(
                                selected = currentScreen == "settings",
                                onClick = { currentScreen = "settings" },
                                label = { Text("Settings") },
                                icon = { }
                            )

                        }

                    }

                ) { padding ->

                    Box(modifier = Modifier.padding(padding)) {

                        when (currentScreen) {

                            "home" -> HomeScreen()
                            "transactions" -> TransactionsScreen(
                                transactionViewModel
                            )
                            "add" -> AddScreen { screen ->
                                currentScreen = screen
                            }
                            "add_income" -> AddIncomeScreen(
                                transactionViewModel
                            )
                            "add_expense" -> AddExpenseScreen(
                                transactionViewModel
                            )
                            "transfer" -> TransferScreen(
                                transactionViewModel,
                                accountViewModel
                            )
                            "statistics" -> StatisticsScreen()
                            "settings" -> SettingsScreen()

                        }

                    }

                }

            }

        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SmartExpenseTrackerTheme {
        Greeting("Android")
    }
}