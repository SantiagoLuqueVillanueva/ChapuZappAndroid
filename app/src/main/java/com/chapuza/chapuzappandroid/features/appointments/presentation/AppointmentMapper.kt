package com.chapuza.chapuzappandroid.features.appointments.presentation

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM · HH:mm", Locale.forLanguageTag("es-ES"))

fun CitaDetalleDto.toAppointment(now: Instant = Instant.now()): Appointment {
    val start = Instant.parse(inicio)
    val appointmentStatus = estado.toAppointmentStatus()
    return Appointment(
        id = idCita,
        professionalId = profesional.idProfesional,
        service = servicio.nombre,
        professionalName = profesional.nombre,
        date = start.toLocalText(),
        price = servicio.precio.roundToInt(),
        status = appointmentStatus,
        isUpcoming = start.isAfter(now) &&
                (appointmentStatus == AppointmentStatus.Confirmed || appointmentStatus == AppointmentStatus.Pending),
    )
}

private fun String.toAppointmentStatus(): AppointmentStatus = when (this) {
    "PROGRAMADA" -> AppointmentStatus.Confirmed
    "COMPLETADA" -> AppointmentStatus.Completed
    "CANCELADA" -> AppointmentStatus.Cancelled
    else -> AppointmentStatus.Pending // PENDIENTE y cualquier estado nuevo
}

private fun Instant.toLocalText(): String =
    atZone(ZoneId.systemDefault())
        .format(dateFormatter)
        .replace(".", "")
        .replaceFirstChar { it.uppercase() }
