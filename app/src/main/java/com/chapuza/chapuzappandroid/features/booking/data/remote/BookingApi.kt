package com.chapuza.chapuzappandroid.features.booking.data.remote

import com.chapuza.chapuzappandroid.features.booking.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.NuevaCitaRequest
import com.chapuza.chapuzappandroid.features.booking.data.dto.ProfesionalReservaDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BookingApi {

    // TODO Estas llamadas son problematicas, por que si ha algun error HTTP dan una excepción
    // Es mejor ponerles un Retrofit.Response<T>
    @GET("api/profesionales/{id}")
    //suspend fun getProfesional(@Path("id") id: Int): ProfesionalReservaDto
    suspend fun getProfesional(@Path("id") id: Int): Response<ProfesionalReservaDto>

    @GET("api/citas/disponibilidad")
    suspend fun getDisponibilidad(
        @Query("profesionalId") profesionalId: Int,
        @Query("fecha") fecha: String,
    ): DisponibilidadDto

    @POST("api/citas")
    suspend fun crearCita(@Body request: NuevaCitaRequest): CitaDto
}
