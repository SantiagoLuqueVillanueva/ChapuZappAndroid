package com.chapuza.chapuzappandroid.features.appointments.data.remote

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface CitasApi {
    @GET("api/citas/mias")
    suspend fun getMisCitas(@Query("tipo") tipo: String? = null): List<CitaDetalleDto>

    @PATCH("api/citas/{id}/cancelar")
    suspend fun cancelarCita(@Path("id") id: Int): CitaDto
}
