
package com.example.moonly.screen.log

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.model.DailyLog
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.DropdownField
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.util.formatDisplay
import com.example.moonly.viewmodel.LogViewModel

// Warna tema Moonly
private val DarkPlum = Color(0xFF5A2A54)
private val SoftPink = Color(0xFFF6E3EE)
private val LightPink = Color(0xFFFBF7FA)
private val MutedBerry = Color(0xFFB85C75)
private val SoftGray = Color(0xFF817681)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpenSymptoms: () -> Unit
) {
    val container =
        (LocalContext.current.applicationContext as MoonlyApp).container

    val viewModel: LogViewModel =
        viewModel(factory = LogViewModel.factory(container))

    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    var pendingDelete by remember {
        mutableStateOf<DailyLog?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect {
            snackbar.showSnackbar(it)
        }
    }

    val symptomOptions = state.symptoms.map { it.name }

    val selectedSymptomName = state.filterSymptomId?.let { id ->
        state.symptoms.firstOrNull { it.id == id }?.name
    } ?: ""

    Scaffold(
        containerColor = LightPink,

        // HEADER
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Log Harian",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 25.sp,
                        color = DarkPlum
                    )
                },
                actions = {
                    TextButton(
                        onClick = onOpenSymptoms,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = DarkPlum
                        )
                    ) {
                        Text(
                            text = "Gejala",
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightPink
                )
            )
        },

        // TOMBOL TAMBAH LOG
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                shape = RoundedCornerShape(20.dp),
                containerColor = DarkPlum,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah log",
                    modifier = Modifier.size(26.dp)
                )
            }
        },

        snackbarHost = {
            SnackbarHost(snackbar)
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // FILTER LOG HARIAN
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                border = BorderStroke(
                    1.dp,
                    SoftPink
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Cari catatan harian",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 17.sp,
                        color = DarkPlum
                    )

                    // FILTER TANGGAL
                    DateField(
                        value = state.filterDate,
                        onDateSelected = viewModel::setFilterDate,
                        label = "Cari berdasarkan tanggal"
                    )

                    // TOMBOL CARI DAN RESET
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        OutlinedButton(
                            onClick = {
                                viewModel.search()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                DarkPlum.copy(alpha = 0.4f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DarkPlum
                            )
                        ) {
                            Text("Cari")
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.resetFilter()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                SoftPink
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DarkPlum
                            )
                        ) {
                            Text("Reset")
                        }
                    }

                    // FILTER GEJALA
                    DropdownField(
                        label = "Cari berdasarkan gejala",
                        value = selectedSymptomName,
                        options = symptomOptions,
                        onSelected = { index ->
                            viewModel.setFilterSymptom(
                                state.symptoms[index].id
                            )
                        }
                    )

                    state.filterError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // JUDUL DAFTAR LOG
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    )
            ) {
                Text(
                    text = "Catatan harianmu",
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp,
                    color = DarkPlum
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Ceritakan bagaimana kondisimu setiap hari.",
                    fontSize = 12.sp,
                    color = SoftGray
                )
            }

            // DAFTAR LOG
            Box(
                modifier = Modifier.weight(1f)
            ) {

                when {

                    state.isLoading -> LoadingBox()

                    state.error != null -> ErrorState(
                        message = state.error ?: "",
                        onRetry = {
                            viewModel.load()
                        }
                    )

                    state.logs.isEmpty() -> EmptyState(
                        title = if (state.isFiltered) {
                            "Data tidak ditemukan"
                        } else {
                            "Belum ada log"
                        },
                        message = if (state.isFiltered) {
                            "Tidak ada log yang sesuai dengan kriteria."
                        } else {
                            "Ketuk tombol + untuk mengisi log harian pertamamu."
                        }
                    )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            state.logs,
                            key = { it.id }
                        ) { log ->

                            LogItem(
                                log = log,
                                onEdit = {
                                    onEdit(log.id)
                                },
                                onDelete = {
                                    pendingDelete = log
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // DIALOG KONFIRMASI HAPUS
    pendingDelete?.let { log ->

        ConfirmDialog(
            title = "Hapus log?",
            message = "Log tanggal ${formatDisplay(log.logDate)} akan dihapus beserta relasi gejalanya.",
            onConfirm = {
                viewModel.delete(log.id)
                pendingDelete = null
            },
            onDismiss = {
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun LogItem(
    log: DailyLog,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    // RINGKASAN MOOD DAN NYERI
    val summary = buildList {

        log.mood?.takeIf {
            it.isNotBlank()
        }?.let {
            add("Mood: $it")
        }

        log.painLevel?.let {
            add("Nyeri: $it/10")
        }

        if (log.cramp == true) {
            add("Kram")
        }

    }.joinToString("  |  ")

    val symptoms = log.symptoms
        ?.joinToString(", ") { it.name }
        .orEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            SoftPink
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(
                start = 16.dp,
                top = 14.dp,
                bottom = 14.dp,
                end = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                // TANGGAL LOG
                Text(
                    text = formatDisplay(log.logDate),
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    color = DarkPlum
                )

                // MOOD DAN NYERI
                if (summary.isNotBlank()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGray
                    )
                }

                // GEJALA
                if (symptoms.isNotBlank()) {
                    Text(
                        text = "Gejala: $symptoms",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGray
                    )
                }

                // CATATAN TAMBAHAN
                if (!log.notes.isNullOrBlank()) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGray
                    )
                }
            }

            // TOMBOL EDIT DAN HAPUS
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onEdit
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Ubah log",
                        tint = DarkPlum
                    )
                }

                IconButton(
                    onClick = onDelete
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Hapus log",
                        tint = MutedBerry
                    )
                }
            }
        }
    }
}
