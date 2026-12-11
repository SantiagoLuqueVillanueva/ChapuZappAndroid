package com.chapuza.chapuzappandroid.features.appointments.presentation

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

fun citasErrorMessage(e: Throwable): String = when (e) {
    is HttpException -> mensajeDelServidor(e) ?: when (e.code()) {
        400 -> "Revisa los datos de la cita"
        401 -> "Tu sesión ha caducado, vuelve a iniciar sesión"
        403 -> "No tienes permiso para hacer esto"
        404 -> "No se ha encontrado lo que buscas"
        409 -> "Esa franja ya no está disponible"
        else -> "Error del servidor, inténtalo más tarde"
    }
    is IOException -> "No hay conexión con el servidor"
    else -> "Ha ocurrido un error inesperado"
}

private fun mensajeDelServidor(e: HttpException): String? =
    try {
        val cuerpo = e.response()?.errorBody()?.string()
        if (cuerpo.isNullOrBlank()) null else JSONObject(cuerpo).optString("message").ifBlank { null }
    } catch (_: Exception) {
        null
    }
