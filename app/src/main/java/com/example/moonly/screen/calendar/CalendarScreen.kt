package com.example.moonly.screen.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.ui.theme.MoonlyFertile
import com.example.moonly.ui.theme.MoonlyOvulation
import com.example.moonly.ui.theme.MoonlyPeriod
import com.example.moonly.util.MONTH_NAMES
import com.example.moonly.util.dateString
import com.example.moonly.util.daysInMonth
import com.example.moonly.util.firstDayOffset
import com.example.moonly.util.formatDisplay
import com.example.moonly.util.todayString
import com.example.moonly.viewmodel.CalendarState
import com.example.moonly.viewmodel.CalendarViewModel

private enum class DayKind { NONE, PERIOD, OVULATION, FERTILE }

private val WEEK_DAYS = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

private fun kindOf(date: String, state: CalendarState): DayKind {
    val p = state.prediction
    return when {
        date in state.periodDates -> DayKind.PERIOD
        p != null && date == p.ovulation -> DayKind.OVULATION
        p != null && date >= p.fertileStart && date <= p.fertileEnd -> DayKind.FERTILE
        else -> DayKind.NONE
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    onDateClick: (String) -> Unit,
    onOpenStats: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kalender Siklus") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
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
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                SoftCard {
                    MonthHeader(
                        title = "${MONTH_NAMES[state.month - 1]} ${state.year}",
                        onPrevious = { viewModel.previousMonth() },
                        onNext = { viewModel.nextMonth() }
                    )
                    Spacer(Modifier.height(8.dp))
                    WeekHeader()
                    Spacer(Modifier.height(4.dp))
                    MonthGrid(state = state, onDateClick = onDateClick)
                }

                Spacer(Modifier.height(16.dp))
                Legend()
                Spacer(Modifier.height(16.dp))

                val prediction = state.prediction
                if (prediction != null) {
                    val late = -prediction.daysUntilNext
                    SoftCard {
                        InfoRow(
                            if (late > 0) "Perkiraan haid" else "Haid berikutnya",
                            formatDisplay(prediction.nextPeriod)
                        )
                        if (late > 0) InfoRow("Status", "Terlambat $late hari")
                        InfoRow(
                            "Masa subur",
                            "${formatDisplay(prediction.fertileStart)} - ${formatDisplay(prediction.fertileEnd)}"
                        )
                        InfoRow("Ovulasi", formatDisplay(prediction.ovulation))
                    }
                } else {
                    Text(
                        text = "Catat siklus untuk melihat penanda masa subur dan ovulasi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Ketuk sebuah tanggal untuk mengisi log harian. Prediksi hanya estimasi dan bukan saran medis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenStats,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) { Text("Lihat Statistik Siklus") }
            }
        }
    }
}

@Composable
private fun SoftCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), content = content)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MonthHeader(title: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
        }
    }
}

@Composable
private fun WeekHeader() {
    Row(modifier = Modifier.fillMaxWidth()) {
        WEEK_DAYS.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthGrid(state: CalendarState, onDateClick: (String) -> Unit) {
    val offset = firstDayOffset(state.year, state.month)
    val total = daysInMonth(state.year, state.month)
    val today = todayString()

    val cells: List<Int?> = List(offset) { null } + (1..total).map { it }
    val padded = cells + List((7 - cells.size % 7) % 7) { null }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        padded.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val date = dateString(state.year, state.month, day)
                        DayCell(
                            day = day,
                            kind = kindOf(date, state),
                            isToday = date == today,
                            hasLog = date in state.logDates,
                            onClick = { onDateClick(date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    kind: DayKind,
    isToday: Boolean,
    hasLog: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = when (kind) {
        DayKind.PERIOD -> MoonlyPeriod
        DayKind.OVULATION -> MoonlyOvulation
        DayKind.FERTILE -> MoonlyFertile.copy(alpha = 0.28f)
        DayKind.NONE -> Color.Transparent
    }
    val textColor = when (kind) {
        DayKind.PERIOD, DayKind.OVULATION -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(background)
            .then(
                if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$day",
            color = textColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (kind != DayKind.NONE || isToday) FontWeight.Bold else FontWeight.Normal
        )
        // Titik kecil: tanggal ini sudah punya log
        if (hasLog) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (kind == DayKind.PERIOD || kind == DayKind.OVULATION) Color.White
                        else MaterialTheme.colorScheme.primary
                    )
            )
        }
    }
}

@Composable
private fun Legend() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            LegendItem("Haid", Modifier.weight(1f)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(MoonlyPeriod))
            }
            LegendItem("Masa subur", Modifier.weight(1f)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(MoonlyFertile.copy(alpha = 0.28f)))
            }
            LegendItem("Ovulasi", Modifier.weight(1f)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(MoonlyOvulation))
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            LegendItem("Hari ini", Modifier.weight(1f)) {
                Box(Modifier.size(14.dp).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape))
            }
            LegendItem("Ada log", Modifier.weight(1f)) {
                Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun LegendItem(label: String, modifier: Modifier = Modifier, marker: @Composable () -> Unit) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        marker()
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}