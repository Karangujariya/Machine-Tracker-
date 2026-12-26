package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (status.uppercase()) {
        "OPERATIONAL" -> Triple(BentoBlueBadgeBg, BentoBlueBadgeText, "OPTIMAL")
        "WARNING" -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "WARNING")
        "MAINTENANCE" -> Triple(Color(0xFFFFEDD5), Color(0xFF9A3412), "IN SERVICE")
        "IDLE" -> Triple(BentoTrack, BentoTextSecondary, "IDLE")
        "COMPLETED" -> Triple(BentoBlueBadgeBg, BentoBlueBadgeText, "COMPLETED")
        "IN_PROGRESS" -> Triple(BentoPurpleLight, BentoPurpleDark, "IN PROGRESS")
        "PENDING" -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "PENDING")
        else -> Triple(BentoCardLavender, BentoPurpleDark, status)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(1.dp, textColor.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Text(
                text = label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            )
        }
    }
}

@Composable
fun PriorityBadge(priority: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (priority.uppercase()) {
        "CRITICAL" -> Triple(Color(0xFFFFDAD6), BentoAlertRed, "CRITICAL")
        "HIGH" -> Triple(Color(0xFFFFEDD5), Color(0xFF9A3412), "HIGH")
        "MEDIUM" -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "MEDIUM")
        else -> Triple(BentoCardLavender, BentoPurpleDark, "LOW")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(1.dp, textColor.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
fun MetricGauge(
    title: String,
    value: String,
    unit: String,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, BentoBorder, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = BentoCardWhite),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title.uppercase(),
                fontSize = 10.sp,
                color = BentoTextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = value,
                    fontSize = 24.sp,
                    color = BentoTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = unit,
                    fontSize = 12.sp,
                    color = BentoTextSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

