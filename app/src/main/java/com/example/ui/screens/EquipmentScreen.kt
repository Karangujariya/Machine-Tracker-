package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EquipmentEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NavTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentScreen(
    viewModel: MainViewModel,
    equipmentList: List<EquipmentEntity>,
    onAddEquipment: () -> Unit,
    onScheduleServiceForMachine: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }

    val categories = listOf("ALL", "Earthmoving", "Excavation", "Precision Milling", "Lifting & Rigging", "Pneumatics", "Power Systems")

    val filteredList = equipmentList.filter { eq ->
        val matchesQuery = eq.name.contains(searchQuery, ignoreCase = true) ||
                eq.id.contains(searchQuery, ignoreCase = true) ||
                eq.category.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "ALL" || eq.category.equals(selectedCategory, ignoreCase = true)
        matchesQuery && matchesCategory
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar - Bento Pill Style
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("equipment_search_input"),
                placeholder = { Text(viewModel.t("search_placeholder"), fontSize = 13.sp, color = BentoTextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BentoTextSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = BentoTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = BentoCardWhite,
                    unfocusedContainerColor = BentoCardWhite,
                    focusedIndicatorColor = BentoPurple,
                    unfocusedIndicatorColor = BentoBorder,
                    focusedTextColor = BentoTextPrimary,
                    unfocusedTextColor = BentoTextPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Horizontal Row - Bento Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 11.sp, fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoPurpleLight,
                            selectedLabelColor = BentoPurpleDark,
                            containerColor = BentoCardWhite,
                            labelColor = BentoTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == cat,
                            borderColor = if (selectedCategory == cat) BentoPurple else BentoBorder
                        ),
                        modifier = Modifier.testTag("filter_chip_$cat")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(filteredList) { eq ->
                    EquipmentDetailCard(
                        equipment = eq,
                        onInspectTelemetry = {
                            viewModel.selectEquipmentForTelemetry(eq.id)
                            viewModel.selectTab(NavTab.TELEMETRY)
                        },
                        onScheduleService = {
                            onScheduleServiceForMachine(eq.id)
                        }
                    )
                }
            }
        }

        // Floating Action Button to Add Machine - Bento Style
        FloatingActionButton(
            onClick = onAddEquipment,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 76.dp, end = 20.dp)
                .testTag("add_equipment_fab"),
            shape = RoundedCornerShape(20.dp),
            containerColor = BentoPurple,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Machinery")
        }
    }
}

@Composable
private fun EquipmentDetailCard(
    equipment: EquipmentEntity,
    onInspectTelemetry: () -> Unit,
    onScheduleService: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("equipment_card_${equipment.id}"),
        colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Model, ID, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = equipment.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${equipment.id} • ${equipment.category}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BentoPurple
                    )
                }
                StatusBadge(equipment.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Health Meter & Operating Hours
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "OEE Health Index: ${equipment.healthScore}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (equipment.healthScore > 85) StatusOperational else StatusWarning
                )
                Text(
                    text = "${"%.1f".format(equipment.operatingHours)} Operating Hours",
                    fontSize = 12.sp,
                    color = BentoTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Health Progress Bar
            LinearProgressIndicator(
                progress = { (equipment.healthScore / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (equipment.healthScore > 85) BentoPurple else StatusWarning,
                trackColor = BentoTrack
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Telemetry Sensor Snapshot Box - Bento Inner Capsule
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
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    SensorMetric(label = "Temp", value = "${"%.1f".format(equipment.tempC)}°C", isAlert = equipment.tempC > 90)
                    SensorMetric(label = "Vibration", value = "${"%.2f".format(equipment.vibrationMmS)} mm/s", isAlert = equipment.vibrationMmS > 4.0)
                    SensorMetric(label = "RPM", value = "${equipment.rpm}", isAlert = false)
                    SensorMetric(label = "Hydraulics", value = "${equipment.hydraulicPressurePsi.toInt()} PSI", isAlert = false)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Operator & Rental Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Operator: ${equipment.assignedOperator}",
                    fontSize = 11.sp,
                    color = BentoTextSecondary
                )
                Text(
                    text = if (equipment.isRented) "Rented ($${equipment.rentalRatePerDay.toInt()}/day)" else "Fleet Standby",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (equipment.isRented) BentoPurpleDark else StatusOperational
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons - Bento Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onInspectTelemetry,
                    modifier = Modifier.weight(1f).testTag("inspect_telemetry_btn_${equipment.id}"),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = BentoCardWhite,
                        contentColor = BentoPurpleDark
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = BentoPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Telemetry", fontSize = 11.sp, color = BentoPurpleDark, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onScheduleService,
                    modifier = Modifier.weight(1f).testTag("schedule_service_btn_${equipment.id}"),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoPurple,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Service", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SensorMetric(label: String, value: String, isAlert: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = BentoTextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isAlert) BentoAlertRed else BentoTextPrimary
        )
    }
}
