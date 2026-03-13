package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Balance",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "฿12,450",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text("Income")
                Text("฿18,000")
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text("Expense")
                Text("฿5,550")
            }

        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text("Food  -120")
        Text("Transport  -40")
        Text("Salary  +15000")

    }

}