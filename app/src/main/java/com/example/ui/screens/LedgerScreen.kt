package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.LedgerTransaction
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.GujaratiFormatter

@Composable
fun LedgerScreen(
    viewModel: MainViewModel,
    transactions: List<LedgerTransaction>,
    onPrintReceipt: (LedgerTransaction) -> Unit
) {
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isGu = currentLanguage == "gu"

    val autoPrint by viewModel.autoPrintEnabled.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BentoBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO: Add transaction dialog */ },
                containerColor = BentoPurple,
                contentColor = BentoCardWhite,
                shape = RoundedCornerShape(999.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isGu) "માસ્ટર લેજર અને બિલિંગ" else "Master Ledger & Cashbook",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isGu) "ઓટો-પ્રિન્ટ" else "Auto-Print", fontSize = 12.sp, color = BentoTextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = autoPrint,
                        onCheckedChange = { viewModel.toggleAutoPrint() },
                        colors = SwitchDefaults.colors(checkedThumbColor = BentoPurple, checkedTrackColor = BentoPurpleLight)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(transactions) { tx ->
                    LedgerCard(tx, isGu, onPrintReceipt)
                }
            }
        }
    }
}

@Composable
fun LedgerCard(tx: LedgerTransaction, isGu: Boolean, onPrintReceipt: (LedgerTransaction) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tx.partyName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
                Text(
                    text = "₹${GujaratiFormatter.format(tx.amount.toString(), isGu)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (tx.type == "INCOME") StatusOperational else BentoAlertRed
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Date: ${GujaratiFormatter.format(tx.date, isGu)}", fontSize = 12.sp, color = BentoTextSecondary)
            Text(text = "Ref: ${tx.reference} (${tx.paymentMode})", fontSize = 12.sp, color = BentoTextSecondary)

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onPrintReceipt(tx) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BentoPurpleLight,
                    contentColor = BentoPurpleDark
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isGu) "રસીદ છાપો" else "Print Receipt", fontSize = 12.sp)
            }
        }
    }
}
