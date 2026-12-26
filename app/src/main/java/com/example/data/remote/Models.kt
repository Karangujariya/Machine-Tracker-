package com.example.data.remote

data class Booking(
    val id: String = "",
    val machineId: String = "",
    val clientName: String = "",
    val projectLocation: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val status: String = "ACTIVE"
)

data class LedgerTransaction(
    val id: String = "",
    val type: String = "INCOME", // INCOME, EXPENSE
    val amount: Double = 0.0,
    val paymentMode: String = "CASH", // CASH, BANK_TRANSFER, NEFT
    val reference: String = "",
    val partyName: String = "",
    val taxStatus: String = "TAXABLE",
    val date: String = ""
)
