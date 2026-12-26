package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.EquipmentEntity
import com.example.data.local.MaintenanceScheduleEntity
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEquipmentDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        id: String,
        name: String,
        category: String,
        hours: Double,
        operator: String,
        location: String,
        rentalRate: Double,
        loan: Double,
        emi: Double
    ) -> Unit
) {
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Earthmoving") }
    var hours by remember { mutableStateOf("0") }
    var operator by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Central Depot") }
    var rentalRate by remember { mutableStateOf("500") }
    var loan by remember { mutableStateOf("150000") }
    var emi by remember { mutableStateOf("3000") }

    val categories = listOf("Earthmoving", "Excavation", "Precision Milling", "Lifting & Rigging", "Pneumatics", "Power Systems")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(BentoPurpleLight, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, tint = BentoPurple, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Register Industrial Machine",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("Equipment ID / Serial (e.g. CAT-340)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("add_eq_id_input"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Model & Manufacturer Name", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("add_eq_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Category", fontSize = 12.sp, color = BentoTextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp, fontWeight = if (category == cat) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoPurpleLight,
                                selectedLabelColor = BentoPurpleDark,
                                containerColor = BentoCardWhite,
                                labelColor = BentoTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = category == cat,
                                borderColor = if (category == cat) BentoPurple else BentoBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hours,
                        onValueChange = { hours = it },
                        label = { Text("Operating Hrs", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = rentalRate,
                        onValueChange = { rentalRate = it },
                        label = { Text("Rate $/day", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = operator,
                    onValueChange = { operator = it },
                    label = { Text("Assigned Operator Name", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = loan,
                        onValueChange = { loan = it },
                        label = { Text("Financed Loan $", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emi,
                        onValueChange = { emi = it },
                        label = { Text("Monthly EMI $", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = BentoTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (id.isNotBlank() && name.isNotBlank()) {
                                onConfirm(
                                    id,
                                    name,
                                    category,
                                    hours.toDoubleOrNull() ?: 0.0,
                                    operator.ifBlank { "Unassigned" },
                                    location,
                                    rentalRate.toDoubleOrNull() ?: 500.0,
                                    loan.toDoubleOrNull() ?: 0.0,
                                    emi.toDoubleOrNull() ?: 0.0
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(999.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.testTag("submit_add_equipment_button")
                    ) {
                        Text("Save Machine", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMaintenanceDialog(
    equipmentList: List<EquipmentEntity>,
    onDismiss: () -> Unit,
    onConfirm: (
        equipmentId: String,
        title: String,
        serviceType: String,
        dueDate: String,
        priority: String,
        technician: String,
        estimatedCost: Double,
        notes: String
    ) -> Unit
) {
    var selectedEqId by remember { mutableStateOf(equipmentList.firstOrNull()?.id ?: "") }
    var title by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("Oil & Filter Replacement") }
    var dueDate by remember { mutableStateOf("2026-09-15") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var technician by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("750") }
    var notes by remember { mutableStateOf("") }

    val serviceTypes = listOf("Routine Inspection", "Oil & Filter Replacement", "Hydraulic Overhaul", "Bearing Replacement", "Sensor Calibration")
    val priorities = listOf("LOW", "MEDIUM", "HIGH", "CRITICAL")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(BentoPurpleLight, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = BentoPurple, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Schedule Maintenance Order",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Target Machine", fontSize = 12.sp, color = BentoTextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    equipmentList.take(3).forEach { eq ->
                        FilterChip(
                            selected = selectedEqId == eq.id,
                            onClick = { selectedEqId = eq.id },
                            label = { Text(eq.id, fontSize = 11.sp, fontWeight = if (selectedEqId == eq.id) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoPurpleLight,
                                selectedLabelColor = BentoPurpleDark,
                                containerColor = BentoCardWhite,
                                labelColor = BentoTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedEqId == eq.id,
                                borderColor = if (selectedEqId == eq.id) BentoPurple else BentoBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Work Order Title", fontSize = 12.sp) },
                    placeholder = { Text("e.g. 500-Hour Hydraulic Seal Inspection") },
                    modifier = Modifier.fillMaxWidth().testTag("maintenance_title_input"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Service Type", fontSize = 12.sp, color = BentoTextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    serviceTypes.take(2).forEach { st ->
                        FilterChip(
                            selected = serviceType == st,
                            onClick = { serviceType = st },
                            label = { Text(st, fontSize = 10.sp, fontWeight = if (serviceType == st) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoPurpleLight,
                                selectedLabelColor = BentoPurpleDark,
                                containerColor = BentoCardWhite,
                                labelColor = BentoTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = serviceType == st,
                                borderColor = if (serviceType == st) BentoPurple else BentoBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Priority Level", fontSize = 12.sp, color = BentoTextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    priorities.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p, fontSize = 10.sp, fontWeight = if (priority == p) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoPurpleLight,
                                selectedLabelColor = BentoPurpleDark,
                                containerColor = BentoCardWhite,
                                labelColor = BentoTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = priority == p,
                                borderColor = if (priority == p) BentoPurple else BentoBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Est. Cost $", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = technician,
                    onValueChange = { technician = it },
                    label = { Text("Lead Maintenance Technician", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Diagnostic Notes & Instructions", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = BentoTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(
                                    selectedEqId,
                                    title,
                                    serviceType,
                                    dueDate,
                                    priority,
                                    technician.ifBlank { "Duty Technician" },
                                    cost.toDoubleOrNull() ?: 500.0,
                                    notes
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(999.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.testTag("submit_maintenance_button")
                    ) {
                        Text("Schedule Task", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LogEMIDialog(
    equipmentList: List<EquipmentEntity>,
    onDismiss: () -> Unit,
    onConfirm: (eqId: String, amount: Double, narrationEn: String, narrationGu: String) -> Unit
) {
    var selectedEqId by remember { mutableStateOf(equipmentList.firstOrNull()?.id ?: "") }
    val machine = equipmentList.find { it.id == selectedEqId }
    var amount by remember { mutableStateOf(machine?.monthlyEmi?.toString() ?: "3500") }
    var narrationEn by remember { mutableStateOf("Monthly lease financing installment recorded") }
    var narrationGu by remember { mutableStateOf("સાધન લીઝ ધિરાણ માસિક હપ્તા ચુકવણી નોંધાઈ") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp).verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(BentoPurpleLight, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = BentoPurple, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Log Machinery EMI Payment",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Select Financed Machine", fontSize = 12.sp, color = BentoTextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    equipmentList.take(3).forEach { eq ->
                        FilterChip(
                            selected = selectedEqId == eq.id,
                            onClick = {
                                selectedEqId = eq.id
                                amount = eq.monthlyEmi.toString()
                            },
                            label = { Text(eq.id, fontSize = 11.sp, fontWeight = if (selectedEqId == eq.id) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoPurpleLight,
                                selectedLabelColor = BentoPurpleDark,
                                containerColor = BentoCardWhite,
                                labelColor = BentoTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedEqId == eq.id,
                                borderColor = if (selectedEqId == eq.id) BentoPurple else BentoBorder
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Payment Amount ($)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("emi_amount_input"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = narrationEn,
                    onValueChange = { narrationEn = it },
                    label = { Text("Narration (English)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = narrationGu,
                    onValueChange = { narrationGu = it },
                    label = { Text("વિગતો (ગુજરાતી / Gujarati)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = BentoTextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsed = amount.toDoubleOrNull() ?: 0.0
                            if (parsed > 0) {
                                onConfirm(selectedEqId, parsed, narrationEn, narrationGu)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(999.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.testTag("submit_emi_payment_button")
                    ) {
                        Text("Confirm Payment", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceVoucherDialog(
    schedule: MaintenanceScheduleEntity,
    currentLanguage: String,
    onDismiss: () -> Unit
) {
    val isGu = currentLanguage == "gu"
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp).verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isGu) "માસ્ટર મશીનરી - સર્વિસ વાઉચર" else "MASTER MACHINERY - SERVICE VOUCHER",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPurple
                        )
                        Text(
                            text = "WO-#2026-${schedule.id.toString().padStart(4, '0')}",
                            fontSize = 12.sp,
                            color = BentoTextSecondary
                        )
                    }
                    PriorityBadge(schedule.priority)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BentoBorderLight)

                Text(
                    text = schedule.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Bento Metadata Capsule
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BentoCardBg, RoundedCornerShape(16.dp))
                        .border(1.dp, BentoBorderLight, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isGu) "સાધન:" else "Equipment:", fontSize = 12.sp, color = BentoTextSecondary)
                            Text(schedule.equipmentName, fontSize = 12.sp, color = BentoTextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isGu) "મશીન ઓળખ:" else "Asset ID:", fontSize = 12.sp, color = BentoTextSecondary)
                            Text(schedule.equipmentId, fontSize = 12.sp, color = BentoPurple, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isGu) "સેવા પ્રકાર:" else "Service Type:", fontSize = 12.sp, color = BentoTextSecondary)
                            Text(schedule.serviceType, fontSize = 12.sp, color = BentoTextPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isGu) "તારીખ:" else "Scheduled Due:", fontSize = 12.sp, color = BentoTextSecondary)
                            Text(schedule.dueDate, fontSize = 12.sp, color = BentoTextPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isGu) "ટેકનિશિયન:" else "Technician:", fontSize = 12.sp, color = BentoTextSecondary)
                            Text(schedule.technicianName, fontSize = 12.sp, color = BentoTextPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isGu) "અંદાજિત ખર્ચ:" else "Authorized Cost:", fontSize = 12.sp, color = BentoTextSecondary)
                            Text("$${schedule.estimatedCost}", fontSize = 13.sp, color = StatusOperational, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (schedule.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(if (isGu) "નિરીક્ષણ નોંધો:" else "Inspection Notes:", fontSize = 12.sp, color = BentoTextSecondary)
                    Text(schedule.notes, fontSize = 12.sp, color = BentoTextPrimary, modifier = Modifier.padding(top = 2.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bento Sign-off capsule
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BentoCardBg, RoundedCornerShape(16.dp))
                        .border(1.dp, BentoBorderLight, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = if (isGu) "તપાસ પ્રમાણપત્ર અને અધિકૃત હસ્તાક્ષર" else "CERTIFICATE OF INSPECTION & SIGN-OFF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Status: ${schedule.status} | Verified under ISO 55000 Asset Management Standard",
                            fontSize = 10.sp,
                            color = if (schedule.status == "COMPLETED") StatusOperational else BentoPurpleDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().testTag("close_voucher_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(999.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isGu) "વાઉચર બંધ કરો" else "Close Voucher Printout", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
