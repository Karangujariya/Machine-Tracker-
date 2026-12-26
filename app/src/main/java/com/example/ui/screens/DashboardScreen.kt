package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EquipmentEntity
import com.example.data.local.MaintenanceScheduleEntity
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NavTab

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    equipmentList: List<EquipmentEntity>,
    schedules: List<MaintenanceScheduleEntity>,
    onOpenScheduleDialog: () -> Unit,
    onOpenVoucher: (MaintenanceScheduleEntity) -> Unit
) {
    val totalUnits = equipmentList.size
    val activeUnits = equipmentList.count { it.status == "OPERATIONAL" }
    val warningUnits = equipmentList.count { it.status == "WARNING" }
    val pendingTasks = schedules.count { it.status == "PENDING" || it.status == "IN_PROGRESS" }

    val avgHealth = if (equipmentList.isNotEmpty()) {
        equipmentList.map { it.healthScore }.average().toInt()
    } else 100

    val urgentSchedules = schedules.filter { it.status != "COMPLETED" }.take(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Hero Fleet Header Banner - Bento Grid System Health Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_hero_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoCardBg),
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
                                text = "SYSTEM HEALTH",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextSecondary,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = viewModel.t("app_title"),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                        }

                        // Live Telemetry Pill Beacon
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(BentoBlueBadgeBg)
                                .border(1.dp, BentoBlueBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(BentoBlueAccent)
                            )
                            Text(
                                text = "LIVE IOT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoBlueBadgeText,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$avgHealth%",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Light,
                            color = BentoPurple,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = if (avgHealth >= 90) "Optimal fleet condition" else "Maintenance advised",
                            fontSize = 13.sp,
                            color = BentoTextSecondary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bento Smooth Progress Bar
                    LinearProgressIndicator(
                        progress = { (avgHealth / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = BentoPurple,
                        trackColor = BentoTrack
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fleet Bento Mini KPI Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KpiItem(
                            title = viewModel.t("total_machinery"),
                            value = "$totalUnits",
                            color = BentoTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        KpiItem(
                            title = viewModel.t("active_units"),
                            value = "$activeUnits",
                            color = StatusOperational,
                            modifier = Modifier.weight(1f)
                        )
                        KpiItem(
                            title = viewModel.t("fleet_health"),
                            value = "$avgHealth%",
                            color = BentoPurple,
                            modifier = Modifier.weight(1f)
                        )
                        KpiItem(
                            title = viewModel.t("pending_maintenance"),
                            value = "$pendingTasks",
                            color = if (pendingTasks > 0) BentoAlertRed else StatusOperational,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Two-Column Bento Modular Grid Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Bento Tile: Maintenance Schedule Preview (Lavender Container)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.selectTab(NavTab.MAINTENANCE) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardLavender),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(BentoPurpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Engineering,
                                    contentDescription = null,
                                    tint = BentoPurpleDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "MAINTENANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPurpleDark,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val nextTask = urgentSchedules.firstOrNull()
                        if (nextTask != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 0.dp,
                                        color = Color.Transparent
                                    )
                                    .padding(start = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(32.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(BentoPurple)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = nextTask.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoTextPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Due: ${nextTask.dueDate}",
                                            fontSize = 10.sp,
                                            color = BentoTextSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "All systems clear",
                                fontSize = 12.sp,
                                color = BentoTextSecondary
                            )
                        }
                    }
                }

                // Right Bento Tile: Fleet Telemetry (Soft Blue Container)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.selectTab(NavTab.TELEMETRY) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardBlue),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBlueBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(BentoBlueBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = BentoBlueAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "TELEMETRY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoBlueAccent,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val sampleMachine = equipmentList.firstOrNull()
                        Text(
                            text = if (sampleMachine != null) "${sampleMachine.rpm} RPM Avg" else "Online",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                        Text(
                            text = "Vibration & Temp Sync",
                            fontSize = 10.sp,
                            color = BentoTextSecondary
                        )
                    }
                }
            }
        }

        // Bento Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenScheduleDialog,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(999.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_schedule_service_button")
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = viewModel.t("schedule_maintenance"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.triggerAnomalySimulation() },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = BentoCardWhite,
                        contentColor = BentoAlertRed
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_simulate_anomaly_button")
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = BentoAlertRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Simulate Anomaly",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoAlertRed
                    )
                }
            }
        }

        // Urgent Maintenance Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Critical Maintenance Schedules",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BentoTextPrimary
                )
                TextButton(onClick = { viewModel.selectTab(NavTab.MAINTENANCE) }) {
                    Text("View All (${schedules.size})", fontSize = 12.sp, color = BentoPurple, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (urgentSchedules.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("All machinery maintenance tasks are up to date.", color = BentoTextSecondary, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(urgentSchedules) { schedule ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenVoucher(schedule) }
                        .testTag("dashboard_schedule_item_${schedule.id}"),
                    colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PriorityBadge(schedule.priority)
                                Text(
                                    text = schedule.equipmentId,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoPurple
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = schedule.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Due: ${schedule.dueDate}", fontSize = 11.sp, color = BentoTextSecondary)
                                Text("Tech: ${schedule.technicianName}", fontSize = 11.sp, color = BentoTextSecondary)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            StatusBadge(schedule.status)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (schedule.status != "COMPLETED") {
                                IconButton(
                                    onClick = {
                                        viewModel.updateScheduleStatus(schedule.id, "COMPLETED", schedule.equipmentId)
                                    },
                                    modifier = Modifier.size(32.dp).testTag("quick_complete_task_${schedule.id}")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Mark Complete", tint = StatusOperational)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Equipment Telemetry Ticker Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Machine Health Snapshot",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BentoTextPrimary
                )
                TextButton(onClick = { viewModel.selectTab(NavTab.TELEMETRY) }) {
                    Text("Deep Telemetry", fontSize = 12.sp, color = BentoPurple, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(equipmentList.take(4)) { eq ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.selectEquipmentForTelemetry(eq.id)
                        viewModel.selectTab(NavTab.TELEMETRY)
                    }
                    .testTag("dashboard_machine_card_${eq.id}"),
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
                        Column {
                            Text(
                                text = eq.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = "${eq.id} • ${eq.category} • ${eq.location}",
                                fontSize = 11.sp,
                                color = BentoTextSecondary
                            )
                        }
                        StatusBadge(eq.status)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live telemetry gauges in Bento Capsule Style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BentoCardBg)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MiniTelemetryStat(
                            label = "Temp",
                            value = "${"%.1f".format(eq.tempC)}°C",
                            color = if (eq.tempC > 90) BentoAlertRed else BentoTextPrimary
                        )
                        MiniTelemetryStat(
                            label = "Vibration",
                            value = "${"%.2f".format(eq.vibrationMmS)} mm/s",
                            color = if (eq.vibrationMmS > 4.0) StatusWarning else BentoPurple
                        )
                        MiniTelemetryStat(
                            label = "RPM",
                            value = "${eq.rpm}",
                            color = BentoTextPrimary
                        )
                        MiniTelemetryStat(
                            label = "Health",
                            value = "${eq.healthScore}%",
                            color = if (eq.healthScore > 85) StatusOperational else StatusWarning
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiItem(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(BentoCardWhite)
            .border(1.dp, BentoBorderLight, RoundedCornerShape(18.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                color = BentoTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniTelemetryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = BentoTextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
