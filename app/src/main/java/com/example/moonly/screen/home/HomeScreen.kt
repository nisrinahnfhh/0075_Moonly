package com.example.moonly.screen.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(20.dp))
                WeekStrip()
                Spacer(Modifier.height(24.dp))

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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard("Rata-rata siklus", "${prediction.avgCycleLength} hari", Modifier.fillMaxWidth())
                        SummaryCard(
                            "Masa subur",
                            "${formatDisplay(prediction.fertileStart)} - ${formatDisplay(prediction.fertileEnd)}",
                            Modifier.fillMaxWidth()
                        )
                        SummaryCard("Perkiraan ovulasi", formatDisplay(prediction.ovulation), Modifier.fillMaxWidth())
                        state.lastCycle?.let {
                            SummaryCard(
                                "Siklus terakhir",
                                "${formatDisplay(it.startDate)} - ${formatDisplay(it.endDate)}",
                                Modifier.fillMaxWidth()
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
    val progress = (prediction.cycleDay.toFloat() / prediction.avgCycleLength.toFloat())
        .coerceIn(0f, 1f)
    val ringColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        // Cincin menunjukkan sudah sejauh mana siklus berjalan
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            val inset = stroke.width / 2
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            drawCircle(color = surfaceColor, radius = size.minDimension / 2 - inset)
            drawArc(
                color = ringColor.copy(alpha = 0.15f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (days < 0) "Haid terlambat" else "Haid berikutnya",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = when {
                    days > 0 -> "$days hari"
                    days == 0 -> "Hari ini"
                    else -> "${-days} hari"
                },
                style = MaterialTheme.typography.displayMedium,
                fontSize = 34.sp,
                lineHeight = 42.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                color = ringColor
            )
            Text(
                text = formatDisplay(prediction.nextPeriod),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    Surface(shape = CircleShape, color = ringColor.copy(alpha = 0.12f)) {
        Text(
            text = "Hari ke-${prediction.cycleDay} · Fase ${prediction.phase}",
            style = MaterialTheme.typography.labelLarge,
            color = ringColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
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
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}