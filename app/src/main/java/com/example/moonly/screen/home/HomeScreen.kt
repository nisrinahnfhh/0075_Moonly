package com.example.moonly.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.WeekStrip
import com.example.moonly.util.Prediction
import com.example.moonly.util.formatDisplay
import com.example.moonly.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onAddCycle: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenStats: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when {
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> ErrorState(
                message = state.error ?: "",
                onRetry = { viewModel.load() },
                modifier = Modifier.padding(padding)
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                MaterialTheme.colorScheme.background
                            ),
                            endY = 1200f
                        )
                    )
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Halo, ${state.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(12.dp))
                WeekStrip()
                Spacer(Modifier.height(36.dp))

                val prediction = state.prediction
                if (prediction == null) {
                    EmptyState(
                        title = "Belum ada data siklus",
                        message = "Catat siklus pertamamu untuk melihat prediksi haid dan masa subur."
                    )
                } else {
                    Countdown(prediction)
                }

                Spacer(Modifier.height(28.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    ActionButton("Catat siklus", Icons.Filled.Add, onAddCycle, Modifier.weight(1f), true)
                    ActionButton("Log harian", Icons.Filled.Edit, onOpenLog, Modifier.weight(1f))
                    ActionButton("Kalender", Icons.Filled.DateRange, onOpenCalendar, Modifier.weight(1f))
                    ActionButton("Statistik", Icons.Filled.Info, onOpenStats, Modifier.weight(1f))
                }

                if (prediction != null) {
                    Spacer(Modifier.height(32.dp))
                    Text(
                        text = "Ringkasan siklusmu",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryCard("Hari siklus", "${prediction.cycleDay}")
                        SummaryCard("Rata-rata siklus", "${prediction.avgCycleLength} hari")
                        SummaryCard(
                            "Masa subur",
                            "${formatDisplay(prediction.fertileStart)} - ${formatDisplay(prediction.fertileEnd)}"
                        )
                        SummaryCard("Perkiraan ovulasi", formatDisplay(prediction.ovulation))
                        state.lastCycle?.let {
                            SummaryCard(
                                "Siklus terakhir",
                                "${formatDisplay(it.startDate)} - ${formatDisplay(it.endDate)}"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                // REQ-PRD-04
                Text(
                    text = "Prediksi hanya estimasi dan bukan saran medis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Countdown(prediction: Prediction) {
    val days = prediction.daysUntilNext
    Text(
        text = if (days < 0) "Haid terlambat" else "Haid berikutnya",
        style = MaterialTheme.typography.titleMedium
    )
    Text(
        text = when {
            days > 0 -> "$days hari lagi"
            days == 0 -> "Hari ini"
            else -> "${-days} hari"
        },
        style = MaterialTheme.typography.displayMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = "Perkiraan ${formatDisplay(prediction.nextPeriod)}",
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = "Fase: ${prediction.phase}",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if (highlighted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
                contentColor = if (highlighted) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(150.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}