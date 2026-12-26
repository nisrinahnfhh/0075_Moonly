package com.example.moonly.screen.profile

package com.example.moonly.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.ProfileEvent
import com.example.moonly.viewmodel.ProfileViewModel

// REQ-PRF-01 dan REQ-PRF-02
@Composable
fun ProfileSetupScreen(onDone: () -> Unit) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var showForm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (!showForm) viewModel.load() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is ProfileEvent.Message) snackbar.showSnackbar(event.text)
        }
    }

    // Dicek sekali setelah data dimuat: kalau sudah lengkap, langsung ke Beranda
    LaunchedEffect(state.isLoading, state.loadError) {
        if (!showForm && !state.isLoading && state.loadError == null) {
            if (state.avgCycle.isNotBlank() && state.avgPeriod.isNotBlank()) onDone()
            else showForm = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.loadError != null -> ErrorState(
                message = state.loadError ?: "",
                onRetry = { viewModel.load() },
                modifier = Modifier.padding(padding)
            )
            !showForm || state.isLoading -> LoadingBox(Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Lengkapi Profil",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Data ini dipakai untuk memperkirakan siklusmu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DateField(
                    value = state.birthDate,
                    onDateSelected = viewModel::onBirthDateChange,
                    label = "Tanggal lahir",
                    error = state.birthDateError
                )
                MoonlyTextField(
                    value = state.avgCycle,
                    onValueChange = viewModel::onAvgCycleChange,
                    label = "Rata-rata panjang siklus (hari)",
                    error = state.avgCycleError,
                    keyboardType = KeyboardType.Number,
                    enabled = !state.isSaving
                )
                MoonlyTextField(
                    value = state.avgPeriod,
                    onValueChange = viewModel::onAvgPeriodChange,
                    label = "Rata-rata durasi haid (hari)",
                    error = state.avgPeriodError,
                    keyboardType = KeyboardType.Number,
                    enabled = !state.isSaving
                )
                PrimaryButton(
                    text = "Simpan",
                    isLoading = state.isSaving,
                    onClick = { viewModel.save(onSaved = onDone) }
                )
            }
        }
    }
}