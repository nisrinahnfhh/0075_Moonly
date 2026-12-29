package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.model.Reminder
import com.example.moonly.model.ReminderRequest
import com.example.moonly.repository.CycleRepository
import com.example.moonly.repository.ProfileRepository
import com.example.moonly.repository.ReminderRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.PredictionCalculator
import com.example.moonly.util.addDays
import com.example.moonly.util.isValidDate
import com.example.moonly.util.isValidTime
import com.example.moonly.util.isoToLocalDate
import com.example.moonly.util.isoToLocalTime
import com.example.moonly.util.toIsoWithOffset
import com.example.moonly.util.todayString
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReminderListState(
    val isLoading: Boolean = true,
    val reminders: List<Reminder> = emptyList(),
    val error: String? = null
)

data class ReminderEditState(
    val id: Int,
    val title: String,
    val type: String,
    val date: String,
    val time: String,
    val isActive: Boolean,
    val titleError: String? = null,
    val typeError: String? = null,
    val dateError: String? = null,
    val timeError: String? = null,
    val isSaving: Boolean = false
)

class ReminderViewModel(
    private val repository: ReminderRepository,
    private val cycleRepository: CycleRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReminderListState())
    val uiState: StateFlow<ReminderListState> = _uiState.asStateFlow()

    private val _edit = MutableStateFlow<ReminderEditState?>(null)
    val edit: StateFlow<ReminderEditState?> = _edit.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // REQ-REM-01 dan REQ-REM-02
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getReminders()) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, reminders = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    // Tanggal pengingat haid dan masa subur diatur sehari sebelum prediksi.
    // Jam dan status aktif tidak diubah.
    fun syncWithPrediction() {
        viewModelScope.launch {
            val cycles = cycleRepository.getCycles()
            if (cycles is ApiResult.Error) {
                _events.emit(cycles.message)
                return@launch
            }
            val profileAvg = (profileRepository.getProfile() as? ApiResult.Success)
                ?.data?.avgCycleLength
            val prediction = (cycles as? ApiResult.Success)
                ?.let { PredictionCalculator.calculate(it.data, profileAvg) }
            if (prediction == null) {
                _events.emit("Catat siklus dulu agar bisa dihitung")
                return@launch
            }

            // Kalau tanggalnya sudah lewat, pakai siklus berikutnya
            fun upcoming(target: String): String {
                var date = addDays(target, -1)
                while (date < todayString()) date = addDays(date, prediction.avgCycleLength)
                return date
            }

            var failed: String? = null
            for (reminder in _uiState.value.reminders) {
                val date = when (reminder.type) {
                    "haid" -> upcoming(prediction.nextPeriod)
                    "masa_subur" -> upcoming(prediction.fertileStart)
                    else -> continue
                }
                val request = ReminderRequest(
                    title = reminder.title,
                    type = reminder.type,
                    remindAt = toIsoWithOffset(date, isoToLocalTime(reminder.remindAt)),
                    isActive = reminder.isActive
                )
                val result = repository.update(reminder.id, request)
                if (result is ApiResult.Error) failed = result.message
            }
            _events.emit(failed ?: "Pengingat sudah disamakan dengan prediksi")
            load()
        }
    }

    fun openEdit(reminder: Reminder) {
        _edit.value = ReminderEditState(
            id = reminder.id,
            title = reminder.title,
            type = reminder.type,
            date = isoToLocalDate(reminder.remindAt),
            time = isoToLocalTime(reminder.remindAt),
            isActive = reminder.isActive
        )
    }

    fun dismissEdit() {
        _edit.value = null
    }

    fun onTitleChange(v: String) = _edit.update { it?.copy(title = v, titleError = null) }
    fun onTypeChange(v: String) = _edit.update { it?.copy(type = v, typeError = null) }
    fun onDateChange(v: String) = _edit.update { it?.copy(date = v, dateError = null) }
    fun onTimeChange(v: String) = _edit.update { it?.copy(time = v, timeError = null) }
    fun onActiveChange(v: Boolean) = _edit.update { it?.copy(isActive = v) }

    // REQ-REM-03 dan REQ-REM-04 (ubah pengingat dengan validasi)
    fun save() {
        val e = _edit.value ?: return
        val title = e.title.trim()
        val type = e.type.trim()

        val titleError = when {
            title.isEmpty() -> "Judul wajib diisi"
            title.length > 100 -> "Judul maksimal 100 karakter"
            else -> null
        }
        val typeError = when {
            type.isEmpty() -> "Jenis wajib diisi"
            type.length > 30 -> "Jenis maksimal 30 karakter"
            else -> null
        }
        val dateError = when {
            e.date.isBlank() -> "Tanggal wajib diisi"
            !isValidDate(e.date) -> "Tanggal tidak valid"
            else -> null
        }
        val timeError = when {
            e.time.isBlank() -> "Jam wajib diisi"
            !isValidTime(e.time) -> "Jam tidak valid (format HH:mm)"
            else -> null
        }

        if (titleError != null || typeError != null || dateError != null || timeError != null) {
            _edit.update {
                it?.copy(
                    titleError = titleError,
                    typeError = typeError,
                    dateError = dateError,
                    timeError = timeError
                )
            }
            return
        }

        viewModelScope.launch {
            _edit.update { it?.copy(isSaving = true) }
            val request = ReminderRequest(title, type, toIsoWithOffset(e.date, e.time), e.isActive)
            when (val result = repository.update(e.id, request)) {
                is ApiResult.Success -> {
                    _edit.value = null
                    _events.emit("Pengingat berhasil diubah")
                    load()
                }
                is ApiResult.Error -> {
                    _edit.update { it?.copy(isSaving = false) }
                    _events.emit(result.message)
                }
            }
        }
    }

    // Aktifkan atau nonaktifkan langsung dari daftar
    fun toggleActive(reminder: Reminder) {
        viewModelScope.launch {
            val request = ReminderRequest(
                title = reminder.title,
                type = reminder.type,
                remindAt = reminder.remindAt,
                isActive = !reminder.isActive
            )
            when (val result = repository.update(reminder.id, request)) {
                is ApiResult.Success -> load()
                is ApiResult.Error -> _events.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                ReminderViewModel(
                    ReminderRepository(container.api),
                    CycleRepository(container.api),
                    ProfileRepository(container.api)
                )
            }
        }
    }
}