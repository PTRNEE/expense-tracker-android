package com.pattarinee.smartexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pattarinee.smartexpensetracker.data.database.DatabaseProvider
import com.pattarinee.smartexpensetracker.data.repository.*
import com.pattarinee.smartexpensetracker.screen.*
import com.pattarinee.smartexpensetracker.ui.theme.SmartExpenseTrackerTheme
import com.pattarinee.smartexpensetracker.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Seed ข้อมูลเริ่มต้น (accounts + categories) ที่ layer นี้
        // ปลอดภัยที่จะเรียกซ้ำเพราะ Dao ใช้ IGNORE strategy
        DatabaseProvider.seedInitialData(applicationContext)

        setContent {

            SmartExpenseTrackerTheme {
                AppContent(context = applicationContext)
            }
        }
    }
}

/**
 * แยก UI ออกจาก Activity เพื่อให้ Preview และ Test ทำได้ง่ายขึ้น
 *
 * การสร้าง ViewModel ที่ถูกต้อง:
 * - ใช้ viewModel { ... } factory แทนการ new ตรงๆ
 * - ทำให้ ViewModel survive configuration change (เช่น หมุนจอ) ได้
 * - ViewModel จะไม่ถูกสร้างใหม่ทุกครั้งที่ recompose
 */
@Composable
private fun AppContent(context: android.content.Context) {
    var currentScreen by remember { mutableStateOf("home") }

    val db = remember { DatabaseProvider.getDatabase(context) }

    val transactionRepository = TransactionRepository(db.transactionDao())

    val transactionViewModel: TransactionViewModel = viewModel {
        TransactionViewModel(TransactionRepository(db.transactionDao()))
    }

    val accountViewModel: AccountViewModel = viewModel {
        AccountViewModel(AccountRepository(db.accountDao()))
    }

    val categoryViewModel: CategoryViewModel = viewModel {
        CategoryViewModel(CategoryRepository(db.categoryDao()))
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

                "home" -> HomeScreen(
                    transactionViewModel = transactionViewModel,
                    accountViewModel = accountViewModel
                )

                "transactions" -> TransactionsScreen(
                    transactionViewModel = transactionViewModel,
                    accountViewModel = accountViewModel
                )

                "add" -> AddScreen { screen ->
                    currentScreen = screen
                }

                "add_income" -> AddTransactionScreen(
                    isIncome = true,
                    transactionViewModel = transactionViewModel,
                    accountViewModel = accountViewModel,
                    categoryViewModel = categoryViewModel
                )

                "add_expense" -> AddTransactionScreen(
                    isIncome = false,
                    transactionViewModel = transactionViewModel,
                    accountViewModel = accountViewModel,
                    categoryViewModel = categoryViewModel
                )

                "transfer" -> TransferScreen(
                    transactionViewModel = transactionViewModel,
                    accountViewModel = accountViewModel
                )

                "statistics" -> StatisticsScreen()
                "settings" -> SettingsScreen()

            }

        }

    }

}

//
//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!",
//        modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    SmartExpenseTrackerTheme {
//        Greeting("Android")
//    }
//}
