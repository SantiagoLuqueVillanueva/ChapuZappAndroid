package com.chapuza.chapuzappandroid.features.chat.presentation

import retrofit2.HttpException
import java.io.IOException

fun chatErrorMessage(e: Throwable): String = when (e) {
    is HttpException -> when (e.code()) {
        400 -> "El mensaje no es válido"
        401 -> "Tu sesión ha caducado, vuelve a iniciar sesión"
        403 -> "No participas en esta conversación"
        404 -> "La conversación no existe"
        else -> "Error del servidor, inténtalo más tarde"
    }
    is IOException -> "No hay conexión con el servidor"
    else -> "Ha ocurrido un error inesperado"
}