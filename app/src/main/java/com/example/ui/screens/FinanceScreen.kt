package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EMIPaymentEntity
import com.example.data.local.EquipmentEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun FinanceScreen(
    viewModel: MainViewModel,
    equipmentList: List<EquipmentEntity>,
    payments: List<EMIPaymentEntity>,
    currentLanguage: String,
    onOpenLogEMIDialog: () -> Unit
) {
    val isGu = currentLanguage == "gu"
    val totalFinanced = equipmentList.sumOf { it.loanPrincipal }
    val totalPaid = equipmentList.sumOf { it.loanPaid }
    val remainingDebt = (totalFinanced - totalPaid).coerceAtLeast(0.0)
    val totalMonthlyRunrate = equipmentList.sumOf { it.monthlyEmi }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 80.dp)
    ) {
        // Portfolio Summary Bento Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("finance_portfolio_card"),
                colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isGu) "મશીનરી લોન અને EMI પોર્ટફોલિયો" else "Machinery Lease & EMI Portfolio",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = if (isGu) "સંપત્તિ ધિરાણ વિશ્લેષણ" else "Heavy Equipment Asset Financing",
                                fontSize = 12.sp,
                                color = BentoTextSecondary
                            )
                        }

                        Button(
                            onClick = onOpenLogEMIDialog,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BentoPurple,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(999.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier.testTag("log_emi_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isGu) "હપ્તો ચૂકવો" else "Log EMI",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metrics Bento Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FinanceStatBox(
                            title = if (isGu) "કુલ ધિરાણ" else "Total Financed",
                            value = "$${(totalFinanced / 1000).toInt()}k",
                            color = BentoTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        FinanceStatBox(
                            title = if (isGu) "ચુકવણી થઈ" else "Principal Paid",
                            value = "$${(totalPaid / 1000).toInt()}k",
                            color = StatusOperational,
                            modifier = Modifier.weight(1f)
                        )
                        FinanceStatBox(
                            title = if (isGu) "બાકી રકમ" else "Remaining Debt",
                            value = "$${(remainingDebt / 1000).toInt()}k",
                            color = BentoPurpleDark,
                            modifier = Modifier.weight(1f)
                        )
                        FinanceStatBox(
                            title = if (isGu) "માસિક હપ્તો" else "Monthly EMI",
                            value = "$${totalMonthlyRunrate.toInt()}",
                            color = BentoPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Equipment Loan Breakdown
        item {
            Text(
                text = if (isGu) "સાધનવાર EMI સ્થિતિ" else "Equipment Asset Loan Balances",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextPrimary
            )
        }

        items(equipmentList.filter { it.loanPrincipal > 0 }) { eq ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(eq.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
                            Text("${eq.id} • Monthly EMI: $${eq.monthlyEmi.toInt()}", fontSize = 11.sp, color = BentoPurple, fontWeight = FontWeight.SemiBold)
                        }
                        val pct = if (eq.loanPrincipal > 0) ((eq.loanPaid / eq.loanPrincipal) * 100).toInt() else 100
                        Text("$pct% Paid", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StatusOperational)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val progress = if (eq.loanPrincipal > 0) (eq.loanPaid / eq.loanPrincipal).toFloat().coerceIn(0f, 1f) else 1f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = BentoPurple,
                        trackColor = BentoTrack
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Paid: $${eq.loanPaid.toInt()}", fontSize = 11.sp, color = BentoTextSecondary)
                        Text("Balance: $${(eq.loanPrincipal - eq.loanPaid).toInt()}", fontSize = 11.sp, color = BentoPurpleDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Payment History Section
        item {
            Text(
                text = if (isGu) "તાજેતરના હપ્તા ચૂકવણી ઇતિહાસ" else "Recent Financing Payment History",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextPrimary
            )
        }

        items(payments) { payment ->
            Card(
                modifier = Modifier.fillMaxWidth().testTag("payment_row_${payment.id}"),
                colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(payment.receiptNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoPurple)
                            StatusBadge(payment.status)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(payment.equipmentName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BentoTextPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        // Display localized narration based on active language setting
                        Text(
                            text = if (isGu && payment.narrationGu.isNotBlank()) payment.narrationGu else payment.narrationEn,
                            fontSize = 11.sp,
                            color = BentoTextSecondary
                        )
                        Text("Date: ${payment.date}", fontSize = 10.sp, color = BentoTextSecondary, modifier = Modifier.padding(top = 2.dp))
                    }

                    Text(
                        text = "$${payment.amount.toInt()}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPurpleDark
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceStatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BentoCardBg)
            .border(1.dp, BentoBorderLight, RoundedCornerShape(16.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = title, fontSize = 10.sp, color = BentoTextSecondary, maxLines = 1)
        }
    }
}
