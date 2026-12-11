package com.chapuza.chapuzappandroid.features.appointments.data.remote

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.NuevaCitaRequest
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CitasApi {
    @GET("api/citas/mias")
    suspend fun getMisCitas(@Query("tipo") tipo: String? = null): List<CitaDetalleDto>

    @GET("api/citas/disponibilidad")
    suspend fun getDisponibilidad(
        @Query("profesionalId") profesionalId: Int,
        @Query("fecha") fecha: String,
    ): DisponibilidadDto

    @POST("api/citas")
    suspend fun crearCita(@Body request: NuevaCitaRequest): CitaDto

    @PATCH("api/citas/{id}/cancelar")
    suspend fun cancelarCita(@Path("id") id: Int): CitaDto

    @GET("api/profesionales/{id}")
    suspend fun getProfesional(@Path("id") id: Int): ProfesionalReservaDto
}