package com.chapuza.chapuzappandroid.features.chat.presentation

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val horaFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val fechaCortaFormatter = DateTimeFormatter.ofPattern("dd/MM")

fun formatHora(iso: String): String =
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(horaFormatter)

fun formatHoraBandeja(iso: String): String {
    val fecha = Instant.parse(iso).atZone(ZoneId.systemDefault())
    val hoy = LocalDate.now()
    return when (fecha.toLocalDate()) {
        hoy -> fecha.format(horaFormatter)
        hoy.minusDays(1) -> "Ayer"
        else -> fecha.format(fechaCortaFormatter)
    }
}
private val diaFormatter = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-ES"))

fun diaDe(iso: String): LocalDate =
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()

fun formatDia(iso: String): String {
    val dia = diaDe(iso)
    val hoy = LocalDate.now()
    val texto = dia.format(diaFormatter)
    return when (dia) {
        hoy -> "Hoy, $texto"
        hoy.minusDays(1) -> "Ayer, $texto"
        else -> texto
    }
}