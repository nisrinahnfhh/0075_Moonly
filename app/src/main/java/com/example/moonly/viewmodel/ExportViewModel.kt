
package com.example.moonly.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.local.TokenStore
import com.example.moonly.repository.CycleRepository
import com.example.moonly.repository.LogRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.CsvExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportFile(
    val name: String,
    val path: String,
    val modifiedText: String,
    val sizeText: String
)

data class ExportState(
    val files: List<ExportFile> = emptyList(),
    val query: String = "",
    val isFiltered: Boolean = false,
    val isExporting: Boolean = false,
    val viewerName: String? = null,
    val viewerText: String? = null
)

class ExportViewModel(
    private val appContext: Context,
    private val cycleRepository: CycleRepository,
    private val logRepository: LogRepository,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportState())
    val uiState: StateFlow<ExportState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun load() {
        viewModelScope.launch {
            refreshFiles()
        }
    }

    private suspend fun refreshFiles() {
        val email = tokenStore.userEmail.first()

        if (email.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    files = emptyList(),
                    viewerName = null,
                    viewerText = null
                )
            }
            return
        }

        val query = _uiState.value.query

        val formatter = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.US
        )

        val list = withContext(Dispatchers.IO) {
            CsvExporter.listFiles(appContext, email, query).map { f ->
                ExportFile(
                    name = f.name,
                    path = f.absolutePath,
                    modifiedText = formatter.format(Date(f.lastModified())),
                    sizeText = String.format(
                        Locale.US,
                        "%.1f KB",
                        f.length() / 1024.0
                    )
                )
            }
        }

        _uiState.update {
            it.copy(
                files = list,
                isFiltered = query.isNotBlank()
            )
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update {
            it.copy(query = query)
        }
    }

    fun search() = load()

    fun resetSearch() {
        _uiState.update {
            it.copy(query = "")
        }
        load()
    }

    // Ekspor hanya untuk akun yang sedang login.
    fun export() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isExporting = true)
            }

            try {
                val email = tokenStore.userEmail.first()

                if (email.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(isExporting = false)
                    }
                    _events.emit("Silakan login terlebih dahulu")
                    return@launch
                }

                val cycles = cycleRepository.getCycles()
                val logs = logRepository.getLogs()

                if (cycles is ApiResult.Success && logs is ApiResult.Success) {
                    val file = withContext(Dispatchers.IO) {
                        CsvExporter.export(
                            appContext,
                            email,
                            cycles.data,
                            logs.data
                        )
                    }

                    _uiState.update {
                        it.copy(isExporting = false)
                    }

                    _events.emit("Ekspor berhasil: ${file.name}")
                    refreshFiles()

                } else {
                    val message = (cycles as? ApiResult.Error)?.message
                        ?: (logs as? ApiResult.Error)?.message
                        ?: "Ekspor gagal"

                    _uiState.update {
                        it.copy(isExporting = false)
                    }

                    _events.emit("Ekspor gagal: $message")
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isExporting = false)
                }

                _events.emit(
                    "Ekspor gagal: ${e.message ?: "kesalahan penyimpanan"}"
                )
            }
        }
    }

    // Membaca isi file CSV.
    fun openFile(file: ExportFile) {
        viewModelScope.launch {
            try {
                val email = tokenStore.userEmail.first()

                if (email.isNullOrBlank()) {
                    _events.emit("Silakan login terlebih dahulu")
                    return@launch
                }

                val allowedFiles = withContext(Dispatchers.IO) {
                    CsvExporter.listFiles(appContext, email)
                }

                val selectedFile = allowedFiles.firstOrNull {
                    it.absolutePath == file.path
                }

                if (selectedFile == null) {
                    _events.emit("Berkas tidak tersedia untuk akun ini")
                    return@launch
                }

                val text = withContext(Dispatchers.IO) {
                    CsvExporter.readText(selectedFile)
                }

                _uiState.update {
                    it.copy(
                        viewerName = selectedFile.name,
                        viewerText = text
                    )
                }

            } catch (e: Exception) {
                _events.emit("Berkas tidak dapat dibaca")
            }
        }
    }

    fun closeViewer() {
        _uiState.update {
            it.copy(
                viewerName = null,
                viewerText = null
            )
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            context: Context
        ) = viewModelFactory {
            initializer {
                ExportViewModel(
                    context.applicationContext,
                    CycleRepository(container.api),
                    LogRepository(container.api),
                    container.tokenStore
                )
            }
        }
    }
}
