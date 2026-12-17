package com.chapuza.chapuzappandroid.features.booking.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.chapuza.chapuzappandroid.core.navigation.Routes
import com.chapuza.chapuzappandroid.features.booking.data.IBookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class BookingUiState {
    object Loading : BookingUiState()

    data class Error(val message: String) : BookingUiState()

    data class Success(
        val professional: BookingProfessional,
        val selectedService: BookingService,
        val monthLabel: String,
        val days: List<BookingDay>,
        val selectedDay: Int? = null,
        val slots: BookingSlotsState = BookingSlotsState.NoDaySelected,
        val selectedSlot: BookingSlot? = null,
        val booking: BookingStatus = BookingStatus.Idle,
    ) : BookingUiState()
}

sealed class BookingSlotsState {
    object NoDaySelected : BookingSlotsState()
    object Loading : BookingSlotsState()
    data class Error(val message: String) : BookingSlotsState()
    data class Loaded(val slots: List<BookingSlot>) : BookingSlotsState()
}

sealed class BookingStatus {
    object Idle : BookingStatus()
    object Booking : BookingStatus()
    data class Confirmed(val confirmation: BookingConfirmation) : BookingStatus()
}

@HiltViewModel
class BookingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: IBookingRepository,
) : ViewModel() {

    private val professionalId: Int? =
        savedStateHandle.toRoute<Routes.BookingRoute>().professionalId.toIntOrNull()

    private val dates: List<LocalDate> = (0L..6L).map { LocalDate.now().plusDays(it) }
    private var selectedDate: LocalDate? = null
    private var slotsJob: Job? = null

    private val _uiState = MutableStateFlow<BookingUiState>(BookingUiState.Loading)
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadProfessional()
    }

    fun loadProfessional() {
        val id = professionalId
        if (id == null) {
            _uiState.value = BookingUiState.Error("Profesional no válido")
            return
        }
        _uiState.value = BookingUiState.Loading
        viewModelScope.launch {
            repository.getProfesional(id)
                .onSuccess { dto ->
                    val professional = dto.toBookingProfessional()
                    val firstService = professional.services.firstOrNull()
                    _uiState.value = if (firstService == null) {
                        BookingUiState.Error("Este profesional todavía no tiene servicios")
                    } else {
                        BookingUiState.Success(
                            professional = professional,
                            selectedService = firstService,
                            monthLabel = dates.first().toMonthLabel(),
                            days = dates.map { it.toBookingDay() },
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.value = BookingUiState.Error(bookingErrorMessage(e))
                }
        }
    }

    fun onServiceSelect(service: BookingService) {
        updateSuccess { it.copy(selectedService = service) }
    }

    fun onDaySelect(dayNumber: Int) {
        val date = dates.firstOrNull { it.dayOfMonth == dayNumber } ?: return
        selectedDate = date
        updateSuccess { it.copy(selectedDay = dayNumber, selectedSlot = null) }
        loadSlots(date)
    }

    fun onSlotSelect(slot: BookingSlot) {
        updateSuccess { it.copy(selectedSlot = slot) }
    }

    fun retrySlots() {
        selectedDate?.let { loadSlots(it) }
    }

    private fun loadSlots(date: LocalDate) {
        val id = professionalId ?: return
        slotsJob?.cancel()
        updateSuccess { it.copy(slots = BookingSlotsState.Loading) }
        slotsJob = viewModelScope.launch {
            val result = repository.getDisponibilidad(id, date.toString()) // AAAA-MM-DD
            ensureActive() // si el usuario cambió de día, se descarta esta respuesta
            result
                .onSuccess { disponibilidad ->
                    val slots = disponibilidad.franjas
                        .sortedBy { it.inicio }
                        .map { it.toBookingSlot() }
                    updateSuccess { it.copy(slots = BookingSlotsState.Loaded(slots)) }
                }
                .onFailure { e ->
                    updateSuccess { it.copy(slots = BookingSlotsState.Error(bookingErrorMessage(e))) }
                }
        }
    }

    fun confirmBooking() {
        val state = _uiState.value as? BookingUiState.Success ?: return
        val slot = state.selectedSlot ?: return
        if (state.booking != BookingStatus.Idle) return

        updateSuccess { it.copy(booking = BookingStatus.Booking) }
        viewModelScope.launch {
            repository.reservar(state.professional.id, state.selectedService.id, slot.start)
                .onSuccess { cita ->
                    val confirmation = cita.toBookingConfirmation(state.professional, state.selectedService)
                    updateSuccess { it.copy(booking = BookingStatus.Confirmed(confirmation)) }
                }
                .onFailure { e ->
                    _message.value = bookingErrorMessage(e)
                    updateSuccess { it.copy(booking = BookingStatus.Idle, selectedSlot = null) }
                    selectedDate?.let { loadSlots(it) }
                }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    // Solo cambia el estado si estamos en Success; en cualquier otro estado no hace nada.
    private inline fun updateSuccess(transform: (BookingUiState.Success) -> BookingUiState.Success) {
        _uiState.update { state ->
            if (state is BookingUiState.Success) transform(state) else state
        }
    }
}