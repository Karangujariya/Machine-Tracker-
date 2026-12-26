package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.MaintenanceScheduleEntity
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NavTab

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MasterMachineryApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterMachineryApp(viewModel: MainViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val equipmentList by viewModel.equipmentList.collectAsStateWithLifecycle()
    val schedules by viewModel.maintenanceSchedules.collectAsStateWithLifecycle()
    val payments by viewModel.emiPayments.collectAsStateWithLifecycle()
    val operators by viewModel.operators.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedEquipmentId.collectAsStateWithLifecycle()
    val telemetryHistory by viewModel.selectedTelemetryHistory.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isLiveStreaming.collectAsStateWithLifecycle()
    val anomalyAlert by viewModel.anomalyAlert.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val activeVoucher by viewModel.activeVoucherSchedule.collectAsStateWithLifecycle()

    var showAddEquipmentDialog by remember { mutableStateOf(false) }
    var showScheduleMaintenanceDialog by remember { mutableStateOf(false) }
    var preselectedMachineForSchedule by remember { mutableStateOf<String?>(null) }
    var showLogEMIDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BentoBg)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Top App Bar - Bento Grid Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                            modifier = Modifier.size(38.dp)
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.adrino_logo),
                                contentDescription = "Adrino Logo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                        Column {
                            Text(
                                text = viewModel.t("app_title"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.3).sp,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = "Fleet OS • Unit 04",
                                fontSize = 11.sp,
                                color = BentoTextSecondary
                            )
                        }
                    }

                    // Language Toggle Button (English <-> Gujarati) - Bento Pill Style
                    OutlinedButton(
                        onClick = { viewModel.toggleLanguage() },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BentoCardWhite,
                            contentColor = BentoPurpleDark
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("language_toggle_btn")
                    ) {
                        Icon(Icons.Default.Language, contentDescription = "Language", tint = BentoPurple, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentLanguage == "gu") "ગુજરાતી" else "EN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoPurpleDark
                        )
                    }
                }

                // Anomaly Alert Banner (Predictive Telemetry Triggered) - Bento Alert Tile
                AnimatedVisibility(
                    visible = anomalyAlert != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    anomalyAlert?.let { alertText ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(BentoCardWhite)
                                .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(BentoAlertRed)
                                    )
                                    Text(
                                        text = alertText,
                                        fontSize = 12.sp,
                                        color = BentoTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Row {
                                    TextButton(
                                        onClick = {
                                            viewModel.dismissAnomalyAlert()
                                            viewModel.selectTab(NavTab.TELEMETRY)
                                        }
                                    ) {
                                        Text("Inspect", fontSize = 11.sp, color = BentoPurple, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { viewModel.dismissAnomalyAlert() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = BentoTextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Column(modifier = Modifier.background(BentoCardBg)) {
                Divider(color = BentoBorder, thickness = 1.dp)
                NavigationBar(
                    containerColor = BentoCardBg,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = currentTab == NavTab.DASHBOARD,
                        onClick = { viewModel.selectTab(NavTab.DASHBOARD) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text(viewModel.t("tab_dashboard"), fontSize = 10.sp, fontWeight = if (currentTab == NavTab.DASHBOARD) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_dashboard")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.EQUIPMENT,
                        onClick = { viewModel.selectTab(NavTab.EQUIPMENT) },
                        icon = { Icon(Icons.Default.PrecisionManufacturing, contentDescription = "Equipment") },
                        label = { Text(viewModel.t("tab_equipment"), fontSize = 10.sp, fontWeight = if (currentTab == NavTab.EQUIPMENT) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_equipment")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.MAINTENANCE,
                        onClick = { viewModel.selectTab(NavTab.MAINTENANCE) },
                        icon = { Icon(Icons.Default.Engineering, contentDescription = "Maintenance") },
                        label = { Text(viewModel.t("tab_maintenance"), fontSize = 10.sp, fontWeight = if (currentTab == NavTab.MAINTENANCE) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_maintenance")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.TELEMETRY,
                        onClick = { viewModel.selectTab(NavTab.TELEMETRY) },
                        icon = { Icon(Icons.Default.Speed, contentDescription = "Telemetry") },
                        label = { Text(viewModel.t("tab_analytics"), fontSize = 10.sp, fontWeight = if (currentTab == NavTab.TELEMETRY) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_telemetry")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.FINANCE,
                        onClick = { viewModel.selectTab(NavTab.FINANCE) },
                        icon = { Icon(Icons.Default.AccountBalance, contentDescription = "Finance") },
                        label = { Text(viewModel.t("tab_finance"), fontSize = 10.sp, fontWeight = if (currentTab == NavTab.FINANCE) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_finance")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.OPERATORS,
                        onClick = { viewModel.selectTab(NavTab.OPERATORS) },
                        icon = { Icon(Icons.Default.Badge, contentDescription = "Operators") },
                        label = { Text(viewModel.t("tab_operators"), fontSize = 10.sp, fontWeight = if (currentTab == NavTab.OPERATORS) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_operators")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.BOOKINGS,
                        onClick = { viewModel.selectTab(NavTab.BOOKINGS) },
                        icon = { Icon(Icons.Default.Event, contentDescription = "Bookings") },
                        label = { Text(if (currentLanguage == "gu") "બુકિંગ" else "Bookings", fontSize = 10.sp, fontWeight = if (currentTab == NavTab.BOOKINGS) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_bookings")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavTab.LEDGER,
                        onClick = { viewModel.selectTab(NavTab.LEDGER) },
                        icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Ledger") },
                        label = { Text(if (currentLanguage == "gu") "રોકડમેળ" else "Ledger", fontSize = 10.sp, fontWeight = if (currentTab == NavTab.LEDGER) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoPurpleDark,
                            selectedTextColor = BentoPurpleDark,
                            indicatorColor = BentoPurpleLight,
                            unselectedIconColor = BentoTextSecondary,
                            unselectedTextColor = BentoTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_ledger")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BentoBg)
        ) {
            when (currentTab) {
                NavTab.DASHBOARD -> DashboardScreen(
                    viewModel = viewModel,
                    equipmentList = equipmentList,
                    schedules = schedules,
                    onOpenScheduleDialog = {
                        preselectedMachineForSchedule = null
                        showScheduleMaintenanceDialog = true
                    },
                    onOpenVoucher = { schedule -> viewModel.openVoucher(schedule) }
                )
                NavTab.EQUIPMENT -> EquipmentScreen(
                    viewModel = viewModel,
                    equipmentList = equipmentList,
                    onAddEquipment = { showAddEquipmentDialog = true },
                    onScheduleServiceForMachine = { machineId ->
                        preselectedMachineForSchedule = machineId
                        showScheduleMaintenanceDialog = true
                    }
                )
                NavTab.MAINTENANCE -> MaintenanceScreen(
                    viewModel = viewModel,
                    schedules = schedules,
                    onOpenScheduleDialog = {
                        preselectedMachineForSchedule = null
                        showScheduleMaintenanceDialog = true
                    },
                    onOpenVoucher = { schedule -> viewModel.openVoucher(schedule) }
                )
                NavTab.TELEMETRY -> TelemetryScreen(
                    viewModel = viewModel,
                    equipmentList = equipmentList,
                    selectedId = selectedId,
                    telemetryHistory = telemetryHistory,
                    isStreaming = isStreaming
                )
                NavTab.FINANCE -> FinanceScreen(
                    viewModel = viewModel,
                    equipmentList = equipmentList,
                    payments = payments,
                    currentLanguage = currentLanguage,
                    onOpenLogEMIDialog = { showLogEMIDialog = true }
                )
                NavTab.OPERATORS -> OperatorsScreen(
                    viewModel = viewModel,
                    operators = operators,
                    currentLanguage = currentLanguage
                )
                NavTab.BOOKINGS -> BookingsScreen(
                    viewModel = viewModel,
                    bookings = viewModel.bookings.collectAsStateWithLifecycle().value
                )
                NavTab.LEDGER -> LedgerScreen(
                    viewModel = viewModel,
                    transactions = viewModel.ledgerTransactions.collectAsStateWithLifecycle().value,
                    onPrintReceipt = { tx ->
                        com.example.utils.PdfPrintEngine.printReceipt(
                            context = context,
                            title = if (currentLanguage == "gu") "રોકડમેળ વાઉચર" else "CASHBOOK RECEIPT",
                            transactionId = tx.id,
                            date = tx.date,
                            partyName = tx.partyName,
                            amount = com.example.utils.GujaratiFormatter.format(tx.amount.toString(), currentLanguage == "gu"),
                            paymentMode = tx.paymentMode,
                            isGujarati = currentLanguage == "gu"
                        )
                    }
                )
            }
        }
    }

    // Modal Dialogs
    if (showAddEquipmentDialog) {
        AddEquipmentDialog(
            onDismiss = { showAddEquipmentDialog = false },
            onConfirm = { id, name, category, hours, operator, location, rentalRate, loan, emi ->
                viewModel.addEquipment(id, name, category, hours, operator, location, rentalRate, loan, emi)
                showAddEquipmentDialog = false
            }
        )
    }

    if (showScheduleMaintenanceDialog) {
        val targetList = if (preselectedMachineForSchedule != null) {
            equipmentList.filter { it.id == preselectedMachineForSchedule } + equipmentList.filter { it.id != preselectedMachineForSchedule }
        } else equipmentList

        ScheduleMaintenanceDialog(
            equipmentList = targetList,
            onDismiss = {
                showScheduleMaintenanceDialog = false
                preselectedMachineForSchedule = null
            },
            onConfirm = { eqId, title, serviceType, dueDate, priority, technician, cost, notes ->
                viewModel.scheduleMaintenance(eqId, title, serviceType, dueDate, priority, technician, cost, notes)
                showScheduleMaintenanceDialog = false
                preselectedMachineForSchedule = null
            }
        )
    }

    if (showLogEMIDialog) {
        LogEMIDialog(
            equipmentList = equipmentList,
            onDismiss = { showLogEMIDialog = false },
            onConfirm = { eqId, amount, narrationEn, narrationGu ->
                viewModel.recordEMIPayment(eqId, amount, narrationEn, narrationGu)
                showLogEMIDialog = false
            }
        )
    }

    activeVoucher?.let { voucherSchedule ->
        ServiceVoucherDialog(
            schedule = voucherSchedule,
            currentLanguage = currentLanguage,
            onDismiss = { viewModel.closeVoucher() }
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

