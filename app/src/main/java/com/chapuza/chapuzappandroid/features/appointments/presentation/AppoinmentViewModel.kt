package com.chapuza.chapuzappandroid.features.appointments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.appointments.data.ICitasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AppointmentsUiState {
    object Loading : AppointmentsUiState()
    data class Success(val appointments: List<Appointment>) : AppointmentsUiState()
    data class Error(val message: String) : AppointmentsUiState()
}

@HiltViewModel
class AppointmentsViewModel @Inject constructor(
    private val repository: ICitasRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppointmentsUiState>(AppointmentsUiState.Loading)
    val uiState: StateFlow<AppointmentsUiState> = _uiState.asStateFlow()

    // Cita pendiente de confirmar su cancelación (null = no hay diálogo)
    private val _appointmentToCancel = MutableStateFlow<Appointment?>(null)
    val appointmentToCancel: StateFlow<Appointment?> = _appointmentToCancel.asStateFlow()

    // Mensaje de error puntual (por ejemplo, al fallar una cancelación)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var isCancelling = false

    init {
        loadAppointments()
    }

    fun loadAppointments() {
        _uiState.value = AppointmentsUiState.Loading
        viewModelScope.launch { fetchAppointments() }
    }

    private suspend fun fetchAppointments() {
        repository.getMisCitas()
            .onSuccess { citas ->
                // Las fechas ISO en UTC se ordenan bien como texto
                val appointments = citas.sortedBy { it.inicio }.map { it.toAppointment() }
                val (upcoming, past) = appointments.partition { it.isUpcoming }
                // Próximas: la más cercana primero. Historial: la más reciente primero.
                _uiState.value = AppointmentsUiState.Success(upcoming + past.reversed())
            }
            .onFailure { e ->
                _uiState.value = AppointmentsUiState.Error(citasErrorMessage(e))
            }
    }

    fun onCancelClick(appointment: Appointment) {
        _appointmentToCancel.value = appointment
    }

    fun onCancelDismiss() {
        _appointmentToCancel.value = null
    }

    fun confirmCancel() {
        val appointment = _appointmentToCancel.value ?: return
        if (isCancelling) return
        isCancelling = true
        viewModelScope.launch {
            repository.cancelar(appointment.id)
                .onSuccess { fetchAppointments() }
                .onFailure { e -> _message.value = citasErrorMessage(e) }
            _appointmentToCancel.value = null
            isCancelling = false
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}