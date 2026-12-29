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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.model.Reminder
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.util.formatDateTimeDisplay
import com.example.moonly.viewmodel.ReminderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen() {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: ReminderViewModel = viewModel(factory = ReminderViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val edit by viewModel.edit.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(Unit) { viewModel.events.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pengingat") }) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Text(
                text = "Ketuk kartu untuk mengubah. Pengingat hanya tampil di aplikasi, tanpa notifikasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            OutlinedButton(
                onClick = { viewModel.syncWithPrediction() },
                enabled = !state.isLoading && state.reminders.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) { Text("Samakan dengan prediksi") }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> LoadingBox()
                    state.error != null -> ErrorState(
                        message = state.error ?: "",
                        onRetry = { viewModel.load() }
                    )
                    state.reminders.isEmpty() -> EmptyState(
                        title = "Belum ada pengingat",
                        message = "Pengingat bawaan dibuat otomatis saat kamu mendaftar."
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.reminders, key = { it.id }) { reminder ->
                            ReminderItem(
                                reminder = reminder,
                                onToggle = { viewModel.toggleActive(reminder) },
                                onEdit = { viewModel.openEdit(reminder) }
                            )
                        }
                    }
                }
            }
        }
    }

    edit?.let { e ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissEdit() },
            title = { Text("Ubah Pengingat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                        onValueChange = { viewModel.onTimeChange(it.replace('.', ':')) },
                        label = "Jam (HH:mm)",
                        error = e.timeError,
                        enabled = !e.isSaving
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Aktif")
                        Switch(checked = e.isActive, onCheckedChange = viewModel::onActiveChange)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.save() }, enabled = !e.isSaving) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissEdit() }) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderItem(
    reminder: Reminder,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    // Ikon dan warna mengikuti jenis pengingat
    val (icon, accent) = when (reminder.type) {
        "haid" -> Icons.Filled.DateRange to Color(0xFFD9506A)
        "masa_subur" -> Icons.Filled.Favorite to Color(0xFF5B82C4)
        "log_harian" -> Icons.Filled.Edit to MaterialTheme.colorScheme.primary
        else -> Icons.Filled.Notifications to MaterialTheme.colorScheme.primary
    }
    val contentAlpha = if (reminder.isActive) 1f else 0.45f

    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .alpha(contentAlpha)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha)
            ) {
                Text(text = reminder.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = formatDateTimeDisplay(reminder.remindAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!reminder.isActive) {
                    Text(text = "Nonaktif", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.width(8.dp))
            Switch(checked = reminder.isActive, onCheckedChange = { onToggle() })
        }
    }
}