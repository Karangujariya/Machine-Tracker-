package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.local.MaintenanceScheduleEntity
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun MaintenanceScreen(
    viewModel: MainViewModel,
    schedules: List<MaintenanceScheduleEntity>,
    onOpenScheduleDialog: () -> Unit,
    onOpenVoucher: (MaintenanceScheduleEntity) -> Unit
) {
    var statusFilter by remember { mutableStateOf("ALL") }

    val filterOptions = listOf("ALL", "PENDING", "IN_PROGRESS", "COMPLETED")

    val filteredList = schedules.filter {
        if (statusFilter == "ALL") true else it.status == statusFilter
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Header with Schedule Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = viewModel.t("tab_maintenance"),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BentoTextPrimary
                    )
                    Text(
                        text = "${filteredList.size} Active Maintenance Orders",
                        fontSize = 12.sp,
                        color = BentoTextSecondary
                    )
                }

                Button(
                    onClick = onOpenScheduleDialog,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(999.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    modifier = Modifier.testTag("maintenance_header_schedule_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Service", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Filter Tabs Row - Bento Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { filter ->
                    FilterChip(
                        selected = statusFilter == filter,
                        onClick = { statusFilter = filter },
                        label = { Text(filter.replace("_", " "), fontSize = 11.sp, fontWeight = if (statusFilter == filter) FontWeight.Bold else FontWeight.Normal) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoPurpleLight,
                            selectedLabelColor = BentoPurpleDark,
                            containerColor = BentoCardWhite,
                            labelColor = BentoTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = statusFilter == filter,
                            borderColor = if (statusFilter == filter) BentoPurple else BentoBorder
                        ),
                        modifier = Modifier.testTag("filter_status_$filter")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No maintenance schedules found under this filter.",
                        color = BentoTextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredList) { schedule ->
                        MaintenanceCard(
                            schedule = schedule,
                            onCycleStatus = {
                                val nextStatus = when (schedule.status) {
                                    "PENDING" -> "IN_PROGRESS"
                                    "IN_PROGRESS" -> "COMPLETED"
                                    else -> "PENDING"
                                }
                                viewModel.updateScheduleStatus(schedule.id, nextStatus, schedule.equipmentId)
                            },
                            onOpenVoucher = { onOpenVoucher(schedule) },
                            onDelete = { viewModel.deleteSchedule(schedule.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceCard(
    schedule: MaintenanceScheduleEntity,
    onCycleStatus: () -> Unit,
    onOpenVoucher: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("schedule_card_${schedule.id}"),
        colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Priority, Equipment ID, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityBadge(schedule.priority)
                    Text(
                        text = schedule.equipmentId,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPurple
                    )
                }
                StatusBadge(schedule.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = schedule.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${schedule.equipmentName} • ${schedule.serviceType}",
                fontSize = 12.sp,
                color = BentoTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metadata Row: Due Date, Technician, Cost in Bento Capsule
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
                        Text("Due Date", fontSize = 10.sp, color = BentoTextSecondary)
                        Text(schedule.dueDate, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BentoTextPrimary)
                    }
                    Column {
                        Text("Technician", fontSize = 10.sp, color = BentoTextSecondary)
                        Text(schedule.technicianName, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BentoTextPrimary)
                    }
                    Column {
                        Text("Cost", fontSize = 10.sp, color = BentoTextSecondary)
                        Text("$${schedule.estimatedCost.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusOperational)
                    }
                }
            }

            if (schedule.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${schedule.notes}",
                    fontSize = 11.sp,
                    color = BentoTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenVoucher,
                    modifier = Modifier.testTag("voucher_btn_${schedule.id}")
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = BentoPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Voucher", fontSize = 11.sp, color = BentoPurple, fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp).testTag("delete_schedule_${schedule.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = BentoTextSecondary, modifier = Modifier.size(16.dp))
                    }

                    Button(
                        onClick = onCycleStatus,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (schedule.status) {
                                "PENDING" -> BentoPurple
                                "IN_PROGRESS" -> BentoPurpleDark
                                else -> BentoCardBg
                            },
                            contentColor = when (schedule.status) {
                                "COMPLETED" -> BentoTextPrimary
                                else -> Color.White
                            }
                        ),
                        shape = RoundedCornerShape(999.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.testTag("cycle_status_btn_${schedule.id}")
                    ) {
                        val label = when (schedule.status) {
                            "PENDING" -> "Start Service"
                            "IN_PROGRESS" -> "Complete Service"
                            else -> "Reopen"
                        }
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (schedule.status == "COMPLETED") BentoTextPrimary else Color.White
                        )
                    }
                }
            }
        }
    }
}
