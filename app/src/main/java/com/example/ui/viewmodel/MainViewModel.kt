package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.MachineryRepository
import com.example.i18n.LocalizationManager
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.Booking
import com.example.data.remote.LedgerTransaction
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class NavTab {
    DASHBOARD,
    EQUIPMENT,
    MAINTENANCE,
    TELEMETRY,
    FINANCE,
    OPERATORS,
    BOOKINGS,
    LEDGER
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = MasterMachineryDatabase.getInstance(application)
    val repository = MachineryRepository(database, viewModelScope)
    private val firestoreRepository = FirestoreRepository()
    val localization = LocalizationManager(application)

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _ledgerTransactions = MutableStateFlow<List<LedgerTransaction>>(emptyList())
    val ledgerTransactions: StateFlow<List<LedgerTransaction>> = _ledgerTransactions.asStateFlow()

    private fun loadFirestoreData() {
        viewModelScope.launch {
            _bookings.value = firestoreRepository.getBookings()
            _ledgerTransactions.value = firestoreRepository.getLedgerTransactions()
        }
    }

    fun addBooking(booking: Booking) {
        viewModelScope.launch {
            firestoreRepository.addBooking(booking)
            loadFirestoreData()
        }
    }

    fun addLedgerTransaction(tx: LedgerTransaction) {
        viewModelScope.launch {
            firestoreRepository.addLedgerTransaction(tx)
            loadFirestoreData()
        }
    }

    val currentLanguage = localization.currentLanguage

    private val _currentTab = MutableStateFlow(NavTab.DASHBOARD)
    val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

    val equipmentList: StateFlow<List<EquipmentEntity>> = repository.allEquipment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val maintenanceSchedules: StateFlow<List<MaintenanceScheduleEntity>> = repository.allSchedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emiPayments: StateFlow<List<EMIPaymentEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val operators: StateFlow<List<OperatorEntity>> = repository.allOperators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedEquipmentId = MutableStateFlow("CAT-336")
    val selectedEquipmentId: StateFlow<String> = _selectedEquipmentId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedTelemetryHistory: StateFlow<List<TelemetryPointEntity>> = _selectedEquipmentId
        .flatMapLatest { id -> repository.getEquipmentTelemetry(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLiveStreaming = MutableStateFlow(true)
    val isLiveStreaming: StateFlow<Boolean> = _isLiveStreaming.asStateFlow()

    private val _anomalyAlert = MutableStateFlow<String?>(null)
    val anomalyAlert: StateFlow<String?> = _anomalyAlert.asStateFlow()

    private val _equipmentSearchQuery = MutableStateFlow("")
    val equipmentSearchQuery: StateFlow<String> = _equipmentSearchQuery.asStateFlow()

    private val _equipmentCategoryFilter = MutableStateFlow("ALL")
    val equipmentCategoryFilter: StateFlow<String> = _equipmentCategoryFilter.asStateFlow()

    private val _maintenanceFilter = MutableStateFlow("ALL")
    val maintenanceFilter: StateFlow<String> = _maintenanceFilter.asStateFlow()

    private val _activeVoucherSchedule = MutableStateFlow<MaintenanceScheduleEntity?>(null)
    val activeVoucherSchedule: StateFlow<MaintenanceScheduleEntity?> = _activeVoucherSchedule.asStateFlow()

    private var liveStreamJob: Job? = null

    private val _autoPrintEnabled = MutableStateFlow(false)
    val autoPrintEnabled: StateFlow<Boolean> = _autoPrintEnabled.asStateFlow()

    init {
        val prefs = application.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        _autoPrintEnabled.value = prefs.getBoolean("auto_print", false)
        startLiveTelemetryStream()
        loadFirestoreData()
    }

    fun toggleAutoPrint() {
        val newState = !_autoPrintEnabled.value
        _autoPrintEnabled.value = newState
        val prefs = getApplication<Application>().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putBoolean("auto_print", newState).apply()
    }

    fun selectTab(tab: NavTab) {
        _currentTab.value = tab
    }

    fun toggleLanguage() {
        localization.toggleLanguage()
    }

    fun t(key: String, default: String = ""): String {
        return localization.t(key, default)
    }

    fun setSearchQuery(query: String) {
        _equipmentSearchQuery.value = query
    }

    fun setCategoryFilter(cat: String) {
        _equipmentCategoryFilter.value = cat
    }

    fun setMaintenanceFilter(status: String) {
        _maintenanceFilter.value = status
    }

    fun selectEquipmentForTelemetry(id: String) {
        _selectedEquipmentId.value = id
    }

    fun toggleLiveStreaming() {
        _isLiveStreaming.value = !_isLiveStreaming.value
        if (_isLiveStreaming.value) {
            startLiveTelemetryStream()
        } else {
            liveStreamJob?.cancel()
        }
    }

    private fun startLiveTelemetryStream() {
        liveStreamJob?.cancel()
        liveStreamJob = viewModelScope.launch {
            while (isActive && _isLiveStreaming.value) {
                delay(3000L) // 3-second real-time telemetry heartbeat
                val currentEqList = equipmentList.value
                val selectedId = _selectedEquipmentId.value
                val machine = currentEqList.find { it.id == selectedId } ?: currentEqList.firstOrNull()
                if (machine != null && machine.status != "IDLE") {
                    // Inject sensor variations
                    val deltaTemp = Random.nextDouble(-0.6, 0.7)
                    val deltaVib = Random.nextDouble(-0.15, 0.15)
                    val deltaRpm = Random.nextInt(-25, 25)
                    val newTemp = (machine.tempC + deltaTemp).coerceIn(35.0, 105.0)
                    val newVib = (machine.vibrationMmS + deltaVib).coerceIn(0.4, 6.5)
                    val newRpm = (machine.rpm + deltaRpm).coerceAtLeast(600)
                    val newPressure = (machine.hydraulicPressurePsi + Random.nextDouble(-30.0, 30.0)).coerceAtLeast(50.0)

                    repository.injectTelemetrySample(machine.id, newTemp, newVib, newRpm, newPressure)

                    if (newVib > 4.5 || newTemp > 94.0) {
                        _anomalyAlert.value = "CRITICAL: Sensor Threshold Exceeded on ${machine.name}! Temp: ${"%.1f".format(newTemp)}°C, Vibration: ${"%.2f".format(newVib)} mm/s"
                    }
                }
            }
        }
    }

    fun triggerAnomalySimulation() {
        viewModelScope.launch {
            val selectedId = _selectedEquipmentId.value
            val machine = equipmentList.value.find { it.id == selectedId } ?: return@launch
            val highTemp = 96.8
            val highVib = 5.4
            val spikeRpm = machine.rpm + 400
            repository.injectTelemetrySample(machine.id, highTemp, highVib, spikeRpm, 3850.0)
            repository.updateEquipmentStatus(machine.id, "WARNING")
            _anomalyAlert.value = "PREDICTIVE ALERT: Bearing Degradation & Vibration Anomaly detected on ${machine.name}! Immediate inspection scheduled."
        }
    }

    fun dismissAnomalyAlert() {
        _anomalyAlert.value = null
    }

    fun addEquipment(
        id: String,
        name: String,
        category: String,
        hours: Double,
        operator: String,
        location: String,
        rentalRate: Double,
        loanPrincipal: Double,
        monthlyEmi: Double
    ) {
        viewModelScope.launch {
            val newEq = EquipmentEntity(
                id = id.trim().uppercase(),
                name = name.trim(),
                category = category,
                status = "OPERATIONAL",
                operatingHours = hours,
                healthScore = 95,
                tempC = 68.0,
                vibrationMmS = 1.2,
                rpm = 1800,
                hydraulicPressurePsi = 3100.0,
                fuelLevelPct = 100,
                lastServicedDate = "2026-09-01",
                nextServiceDueHours = hours + 250.0,
                assignedOperator = operator,
                location = location,
                rentalRatePerDay = rentalRate,
                isRented = false,
                loanPrincipal = loanPrincipal,
                loanPaid = 0.0,
                monthlyEmi = monthlyEmi
            )
            repository.addEquipment(newEq)
        }
    }

    fun scheduleMaintenance(
        equipmentId: String,
        title: String,
        serviceType: String,
        dueDate: String,
        priority: String,
        technician: String,
        estimatedCost: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val machine = equipmentList.value.find { it.id == equipmentId }
            val schedule = MaintenanceScheduleEntity(
                equipmentId = equipmentId,
                equipmentName = machine?.name ?: equipmentId,
                title = title,
                serviceType = serviceType,
                dueDate = dueDate,
                priority = priority,
                status = "PENDING",
                technicianName = technician,
                estimatedCost = estimatedCost,
                notes = notes
            )
            repository.scheduleMaintenance(schedule)
            if (priority == "CRITICAL") {
                repository.updateEquipmentStatus(equipmentId, "MAINTENANCE")
            }
        }
    }

    fun updateScheduleStatus(id: Long, status: String, equipmentId: String? = null) {
        viewModelScope.launch {
            repository.updateScheduleStatus(id, status)
            if (status == "COMPLETED" && equipmentId != null) {
                repository.updateEquipmentStatus(equipmentId, "OPERATIONAL")
            }
        }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            repository.deleteSchedule(id)
        }
    }

    fun recordEMIPayment(
        equipmentId: String,
        amount: Double,
        narrationEn: String,
        narrationGu: String
    ) {
        viewModelScope.launch {
            val machine = equipmentList.value.find { it.id == equipmentId }
            val receipt = "MM-FIN-${System.currentTimeMillis().toString().takeLast(6)}"
            val payment = EMIPaymentEntity(
                equipmentId = equipmentId,
                equipmentName = machine?.name ?: equipmentId,
                amount = amount,
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                narrationEn = narrationEn,
                narrationGu = narrationGu,
                receiptNumber = receipt,
                status = "PAID"
            )
            repository.logEMIPayment(payment)
        }
    }

    fun toggleOperatorShift(id: String, currentStatus: String) {
        viewModelScope.launch {
            repository.toggleOperatorShift(id, currentStatus)
        }
    }

    fun openVoucher(schedule: MaintenanceScheduleEntity) {
        _activeVoucherSchedule.value = schedule
    }

    fun closeVoucher() {
        _activeVoucherSchedule.value = null
    }
}
