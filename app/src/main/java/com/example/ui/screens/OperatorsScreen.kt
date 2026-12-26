package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.local.OperatorEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun OperatorsScreen(
    viewModel: MainViewModel,
    operators: List<OperatorEntity>,
    currentLanguage: String
) {
    val isGu = currentLanguage == "gu"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 80.dp)
    ) {
        // Operators Bento Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("operators_header_card"),
                colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isGu) "પ્રમાણિત મશીન ઓપરેટરો અને ડ્રાઇવરો" else "Certified Operators & Riggers",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = if (isGu) "OSHA અને IS સુરક્ષા ધોરણો પ્રમાણિત" else "OSHA & ISO Heavy Machinery Certified",
                                fontSize = 12.sp,
                                color = BentoTextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BentoPurpleLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = BentoPurple, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isGu) "સક્રિય ઓપરેટર રોસ્ટર" else "Active Operator Roster (${operators.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextPrimary
            )
        }

        items(operators) { op ->
            val isOnShift = op.shiftStatus == "ON_SHIFT"

            Card(
                modifier = Modifier.fillMaxWidth().testTag("operator_card_${op.id}"),
                colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnShift) BentoPurpleLight else BentoCardBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (isOnShift) BentoPurple else BentoTextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(op.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
                                Text("${op.id} • ${op.licenseNumber}", fontSize = 11.sp, color = BentoPurple, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        // Shift Toggle Button - Bento Pill
                        Button(
                            onClick = { viewModel.toggleOperatorShift(op.id, op.shiftStatus) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOnShift) BentoPurple else BentoCardBg,
                                contentColor = if (isOnShift) Color.White else BentoTextSecondary
                            ),
                            shape = RoundedCornerShape(999.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("toggle_shift_${op.id}")
                        ) {
                            Text(
                                text = if (isOnShift) (if (isGu) "ડ્યુટી પર" else "ON SHIFT") else (if (isGu) "વિરામ પર" else "RESTING"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOnShift) Color.White else BentoTextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = op.certificationTier,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BentoPurpleDark
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bento Inner Capsule
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BentoCardBg)
                            .border(1.dp, BentoBorderLight, RoundedCornerShape(16.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Safety Rating", fontSize = 10.sp, color = BentoTextSecondary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${op.safetyRating}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
                                }
                            }
                            Column {
                                Text("Assigned Machine", fontSize = 10.sp, color = BentoTextSecondary)
                                Text(op.assignedMachineId, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoPurple)
                            }
                            Column {
                                Text("Hours Logged", fontSize = 10.sp, color = BentoTextSecondary)
                                Text("${op.totalHoursLogged.toInt()} hrs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
