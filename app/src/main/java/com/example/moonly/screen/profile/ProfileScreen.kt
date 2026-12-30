
package com.example.moonly.screen.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PasswordField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.ProfileEvent
import com.example.moonly.viewmodel.ProfileViewModel

// ==========================================
// WARNA KHUSUS MOONLY
// ==========================================

private val MoonlyBackground = Color(0xFFFFF8FB)
private val MoonlyWhite = Color(0xFFFFFFFF)
private val MoonlyPink = Color(0xFFF4DDEB)
private val MoonlyMauve = Color(0xFF874875)
private val MoonlyDark = Color(0xFF493442)
private val MoonlyMuted = Color(0xFF9B8492)
private val MoonlyBorder = Color(0xFFF0E1EA)
private val MoonlyRose = Color(0xFFB85D7B)


// ==========================================
// PROFILE SCREEN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onOpenSymptoms: () -> Unit,
    onOpenExport: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val container =
        (LocalContext.current.applicationContext as MoonlyApp).container

    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.factory(container)
    )

    val state by viewModel.uiState.collectAsState()
    val password by viewModel.password.collectAsState()

    val snackbar = remember {
        SnackbarHostState()
    }

    var confirmLogout by remember {
        mutableStateOf(false)
    }

    var isEditing by rememberSaveable {
        mutableStateOf(false)
    }

    // Memuat data profil
    LaunchedEffect(Unit) {
        viewModel.load()
    }

    // Mengelola event dari ViewModel
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProfileEvent.Message -> {
                    snackbar.showSnackbar(event.text)
                }

                ProfileEvent.LoggedOut -> {
                    onLoggedOut()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Profil",
                        style = MaterialTheme.typography.titleLarge,
                        color = MoonlyDark
                    )
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbar)
        },
        containerColor = MoonlyBackground
    ) { padding ->

        when {

            // ==================================
            // LOADING
            // ==================================

            state.isLoading -> {
                LoadingBox(
                    Modifier.padding(padding)
                )
            }

            // ==================================
            // ERROR
            // ==================================

            state.loadError != null -> {
                ErrorState(
                    message = state.loadError ?: "",
                    onRetry = {
                        viewModel.load()
                    },
                    modifier = Modifier.padding(padding)
                )
            }

            // ==================================
            // KONTEN PROFIL
            // ==================================

            else -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = 20.dp,
                            vertical = 16.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    if (!isEditing) {

                        // ==================================
                        // HEADER PROFIL - FEMININE STYLE
                        // ==================================

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {

                            Surface(
                                modifier = Modifier.size(62.dp),
                                shape = CircleShape,
                                color = MoonlyPink
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = state.name
                                            .trim()
                                            .firstOrNull()
                                            ?.uppercase() ?: "?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MoonlyMauve
                                    )
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {

                                // Sapaan dengan font elegan
                                Text(
                                    text = "Halo, ${state.name}!",
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 23.sp,
                                    letterSpacing = 0.3.sp,
                                    color = MoonlyMauve
                                )

                                Text(
                                    text = "Senang melihatmu kembali.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlyMuted
                                )
                            }
                        }

                        // ==================================
                        // JUDUL DATA PRIBADI
                        // ==================================

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "✿",
                                color = MoonlyMauve,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Data Pribadi",
                                style = MaterialTheme.typography.titleMedium,
                                color = MoonlyMauve
                            )
                        }

                        // ==================================
                        // CARD DATA PRIBADI
                        // ==================================

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MoonlyWhite
                            ),
                            border = BorderStroke(
                                1.dp,
                                MoonlyBorder
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 1.dp
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {

                                ProfileInfoItem(
                                    label = "Nama lengkap",
                                    value = state.name
                                )

                                HorizontalDivider(
                                    color = MoonlyBorder
                                )

                                ProfileInfoItem(
                                    label = "Alamat email",
                                    value = state.email
                                )

                                HorizontalDivider(
                                    color = MoonlyBorder
                                )

                                ProfileInfoItem(
                                    label = "Tanggal lahir",
                                    value = state.birthDate
                                )

                                HorizontalDivider(
                                    color = MoonlyBorder
                                )

                                ProfileInfoItem(
                                    label = "Rata-rata panjang siklus",
                                    value = "${state.avgCycle} hari"
                                )

                                HorizontalDivider(
                                    color = MoonlyBorder
                                )

                                ProfileInfoItem(
                                    label = "Rata-rata durasi haid",
                                    value = "${state.avgPeriod} hari"
                                )
                            }
                        }

                        // ==================================
                        // TOMBOL EDIT PROFIL
                        // ==================================

                        Button(
                            onClick = {
                                isEditing = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlyMauve
                            )
                        ) {
                            Text(
                                text = "Edit Profil",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(
                            Modifier.height(4.dp)
                        )

                        // ==================================
                        // PENGATURAN LAINNYA
                        // ==================================

                        Text(
                            text = "Pengaturan lainnya",
                            style = MaterialTheme.typography.titleSmall,
                            color = MoonlyMauve
                        )

                        ProfileMenuItem(
                            title = "Kelola Gejala Kustom",
                            subtitle = "Atur gejala yang ingin dicatat",
                            symbol = "✿",
                            onClick = onOpenSymptoms
                        )

                        ProfileMenuItem(
                            title = "Ekspor Laporan",
                            subtitle = "Simpan data siklus dan log ke CSV",
                            symbol = "↗",
                            onClick = onOpenExport
                        )

                        Spacer(
                            Modifier.height(4.dp)
                        )

                        // ==================================
                        // LOGOUT
                        // ==================================

                        TextButton(
                            onClick = {
                                confirmLogout = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Keluar dari akun",
                                color = MoonlyRose,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                    } else {

                        // ==================================
                        // HEADER EDIT PROFIL
                        // ==================================

                        Text(
                            text = "Edit Profil",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MoonlyMauve
                        )

                        Text(
                            text = "Perbarui informasi pribadimu di sini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoonlyMuted
                        )

                        Spacer(
                            Modifier.height(4.dp)
                        )

                        // ==================================
                        // FORM DATA PRIBADI
                        // ==================================

                        Text(
                            text = "Data Pribadi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MoonlyMauve
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MoonlyWhite
                            ),
                            border = BorderStroke(
                                1.dp,
                                MoonlyBorder
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                MoonlyTextField(
                                    value = state.name,
                                    onValueChange = viewModel::onNameChange,
                                    label = "Nama",
                                    error = state.nameError,
                                    enabled = !state.isSaving
                                )

                                MoonlyTextField(
                                    value = state.email,
                                    onValueChange = viewModel::onEmailChange,
                                    label = "Email",
                                    error = state.emailError,
                                    keyboardType = KeyboardType.Email,
                                    enabled = !state.isSaving
                                )

                                DateField(
                                    value = state.birthDate,
                                    label = "Tanggal lahir",
                                    error = state.birthDateError,
                                    enabled = false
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
                            }
                        }

                        // ==================================
                        // TOMBOL SIMPAN
                        // ==================================

                        PrimaryButton(
                            text = "Simpan perubahan",
                            isLoading = state.isSaving,
                            onClick = {
                                viewModel.save()
                            }
                        )

                        // ==================================
                        // TOMBOL BATAL
                        // ==================================

                        OutlinedButton(
                            onClick = {
                                isEditing = false
                                viewModel.load()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            border = BorderStroke(
                                1.dp,
                                MoonlyMauve
                            ),
                            enabled = !state.isSaving
                        ) {
                            Text(
                                text = "Batal",
                                color = MoonlyMauve
                            )
                        }

                        Spacer(
                            Modifier.height(8.dp)
                        )

                        // ==================================
                        // GANTI PASSWORD
                        // ==================================

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MoonlyWhite
                            ),
                            border = BorderStroke(
                                1.dp,
                                MoonlyBorder
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                Text(
                                    text = "Ganti Password",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MoonlyMauve
                                )

                                Text(
                                    text = "Gunakan password baru yang aman.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlyMuted
                                )

                                PasswordField(
                                    value = password.oldPassword,
                                    onValueChange = viewModel::onOldPasswordChange,
                                    label = "Password lama",
                                    error = password.oldError,
                                    enabled = !password.isSaving
                                )

                                PasswordField(
                                    value = password.newPassword,
                                    onValueChange = viewModel::onNewPasswordChange,
                                    label = "Password baru (minimal 8 karakter)",
                                    error = password.newError,
                                    enabled = !password.isSaving
                                )

                                PrimaryButton(
                                    text = "Ganti password",
                                    isLoading = password.isSaving,
                                    onClick = {
                                        viewModel.changePassword()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ==================================
    // DIALOG KONFIRMASI LOGOUT
    // ==================================

    if (confirmLogout) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Kamu perlu masuk lagi untuk memakai Moonly.",
            confirmText = "Keluar",
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
            },
            onDismiss = {
                confirmLogout = false
            }
        )
    }
}


// ==========================================
// KOMPONEN INFORMASI PROFIL
// ==========================================

@Composable
private fun ProfileInfoItem(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MoonlyMuted
        )

        Text(
            text = value.ifBlank {
                "-"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MoonlyDark
        )
    }
}


// ==========================================
// KOMPONEN MENU PROFIL
// ==========================================

@Composable
private fun ProfileMenuItem(
    title: String,
    subtitle: String,
    symbol: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MoonlyWhite
        ),
        border = BorderStroke(
            1.dp,
            MoonlyBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(14.dp),
                color = MoonlyPink
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        color = MoonlyMauve,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MoonlyDark
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonlyMuted
                )
            }

            Text(
                text = "›",
                color = MoonlyMauve,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}
