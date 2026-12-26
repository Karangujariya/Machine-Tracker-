package com.example.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    suspend fun getBookings(): List<Booking> {
        return try {
            val snapshot = db?.collection("bookings")?.get()?.await()
            snapshot?.toObjects(Booking::class.java) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addBooking(booking: Booking) {
        try {
            db?.collection("bookings")?.document(booking.id)?.set(booking)?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getLedgerTransactions(): List<LedgerTransaction> {
        return try {
            val snapshot = db?.collection("ledger_transactions")?.get()?.await()
            snapshot?.toObjects(LedgerTransaction::class.java) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addLedgerTransaction(transaction: LedgerTransaction) {
        try {
            db?.collection("ledger_transactions")?.document(transaction.id)?.set(transaction)?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
