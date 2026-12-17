package com.chapuza.chapuzappandroid.features.booking.presentation

import com.chapuza.chapuzappandroid.features.booking.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.FranjaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.ProfesionalReservaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.ServicioReservaDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private val locale = Locale.forLanguageTag("es-ES")
private val dateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM · HH:mm", locale)
private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun ServicioReservaDto.toBookingService(): BookingService = BookingService(
    id = idServicio,
    name = nombre,
    price = precio.roundToInt(),
    durationMin = duracionMin,
)

fun ProfesionalReservaDto.toBookingProfessional(): BookingProfessional = BookingProfessional(
    id = idProfesional,
    name = nombre,
    address = direccion ?: "Dirección a acordar con el profesional",
    services = servicios.map { it.toBookingService() },
)

fun FranjaDto.toBookingSlot(): BookingSlot = BookingSlot(
    start = inicio,
    label = Instant.parse(inicio).atZone(ZoneId.systemDefault()).format(hourFormatter),
)

fun LocalDate.toBookingDay(): BookingDay = BookingDay(
    dayName = dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
        .replace(".", "")
        .replaceFirstChar { it.uppercase() },
    dayNumber = dayOfMonth,
    isAvailable = true,
)

fun LocalDate.toMonthLabel(): String {
    val month = month.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase() }
    return "$month $year"
}

fun CitaDto.toBookingConfirmation(
    professional: BookingProfessional,
    service: BookingService,
): BookingConfirmation = BookingConfirmation(
    professionalName = professional.name,
    service = service.name,
    price = service.price,
    dateTime = Instant.parse(inicio)
        .atZone(ZoneId.systemDefault())
        .format(dateTimeFormatter)
        .replace(".", "")
        .replaceFirstChar { it.uppercase() },
    address = professional.address,
)
