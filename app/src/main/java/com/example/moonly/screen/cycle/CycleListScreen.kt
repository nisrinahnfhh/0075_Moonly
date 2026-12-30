
package com.example.moonly.screen.cycle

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.moonly.model.Cycle
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.DropdownField
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.util.MONTH_NAMES
import com.example.moonly.util.formatDisplay
import com.example.moonly.util.todayString
import com.example.moonly.viewmodel.CycleViewModel

private val DarkPlum = Color(0xFF5A2A54)
private val SoftPink = Color(0xFFF6E3EE)
private val LightPink = Color(0xFFFBF7FA)
private val MutedBerry = Color(0xFFB85C75)
private val SoftGray = Color(0xFF817681)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val container =
        (LocalContext.current.applicationContext as MoonlyApp).container

    val viewModel: CycleViewModel =
        viewModel(factory = CycleViewModel.factory(container))

    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    var pendingDelete by remember {
        mutableStateOf<Cycle?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect {
            snackbar.showSnackbar(it)
        }
    }

    val thisYear = todayString().take(4).toInt()
    val years = (thisYear downTo thisYear - 5).toList()

    Scaffold(
        containerColor = LightPink,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Riwayat Siklus",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 25.sp,
                        color = DarkPlum
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightPink
                )
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                shape = RoundedCornerShape(20.dp),
                containerColor = DarkPlum,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah siklus",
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

            // FILTER BULAN DAN TAHUN
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Cari riwayat siklus",
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 17.sp,
                        color = DarkPlum
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DropdownField(
                            label = "Bulan",
                            value = state.filterMonth?.let {
                                MONTH_NAMES[it - 1]
                            } ?: "",
                            options = MONTH_NAMES,
                            onSelected = {
                                viewModel.setMonth(it + 1)
                            },
                            modifier = Modifier.weight(1f)
                        )

                        DropdownField(
                            label = "Tahun",
                            value = state.filterYear?.toString() ?: "",
                            options = years.map { it.toString() },
                            onSelected = {
                                viewModel.setYear(years[it])
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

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
                            colors = androidx.compose.material3.ButtonDefaults
                                .outlinedButtonColors(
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
                            colors = androidx.compose.material3.ButtonDefaults
                                .outlinedButtonColors(
                                    contentColor = DarkPlum
                                )
                        ) {
                            Text("Reset")
                        }
                    }

                    state.filterError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // DAFTAR RIWAYAT SIKLUS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    )
            ) {
                Text(
                    text = "Catatan siklusmu",
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp,
                    color = DarkPlum
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Pantau riwayat menstruasimu di sini.",
                    fontSize = 12.sp,
                    color = SoftGray
                )
            }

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

                    state.cycles.isEmpty() -> EmptyState(
                        title = if (state.isFiltered) {
                            "Data tidak ditemukan"
                        } else {
                            "Belum ada data siklus"
                        },
                        message = if (state.isFiltered) {
                            "Tidak ada siklus pada bulan dan tahun yang dipilih."
                        } else {
                            "Ketuk tombol + untuk mencatat siklus pertamamu."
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
                            state.cycles,
                            key = { it.id }
                        ) { cycle ->

                            CycleItem(
                                cycle = cycle,
                                onEdit = {
                                    onEdit(cycle.id)
                                },
                                onDelete = {
                                    pendingDelete = cycle
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // DIALOG KONFIRMASI HAPUS
    pendingDelete?.let { cycle ->
        ConfirmDialog(
            title = "Hapus siklus?",
            message = "Siklus ${formatDisplay(cycle.startDate)} - ${formatDisplay(cycle.endDate)} akan dihapus.",
            onConfirm = {
                viewModel.delete(cycle.id)
                pendingDelete = null
            },
            onDismiss = {
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun CycleItem(
    cycle: Cycle,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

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

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = "${formatDisplay(cycle.startDate)} - ${formatDisplay(cycle.endDate)}",
                        fontFamily = FontFamily.Serif,
                        fontSize = 16.sp,
                        color = DarkPlum
                    )

                    cycle.periodDuration?.let {
                        Text(
                            text = "Durasi haid: $it hari",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGray
                        )
                    }

                    cycle.cycleLength?.let {
                        Text(
                            text = "Panjang siklus: $it hari",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGray
                        )
                    }

                    if (!cycle.flowIntensity.isNullOrBlank()) {
                        Text(
                            text = "Aliran: ${cycle.flowIntensity}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGray
                        )
                    }

                    if (!cycle.notes.isNullOrBlank()) {
                        Text(
                            text = cycle.notes,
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
                            contentDescription = "Ubah siklus",
                            tint = DarkPlum
                        )
                    }

                    IconButton(
                        onClick = onDelete
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Hapus siklus",
                            tint = MutedBerry
                        )
                    }
                }
            }
        }
    }
}
