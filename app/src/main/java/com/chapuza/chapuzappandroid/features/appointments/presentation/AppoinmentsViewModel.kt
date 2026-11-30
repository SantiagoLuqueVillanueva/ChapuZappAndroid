package com.chapuza.chapuzappandroid.features.appointments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentWithProfessional
import com.chapuza.chapuzappandroid.core.data.repository.LocalDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LocalAppointmentUi(
    val id: Long,
    val professionalId: Long,
    val appointment: Appointment,
    val notes: String,
)

@HiltViewModel
class AppointmentsViewModel @Inject constructor(
    private val repository: LocalDataRepository,
) : ViewModel() {
    val appointments: StateFlow<List<LocalAppointmentUi>> =
        repository.observeAppointmentsWithProfessional()
            .map { list -> list.map { it.toUi() } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    val favoriteProfessionals: StateFlow<List<FavoriteProfessionalEntity>> =
        repository.observeFavorites()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    fun createAppointment(
        professionalId: Long,
        service: String,
        date: String,
        price: Int,
        status: AppointmentStatus,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.addAppointment(
                SavedAppointmentEntity(
                    professionalId = professionalId,
                    service = service.trim(),
                    date = date.trim(),
                    price = price,
                    status = status.name,
                    isUpcoming = status == AppointmentStatus.Pending || status == AppointmentStatus.Confirmed,
                    notes = notes.trim(),
                ),
            )
        }
    }

    fun updateAppointment(
        id: Long,
        professionalId: Long,
        service: String,
        date: String,
        price: Int,
        status: AppointmentStatus,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.updateAppointment(
                SavedAppointmentEntity(
                    id = id,
                    professionalId = professionalId,
                    service = service.trim(),
                    date = date.trim(),
                    price = price,
                    status = status.name,
                    isUpcoming = status == AppointmentStatus.Pending || status == AppointmentStatus.Confirmed,
                    notes = notes.trim(),
                ),
            )
        }
    }

    fun deleteAppointment(id: Long) {
        viewModelScope.launch {
            repository.deleteAppointmentById(id)
        }
    }
}

private fun SavedAppointmentWithProfessional.toUi(): LocalAppointmentUi {
    val parsedStatus = runCatching {
        AppointmentStatus.valueOf(appointment.status)
    }.getOrDefault(AppointmentStatus.Pending)

    return LocalAppointmentUi(
        id = appointment.id,
        professionalId = appointment.professionalId,
        appointment = Appointment(
            id = appointment.id.toInt(),
            service = appointment.service,
            professionalName = professional.name,
            sector = professional.sector,
            date = appointment.date,
            price = appointment.price,
            status = parsedStatus,
            isUpcoming = appointment.isUpcoming,
        ),
        notes = appointment.notes,
    )
}
