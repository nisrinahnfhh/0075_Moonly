
package com.example.moonly.screen.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.moonly.MoonlyApp
import com.example.moonly.model.Reminder
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.util.formatDateTimeDisplay
import com.example.moonly.viewmodel.ReminderViewModel

// Warna khusus halaman Pengingat
private val ReminderPlum = Color(0xFF7B3F73)
private val ReminderPlumDark = Color(0xFF5A2A54)
private val ReminderPink = Color(0xFFF6E3EE)
private val ReminderBackground = Color(0xFFFBF7FA)
private val ReminderText = Color(0xFF2B1B28)
private val ReminderMuted = Color(0xFF8A7886)
private val ReminderRose = Color(0xFFD9506A)
private val ReminderBlue = Color(0xFF5B82C4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen() {

    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: ReminderViewModel =
        viewModel(factory = ReminderViewModel.factory(container))

    val state by viewModel.uiState.collectAsState()
    val edit by viewModel.edit.collectAsState()

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect {
            snackbar.showSnackbar(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pengingat",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ReminderText
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ReminderBackground
                )
            )
        },

        snackbarHost = {
            SnackbarHost(hostState = snackbar)
        },

        containerColor = ReminderBackground

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // Deskripsi halaman
            Text(
                text = "Satu langkah kecil untuk menjaga rutinitas dan memahami tubuhmu.",
                style = MaterialTheme.typography.bodySmall,
                color = ReminderMuted,
                lineHeight = 18.sp,
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 8.dp
                )
            )

            // Tombol sinkronisasi prediksi
            OutlinedButton(
                onClick = {
                    viewModel.syncWithPrediction()
                },
                enabled = !state.isLoading && state.reminders.isNotEmpty(),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = ReminderPink,
                    contentColor = ReminderPlumDark
                )
            ) {
                Text(
                    text = "Samakan dengan prediksi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }

            // Daftar pengingat
            Box(
                modifier = Modifier.weight(1f)
            ) {

                when {

                    state.isLoading -> {
                        LoadingBox()
                    }

                    state.error != null -> {
                        ErrorState(
                            message = state.error ?: "",
                            onRetry = {
                                viewModel.load()
                            }
                        )
                    }

                    state.reminders.isEmpty() -> {
                        EmptyState(
                            title = "Belum ada pengingat",
                            message = "Pengingat bawaan dibuat otomatis saat kamu mendaftar."
                        )
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            items(
                                state.reminders,
                                key = { it.id }
                            ) { reminder ->

                                ReminderItem(
                                    reminder = reminder,
                                    onToggle = {
                                        viewModel.toggleActive(reminder)
                                    },
                                    onEdit = {
                                        viewModel.openEdit(reminder)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog edit pengingat
    edit?.let { e ->

        AlertDialog(
            onDismissRequest = {
                viewModel.dismissEdit()
            },

            shape = RoundedCornerShape(28.dp),

            containerColor = Color.White,

            title = {
                Text(
                    text = "Ubah Pengingat",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ReminderPlumDark
                )
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    MoonlyTextField(
                        value = e.title,
                        onValueChange = viewModel::onTitleChange,
                        label = "Judul",
                        error = e.titleError,
                        enabled = !e.isSaving
                    )

                    MoonlyTextField(
                        value = e.type,
                        onValueChange = viewModel::onTypeChange,
                        label = "Jenis",
                        error = e.typeError,
                        enabled = !e.isSaving
                    )

                    MoonlyTextField(
                        value = e.date,
                        onValueChange = viewModel::onDateChange,
                        label = "Tanggal (YYYY-MM-DD)",
                        error = e.dateError,
                        enabled = !e.isSaving
                    )

                    MoonlyTextField(
                        value = e.time,
                        onValueChange = {
                            viewModel.onTimeChange(it.replace('.', ':'))
                        },
                        label = "Jam (HH:mm)",
                        error = e.timeError,
                        enabled = !e.isSaving
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "Pengingat aktif",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = ReminderText
                        )

                        Switch(
                            checked = e.isActive,
                            onCheckedChange = viewModel::onActiveChange
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.save()
                    },
                    enabled = !e.isSaving
                ) {
                    Text(
                        text = "Simpan",
                        color = ReminderPlum,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissEdit()
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = ReminderMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun ReminderItem(
    reminder: Reminder,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {

    // Ikon dan warna berdasarkan jenis pengingat
    val (icon, accent, iconBackground) = when (reminder.type) {

        "haid" -> Triple(
            Icons.Filled.DateRange,
            ReminderRose,
            Color(0xFFFCE9ED)
        )

        "masa_subur" -> Triple(
            Icons.Filled.Favorite,
            ReminderBlue,
            Color(0xFFEAF0FA)
        )

        "log_harian" -> Triple(
            Icons.Filled.Edit,
            ReminderPlum,
            Color(0xFFF1E8F1)
        )

        else -> Triple(
            Icons.Filled.Notifications,
            ReminderPlum,
            ReminderPink
        )
    }

    val contentAlpha = if (reminder.isActive) 1f else 0.5f

    Card(
        onClick = onEdit,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )

    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 15.dp
                ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Ikon pengingat
            Box(
                modifier = Modifier
                    .alpha(contentAlpha)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBackground),

                contentAlignment = Alignment.Center

            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(13.dp)
            )

            // Informasi pengingat
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha),

                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ReminderText
                )

                Text(
                    text = formatDateTimeDisplay(reminder.remindAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = ReminderMuted
                )

                if (!reminder.isActive) {

                    Text(
                        text = "Nonaktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = ReminderRose
                    )
                }
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            // Switch aktif / nonaktif
            Switch(
                checked = reminder.isActive,
                onCheckedChange = {
                    onToggle()
                }
            )
        }
    }
}
