package com.pattarinee.smartexpensetracker.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pattarinee.smartexpensetracker.navigation.Screen

@Composable
fun AddScreen(
    navigate: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {

        Text(
            text = "Add Transaction",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { navigate("add_income") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Income")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navigate("add_expense") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Expense")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navigate("transfer") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Transfer")
        }

    }
}