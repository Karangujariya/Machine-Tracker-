package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.Booking
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.GujaratiFormatter

@Composable
fun BookingsScreen(viewModel: MainViewModel, bookings: List<Booking>) {
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isGu = currentLanguage == "gu"

    Scaffold(
        containerColor = BentoBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO: Add Booking dialog */ },
                containerColor = BentoPurple,
                contentColor = BentoCardWhite,
                shape = RoundedCornerShape(999.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Booking")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (isGu) "સક્રિય બુકિંગ અને ભાડાં" else "Active Bookings & Rentals",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BentoTextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(bookings) { booking ->
                    BookingCard(booking, isGu)
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: Booking, isGu: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.clientName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
                Surface(
                    color = BentoPurpleLight,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = booking.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        color = BentoPurpleDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Machine: ${booking.machineId}", fontSize = 12.sp, color = BentoTextSecondary)
            Text(text = "Location: ${booking.projectLocation}", fontSize = 12.sp, color = BentoTextSecondary)
            Text(
                text = "Duration: ${GujaratiFormatter.format(booking.startDate, isGu)} - ${GujaratiFormatter.format(booking.endDate, isGu)}",
                fontSize = 12.sp,
                color = BentoTextSecondary
            )
        }
    }
}
