
package com.example.moonly.screen.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.ExportFile
import com.example.moonly.viewmodel.ExportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(onBack: () -> Unit) {

    val context = LocalContext.current

    val container = (context.applicationContext as MoonlyApp).container

    // Mengambil email akun yang sedang login.
    val email by container.tokenStore.userEmail.collectAsState(
        initial = null
    )

    // ViewModel dipisahkan berdasarkan akun.
    val viewModel: ExportViewModel = viewModel(
        key = "ExportViewModel_${email ?: "no_account"}",
        factory = ExportViewModel.factory(container, context)
    )

    val state by viewModel.uiState.collectAsState()

    val snackbar = remember {
        SnackbarHostState()
    }

    // Memuat ulang daftar file setiap akun berubah.
    LaunchedEffect(email) {
        viewModel.load()
    }

    // Menampilkan pesan dari ViewModel.
    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbar.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Ekspor Laporan")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbar)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                PrimaryButton(
                    text = "Ekspor data siklus dan log ke CSV",
                    isLoading = state.isExporting,
                    onClick = {
                        viewModel.export()
                    }
                )

                MoonlyTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    label = "Cari nama berkas"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = {
                            viewModel.search()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cari")
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.resetSearch()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset")
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {

                if (state.files.isEmpty()) {

                    EmptyState(
                        title = if (state.isFiltered) {
                            "Data tidak ditemukan"
                        } else {
                            "Belum ada berkas ekspor"
                        },
                        message = if (state.isFiltered) {
                            "Tidak ada berkas dengan nama tersebut."
                        } else {
                            "Ketuk tombol ekspor untuk membuat berkas CSV pertamamu."
                        }
                    )

                } else {

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        items(
                            state.files,
                            key = { it.path }
                        ) { file ->

                            FileItem(
                                file = file,
                                onClick = {
                                    viewModel.openFile(file)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog preview isi file CSV.
    val viewerText = state.viewerText

    if (viewerText != null) {

        AlertDialog(
            onDismissRequest = {
                viewModel.closeViewer()
            },
            title = {
                Text(
                    text = state.viewerName ?: "Preview Laporan"
                )
            },
            text = {
                CsvPreviewContent(
                    csvText = viewerText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.closeViewer()
                    }
                ) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun FileItem(
    file: ExportFile,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = file.name,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = "${file.modifiedText}  |  ${file.sizeText}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Ketuk untuk melihat preview CSV",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// =====================================================
// PREVIEW CSV
// =====================================================

@Composable
private fun CsvPreviewContent(
    csvText: String
) {

    val rows = remember(csvText) {
        parseCsvRows(csvText)
    }

    val cycleIndex = rows.indexOfFirst {
        it.firstOrNull()?.trim() == "SIKLUS"
    }

    val logIndex = rows.indexOfFirst {
        it.firstOrNull()?.trim() == "LOG HARIAN"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Preview Data Laporan",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        if (cycleIndex != -1) {

            val cycleRows = rows
                .drop(cycleIndex + 1)
                .take(
                    if (logIndex > cycleIndex) {
                        logIndex - cycleIndex - 1
                    } else {
                        rows.size - cycleIndex - 1
                    }
                )
                .filter { row ->
                    row.any { it.isNotBlank() }
                }

            CsvSection(
                title = "Data Siklus",
                rows = cycleRows
            )
        }

        if (logIndex != -1) {

            val logRows = rows
                .drop(logIndex + 1)
                .filter { row ->
                    row.any { it.isNotBlank() }
                }

            CsvSection(
                title = "Log Harian",
                rows = logRows
            )
        }

        if (cycleIndex == -1 && logIndex == -1) {

            Text(
                text = "Format CSV tidak dikenali atau belum memiliki data.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =====================================================
// BAGIAN TABEL
// =====================================================

@Composable
private fun CsvSection(
    title: String,
    rows: List<List<String>>
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        if (rows.isEmpty()) {

            Text(
                text = "Belum ada data.",
                style = MaterialTheme.typography.bodySmall
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {

                rows.forEachIndexed { index, row ->

                    Row {

                        row.forEach { cell ->

                            Box(
                                modifier = Modifier
                                    .width(145.dp)
                                    .heightIn(min = 48.dp)
                                    .border(
                                        width = 0.5.dp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    .background(
                                        if (index == 0) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .padding(8.dp)
                            ) {

                                Text(
                                    text = cell.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (index == 0) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = if (index == 0) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================
// CSV PARSER
// Mendukung koma, tanda kutip, dan baris baru di dalam
// isi kolom CSV.
// =====================================================

private fun parseCsvRows(
    csvText: String
): List<List<String>> {

    val rows = mutableListOf<List<String>>()
    val currentRow = mutableListOf<String>()
    val currentField = StringBuilder()

    val text = csvText.removePrefix("\uFEFF")

    var insideQuotes = false
    var index = 0

    while (index < text.length) {

        val char = text[index]

        when {

            char == '"' &&
                    insideQuotes &&
                    index + 1 < text.length &&
                    text[index + 1] == '"' -> {

                currentField.append('"')
                index++
            }

            char == '"' -> {
                insideQuotes = !insideQuotes
            }

            char == ',' && !insideQuotes -> {

                currentRow.add(currentField.toString())
                currentField.clear()
            }

            (char == '\n' || char == '\r') && !insideQuotes -> {

                currentRow.add(currentField.toString())

                rows.add(currentRow.toList())

                currentRow.clear()
                currentField.clear()

                if (
                    char == '\r' &&
                    index + 1 < text.length &&
                    text[index + 1] == '\n'
                ) {
                    index++
                }
            }

            else -> {
                currentField.append(char)
            }
        }

        index++
    }

    // Menyimpan data terakhir jika belum diakhiri newline.
    if (
        currentField.isNotEmpty() ||
        currentRow.isNotEmpty()
    ) {

        currentRow.add(currentField.toString())
        rows.add(currentRow.toList())
    }

    return rows
}
