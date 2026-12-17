package com.chapuza.chapuzappandroid.features.professionals.data.remote

import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDetalleDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalesResponseDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProfessionalsApi {
    @GET("api/profesionales")
    suspend fun getProfessionals(
        @Query("q") query: String? = null,
        @Query("sector") sector: String? = null,
        @Query("precioMax") precioMax: Int? = null,
        @Query("valoracionMin") valoracionMin: Double? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
    ): ProfesionalesResponseDto

    @GET("api/profesionales/{id}")
    suspend fun getProfessionalById(
        @Path("id") id: Int,
    ): ProfesionalDetalleDto

    @GET("api/sectores")
    suspend fun getSectors(): List<SectorDto>
}
