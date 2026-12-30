
package com.example.moonly.screen.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.R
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
            else -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Latar diam di belakang, konten di atasnya yang bisa di-scroll
                Image(
                    painter = painterResource(id = R.drawable.bg_home),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(32.dp))

                    // Sapaan pengguna
                    Text(
                        text = "Halo, ${state.name.replaceFirstChar { it.uppercase() }}",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 27.sp,
                        lineHeight = 34.sp,
                        color = Color(0xFF5A2A54),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))
                    WeekStrip()
                    Spacer(Modifier.height(28.dp))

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
                        ActionButton(
                            "Catat siklus",
                            Icons.Filled.Add,
                            onAddCycle,
                            Modifier.weight(1f),
                            true
                        )
                        ActionButton(
                            "Log harian",
                            Icons.Filled.Edit,
                            onOpenLog,
                            Modifier.weight(1f)
                        )
                        ActionButton(
                            "Kalender",
                            Icons.Filled.DateRange,
                            onOpenCalendar,
                            Modifier.weight(1f)
                        )
                        ActionButton(
                            "Statistik",
                            Icons.Filled.Info,
                            onOpenStats,
                            Modifier.weight(1f)
                        )
                    }

                    if (prediction != null) {
                        val isLate = prediction.daysUntilNext < 0

                        Spacer(Modifier.height(32.dp))

                        Text(
                            text = "Ringkasan siklusmu",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                Modifier.padding(
                                    horizontal = 18.dp,
                                    vertical = 4.dp
                                )
                            ) {
                                SummaryRow(
                                    "Rata-rata siklus",
                                    "${prediction.avgCycleLength} hari"
                                )

                                state.lastCycle?.let {
                                    HorizontalDivider()
                                    SummaryRow(
                                        "Siklus terakhir",
                                        "${formatDisplay(it.startDate)} - ${formatDisplay(it.endDate)}"
                                    )
                                }

                                // Saat terlambat, tanggal subur sudah lewat sehingga disembunyikan
                                if (!isLate) {
                                    HorizontalDivider()
                                    SummaryRow(
                                        "Masa subur",
                                        "${formatDisplay(prediction.fertileStart)} - ${formatDisplay(prediction.fertileEnd)}"
                                    )

                                    HorizontalDivider()
                                    SummaryRow(
                                        "Perkiraan ovulasi",
                                        formatDisplay(prediction.ovulation)
                                    )
                                }
                            }
                        }

                        if (isLate) {
                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "Jika haid Anda telah datang, silakan pilih Catat Siklus untuk memperbarui prediksi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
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
}

@Composable
private fun Countdown(prediction: Prediction) {
    val days = prediction.daysUntilNext
    val progress = (
            prediction.cycleDay.toFloat() /
                    prediction.avgCycleLength.toFloat()
            ).coerceIn(0f, 1f)

    val ringColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    // Lingkaran countdown
    Box(
        modifier = Modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(
                width = 12.dp.toPx(),
                cap = StrokeCap.Round
            )
            val inset = stroke.width / 2
            val arcSize = Size(
                size.width - stroke.width,
                size.height - stroke.width
            )

            drawCircle(
                color = surfaceColor,
                radius = size.minDimension / 2 - inset
            )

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
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                color = ringColor
            )

            Text(
                text = when {
                    days > 0 -> "$days hari"
                    days == 0 -> "Hari ini"
                    else -> "${-days} hari"
                },
                fontSize = 40.sp,
                lineHeight = 50.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                color = ringColor
            )

            Text(
                text = "Perkiraan ${formatDisplay(prediction.nextPeriod)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    // Informasi hari siklus
    Surface(
        shape = CircleShape,
        color = ringColor.copy(alpha = 0.12f)
    ) {
        Text(
            text = if (days < 0) {
                "Hari ke-${prediction.cycleDay}, menunggu haid"
            } else {
                "Hari ke-${prediction.cycleDay}, fase ${prediction.phase.lowercase()}"
            },
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            letterSpacing = 0.3.sp,
            color = Color(0xFF5A2A54),
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 9.dp
            )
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
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(60.dp),
            shape = RoundedCornerShape(20.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if (highlighted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                contentColor = if (highlighted) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label
            )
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
private fun SummaryRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
