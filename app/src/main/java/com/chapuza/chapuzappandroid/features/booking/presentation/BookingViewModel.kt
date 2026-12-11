package com.chapuza.chapuzappandroid.features.booking.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.chapuza.chapuzappandroid.core.navigation.Routes
import com.chapuza.chapuzappandroid.features.appointments.data.ICitasRepository
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ServicioReservaDto
import com.chapuza.chapuzappandroid.features.appointments.presentation.citasErrorMessage
import com.chapuza.chapuzappandroid.features.appointments.presentation.toLocalText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

data class BookingSlot(
    val inicio: String,
    val label: String,
)

data class BookingConfirmation(
    val professionalName: String,
    val service: String,
    val price: Int,
    val dateTime: String,
    val address: String,
)

data class BookingUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val profesional: ProfesionalReservaDto? = null,
    val selectedServicio: ServicioReservaDto? = null,
    val monthLabel: String = "",
    val days: List<BookingDay> = emptyList(),
    val selectedDay: Int? = null,
    val slots: List<BookingSlot> = emptyList(),
    val isLoadingSlots: Boolean = false,
    val slotsError: String? = null,
    val selectedSlot: BookingSlot? = null,
    val isBooking: Boolean = false,
    val confirmation: BookingConfirmation? = null,
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ICitasRepository,
) : ViewModel() {

    private val professionalId: Int? =
        savedStateHandle.toRoute<Routes.BookingRoute>().professionalId.toIntOrNull()

    private val locale = Locale.forLanguageTag("es-ES")
    private val dates: List<LocalDate> = (0L..6L).map { LocalDate.now().plusDays(it) }
    private var selectedDate: LocalDate? = null
    private var slotsJob: Job? = null

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadProfessional()
    }

    fun loadProfessional() {
        val id = professionalId
        if (id == null) {
            _uiState.update { it.copy(isLoading = false, loadError = "Profesional no válido") }
            return
        }
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            repository.getProfesional(id)
                .onSuccess { pro ->
                    if (pro.servicios.isEmpty()) {
                        _uiState.update {
                            it.copy(isLoading = false, loadError = "Este profesional todavía no tiene servicios")
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                profesional = pro,
                                selectedServicio = pro.servicios.first(),
                                monthLabel = monthLabel(),
                                days = dates.map { date -> date.toBookingDay() },
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, loadError = citasErrorMessage(e)) }
                }
        }
    }

    fun onServicioSelect(servicio: ServicioReservaDto) {
        _uiState.update { it.copy(selectedServicio = servicio) }
    }

    fun onDaySelect(dayNumber: Int) {
        val date = dates.firstOrNull { it.dayOfMonth == dayNumber } ?: return
        selectedDate = date
        _uiState.update {
            it.copy(
                selectedDay = dayNumber,
                selectedSlot = null,
                slots = emptyList(),
                slotsError = null,
            )
        }
        loadSlots(date)
    }

    fun onSlotSelect(slot: BookingSlot) {
        _uiState.update { it.copy(selectedSlot = slot) }
    }

    fun retrySlots() {
        selectedDate?.let { loadSlots(it) }
    }

    private fun loadSlots(date: LocalDate) {
        val id = professionalId ?: return
        slotsJob?.cancel()
        _uiState.update { it.copy(isLoadingSlots = true, slotsError = null) }
        slotsJob = viewModelScope.launch {
            val result = repository.getDisponibilidad(id, date.toString()) // AAAA-MM-DD
            ensureActive() // si el usuario cambió de día, se descarta esta respuesta
            result
                .onSuccess { disponibilidad ->
                    val slots = disponibilidad.franjas
                        .sortedBy { it.inicio }
                        .map { BookingSlot(inicio = it.inicio, label = it.inicio.toLocalHour()) }
                    _uiState.update { it.copy(isLoadingSlots = false, slots = slots) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingSlots = false, slotsError = citasErrorMessage(e)) }
                }
        }
    }

    fun confirmBooking() {
        val state = _uiState.value
        val pro = state.profesional ?: return
        val servicio = state.selectedServicio ?: return
        val slot = state.selectedSlot ?: return
        if (state.isBooking) return

        _uiState.update { it.copy(isBooking = true) }
        viewModelScope.launch {
            repository.reservar(pro.idProfesional, servicio.idServicio, slot.inicio)
                .onSuccess { cita ->
                    _uiState.update {
                        it.copy(
                            isBooking = false,
                            confirmation = BookingConfirmation(
                                professionalName = pro.nombre,
                                service = servicio.nombre,
                                price = servicio.precio.roundToInt(),
                                dateTime = Instant.parse(cita.inicio).toLocalText(),
                                address = pro.direccion ?: "Dirección a acordar con el profesional",
                            ),
                        )
                    }
                }
                .onFailure { e ->
                    _message.value = citasErrorMessage(e)
                    _uiState.update { it.copy(isBooking = false, selectedSlot = null) }
                    selectedDate?.let { loadSlots(it) }
                }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    private fun monthLabel(): String {
        val first = dates.first()
        val month = first.month.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase() }
        return "$month ${first.year}"
    }

    private fun LocalDate.toBookingDay(): BookingDay = BookingDay(
        dayName = dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
            .replace(".", "")
            .replaceFirstChar { it.uppercase() },
        dayNumber = dayOfMonth,
        isAvailable = true,
    )

    private fun String.toLocalHour(): String =
        Instant.parse(this).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
}

