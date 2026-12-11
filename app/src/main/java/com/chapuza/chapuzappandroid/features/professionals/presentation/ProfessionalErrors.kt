package com.chapuza.chapuzappandroid.features.professionals.presentation

import retrofit2.HttpException
import java.io.IOException

fun professionalErrorMessage(e: Throwable): String = when (e) {
    is HttpException -> when (e.code()) {
        404 -> "Profesional no encontrado"
        else -> "Error del servidor, inténtalo más tarde"
    }
    is IOException -> "No hay conexión con el servidor"
    else -> "Ha ocurrido un error inesperado"
}
