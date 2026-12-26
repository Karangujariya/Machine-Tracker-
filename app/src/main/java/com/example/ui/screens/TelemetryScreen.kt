package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EquipmentEntity
import com.example.data.local.TelemetryPointEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun TelemetryScreen(
    viewModel: MainViewModel,
    equipmentList: List<EquipmentEntity>,
    selectedId: String,
    telemetryHistory: List<TelemetryPointEntity>,
    isStreaming: Boolean
) {
    val currentMachine = equipmentList.find { it.id == selectedId } ?: equipmentList.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // Machine Selector Row - Bento Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                equipmentList.forEach { eq ->
                    FilterChip(
                        selected = eq.id == selectedId,
                        onClick = { viewModel.selectEquipmentForTelemetry(eq.id) },
                        label = { Text("${eq.id} (${eq.name.take(12)}...)", fontSize = 11.sp, fontWeight = if (eq.id == selectedId) FontWeight.Bold else FontWeight.Normal) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoPurpleLight,
                            selectedLabelColor = BentoPurpleDark,
                            containerColor = BentoCardWhite,
                            labelColor = BentoTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = eq.id == selectedId,
                            borderColor = if (eq.id == selectedId) BentoPurple else BentoBorder
                        ),
                        modifier = Modifier.testTag("telemetry_select_${eq.id}")
                    )
                }
            }
        }

        // Live Header with Stream Controls - Bento Card
        item {
            if (currentMachine != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                                    text = currentMachine.name,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextPrimary
                                )
                                Text(
                                    text = "Tag: ${currentMachine.id} • ${currentMachine.category}",
                                    fontSize = 12.sp,
                                    color = BentoPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            StatusBadge(currentMachine.status)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Controls: Stream Toggle & Simulate Spike
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isStreaming) StatusOperational else BentoTextSecondary)
                                )
                                Text(
                                    text = if (isStreaming) "Real-time Telemetry Active" else "Stream Paused",
                                    fontSize = 12.sp,
                                    color = if (isStreaming) StatusOperational else BentoTextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = { viewModel.toggleLiveStreaming() },
                                    modifier = Modifier.size(36.dp).testTag("toggle_stream_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isStreaming) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Toggle Stream",
                                        tint = BentoPurple
                                    )
                                }

                                Button(
                                    onClick = { viewModel.triggerAnomalySimulation() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BentoAlertRedLight,
                                        contentColor = BentoAlertRed
                                    ),
                                    shape = RoundedCornerShape(999.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BentoAlertRed.copy(alpha = 0.3f)),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("simulate_telemetry_spike_btn")
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(14.dp), tint = BentoAlertRed)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Inject Spike", fontSize = 11.sp, color = BentoAlertRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Real-Time Sensor Metrics Grid - Bento Tiles
        item {
            if (currentMachine != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SensorGaugeCard(
                        title = "Core Temperature",
                        value = "${"%.1f".format(currentMachine.tempC)}",
                        unit = "°C",
                        subtitle = "Safe: < 88°C",
                        color = if (currentMachine.tempC > 90) BentoAlertRed else BentoPurple,
                        modifier = Modifier.weight(1f)
                    )
                    SensorGaugeCard(
                        title = "Vibration RMS",
                        value = "${"%.2f".format(currentMachine.vibrationMmS)}",
                        unit = "mm/s",
                        subtitle = "Threshold: 4.5",
                        color = if (currentMachine.vibrationMmS > 4.0) StatusWarning else StatusOperational,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            if (currentMachine != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SensorGaugeCard(
                        title = "Engine / Spindle RPM",
                        value = "${currentMachine.rpm}",
                        unit = "RPM",
                        subtitle = "Target: 1800",
                        color = BentoPurpleDark,
                        modifier = Modifier.weight(1f)
                    )
                    SensorGaugeCard(
                        title = "Hydraulic Pressure",
                        value = "${currentMachine.hydraulicPressurePsi.toInt()}",
                        unit = "PSI",
                        subtitle = "Operating range",
                        color = BentoTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Live Telemetry Dynamic Canvas Chart - Bento Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("telemetry_canvas_chart_card"),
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
                        Text(
                            text = "Telemetry Waveform Trend",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendBadge(label = "Temp (°C)", color = BentoPurple)
                            LegendBadge(label = "Vibration", color = StatusWarning)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Canvas chart
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BentoCardBg)
                            .border(1.dp, BentoBorderLight, RoundedCornerShape(16.dp))
                            .padding(8.dp)
                    ) {
                        TelemetryCanvas(points = telemetryHistory)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Real-time sampling every 3s • Threshold monitoring active",
                        fontSize = 10.sp,
                        color = BentoTextSecondary
                    )
                }
            }
        }

        // Telemetry Event Log Stream
        item {
            Text(
                text = "Recent Sensor Broadcasts",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextPrimary
            )
        }

        items(telemetryHistory.take(8)) { point ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(point.timestamp)),
                        fontSize = 11.sp,
                        color = BentoTextSecondary
                    )
                    Text("Temp: ${"%.1f".format(point.temperature)}°C", fontSize = 11.sp, color = BentoPurple, fontWeight = FontWeight.SemiBold)
                    Text("Vib: ${"%.2f".format(point.vibration)}", fontSize = 11.sp, color = StatusWarning, fontWeight = FontWeight.SemiBold)
                    Text("RPM: ${point.rpm}", fontSize = 11.sp, color = BentoTextPrimary)
                    Text("OEE: ${"%.1f".format(point.efficiencyOEE)}%", fontSize = 11.sp, color = StatusOperational, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TelemetryCanvas(points: List<TelemetryPointEntity>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Draw horizontal grid lines
        val gridLines = 4
        for (i in 0..gridLines) {
            val y = height * (i.toFloat() / gridLines)
            drawLine(
                color = BentoBorderLight,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
        }

        // Draw threshold danger line at y = 25% from top
        val thresholdY = height * 0.22f
        drawLine(
            color = BentoAlertRed.copy(alpha = 0.6f),
            start = Offset(0f, thresholdY),
            end = Offset(width, thresholdY),
            strokeWidth = 1.5f
        )

        if (points.size >= 2) {
            val stepX = width / (points.size - 1)

            val tempPath = Path()
            val vibPath = Path()

            val minTemp = 30.0
            val maxTemp = 110.0
            val minVib = 0.0
            val maxVib = 7.0

            points.forEachIndexed { index, point ->
                val x = index * stepX
                val normTemp = ((point.temperature - minTemp) / (maxTemp - minTemp)).coerceIn(0.0, 1.0).toFloat()
                val yTemp = height - (normTemp * height)

                val normVib = ((point.vibration - minVib) / (maxVib - minVib)).coerceIn(0.0, 1.0).toFloat()
                val yVib = height - (normVib * height)

                if (index == 0) {
                    tempPath.moveTo(x, yTemp)
                    vibPath.moveTo(x, yVib)
                } else {
                    tempPath.lineTo(x, yTemp)
                    vibPath.lineTo(x, yVib)
                }

                // Draw point markers
                drawCircle(color = BentoPurple, radius = 3.5f, center = Offset(x, yTemp))
                drawCircle(color = StatusWarning, radius = 2.5f, center = Offset(x, yVib))
            }

            drawPath(
                path = tempPath,
                color = BentoPurple,
                style = Stroke(width = 3.dp.toPx())
            )
            drawPath(
                path = vibPath,
                color = StatusWarning,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

@Composable
private fun SensorGaugeCard(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontSize = 11.sp, color = BentoTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
                Text(text = unit, fontSize = 12.sp, color = BentoTextSecondary, modifier = Modifier.padding(bottom = 2.dp))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 10.sp, color = BentoTextSecondary)
        }
    }
}

@Composable
private fun LegendBadge(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, fontSize = 10.sp, color = BentoTextSecondary)
    }
}
