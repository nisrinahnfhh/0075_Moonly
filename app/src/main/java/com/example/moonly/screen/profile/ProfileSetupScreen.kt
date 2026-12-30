
package com.example.moonly.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.ProfileEvent
import com.example.moonly.viewmodel.ProfileViewModel

// Warna khusus halaman Profile Setup
private val SoftPink = Color(0xFFFCF5F9)
private val Plum = Color(0xFF804477)
private val LightLavender = Color(0xFFF1E5F0)
private val SoftText = Color(0xFF806F7C)
private val CardWhite = Color(0xFFFFFEFF)

// REQ-PRF-01 dan REQ-PRF-02
@Composable
fun ProfileSetupScreen(onDone: () -> Unit) {

    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: ProfileViewModel =
        viewModel(factory = ProfileViewModel.factory(container))

    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    var showForm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!showForm) viewModel.load()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is ProfileEvent.Message) {
                snackbar.showSnackbar(event.text)
            }
        }
    }

    // Pemeriksaan kelengkapan profil
    LaunchedEffect(state.isLoading, state.loadError) {
        if (!showForm && !state.isLoading && state.loadError == null) {
            if (
                state.avgCycle.isNotBlank() &&
                state.avgPeriod.isNotBlank()
            ) {
                onDone()
            } else {
                showForm = true
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar)
        },
        containerColor = SoftPink
    ) { padding ->

        when {
            state.loadError != null -> {
                ErrorState(
                    message = state.loadError ?: "",
                    onRetry = { viewModel.load() },
                    modifier = Modifier.padding(padding)
                )
            }

            !showForm || state.isLoading -> {
                LoadingBox(
                    Modifier.padding(padding)
                )
            }

            else -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SoftPink)
                        .padding(padding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = 22.dp,
                            vertical = 28.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    // HEADER
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {

                        // Ikon bulan
                        Surface(
                            shape = CircleShape,
                            color = LightLavender,
                            modifier = Modifier.padding(bottom = 18.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "☾",
                                    fontSize = 27.sp,
                                    color = Plum
                                )
                            }
                        }

                        Text(
                            text = "Sedikit Tentang Dirimu",
                            fontSize = 28.sp,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = Plum
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Yuk, lengkapi beberapa informasi agar Moonly bisa membantu mengenali siklusmu.",
                            fontSize = 13.sp,
                            lineHeight = 21.sp,
                            color = SoftText
                        )
                    }

                    // FORM CARD
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        shadowElevation = 2.dp
                    ) {

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {

                            Text(
                                text = "Informasi Pribadi",
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Plum
                            )

                            Text(
                                text = "Informasi ini membantu memperkirakan siklus menstruasimu.",
                                fontSize = 12.sp,
                                color = SoftText,
                                lineHeight = 18.sp
                            )

                            // Tanggal lahir
                            DateField(
                                value = state.birthDate,
                                label = "Tanggal lahir",
                                error = state.birthDateError,
                                enabled = false
                            )

                            // Rata-rata panjang siklus
                            MoonlyTextField(
                                value = state.avgCycle,
                                onValueChange = viewModel::onAvgCycleChange,
                                label = "Rata-rata panjang siklus (hari)",
                                error = state.avgCycleError,
                                keyboardType = KeyboardType.Number,
                                enabled = !state.isSaving
                            )

                            // Rata-rata durasi haid
                            MoonlyTextField(
                                value = state.avgPeriod,
                                onValueChange = viewModel::onAvgPeriodChange,
                                label = "Rata-rata durasi haid (hari)",
                                error = state.avgPeriodError,
                                keyboardType = KeyboardType.Number,
                                enabled = !state.isSaving
                            )
                        }
                    }

                    // CATATAN
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "♡",
                            color = Plum,
                            fontSize = 19.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Text(
                            text = "Tenang saja, kamu bisa memperbarui informasi ini kapan saja melalui halaman profil.",
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            color = SoftText
                        )
                    }

                    // TOMBOL SIMPAN
                    PrimaryButton(
                        text = "Simpan Profil",
                        isLoading = state.isSaving,
                        onClick = {
                            viewModel.save(onSaved = onDone)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )

                    // FOOTER
                    Text(
                        text = "Made with love ♡ Moonly",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        color = SoftText
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
