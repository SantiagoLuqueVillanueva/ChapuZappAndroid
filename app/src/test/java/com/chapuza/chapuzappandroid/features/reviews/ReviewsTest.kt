package com.chapuza.chapuzappandroid.features.reviews

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.core.di.NetworkModule
import com.chapuza.chapuzappandroid.features.reviews.data.ResenasRepository
import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import com.chapuza.chapuzappandroid.features.reviews.data.remote.ResenasRemoteDataSource
import com.chapuza.chapuzappandroid.features.reviews.presentation.ReviewFormState
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class ReviewsTest {
    private val review = """{"idResena":1,"citaId":12,"clienteId":3,"profesionalId":7,
        "puntuacion":5,"comentario":null,"creadoEn":"2026-12-01T10:00:00.000Z"}"""

    private fun repository(respond: (Request) -> Pair<Int, String>): ResenasRepository {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val (code, body) = respond(chain.request())
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("Test")
                .body(body.toResponseBody())
                .build()
        }.build()
        val api = Retrofit.Builder()
            .baseUrl("https://example.test/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(NetworkModule.provideMoshi()))
            .build()
            .create(ChapuzappApi::class.java)
        return ResenasRepository(ResenasRemoteDataSource(api))
    }

    @Test
    fun onlyValidRatingsAndCommentsCanBeSentOnce() {
        val form = ReviewFormState.Editing()
        assertFalse(form.canSend)
        assertFalse(form.copy(rating = 6).canSend)
        assertTrue(form.copy(rating = 1).canSend)
        assertTrue(form.copy(rating = 5, comment = "a".repeat(1000)).canSend)
        assertFalse(form.copy(rating = 5, comment = "a".repeat(1001)).canSend)
        assertFalse(form.copy(rating = 5, sending = true).canSend)
    }

    @Test
    fun findsAppointmentOnSecondPage() = runBlocking {
        val paths = mutableListOf<String>()
        val repository = repository { request ->
            paths += request.url.toString().substringAfter(".test")
            val page = paths.size
            val item = if (page == 1) review.replace("12,", "11,") else review
            200 to """{"data":[$item],"pagination":{"page":$page,"limit":50,"total":51,"totalPages":2}}"""
        }
        assertTrue(repository.tieneResena(7, 12).getOrThrow())
        assertEquals(listOf(
            "/api/profesionales/7/resenas?page=1&limit=50",
            "/api/profesionales/7/resenas?page=2&limit=50",
        ), paths)
    }

    @Test
    fun distinguishesEmptyListFromFailure() = runBlocking {
        val empty = repository {
            200 to """{"data":[],"pagination":{"page":1,"limit":50,"total":0,"totalPages":0}}"""
        }
        assertFalse(empty.tieneResena(7, 12).getOrThrow())
        assertTrue(repository { 500 to "{}" }.tieneResena(7, 12).isFailure)
    }

    @Test
    fun postsToAppointmentAndPreservesConflict() = runBlocking {
        var method = ""
        var body = ""
        val repository = repository { request ->
            method = request.method + " " + request.url.encodedPath
            body = Buffer().also { request.body!!.writeTo(it) }.readUtf8()
            201 to review.replace("null", "\"Genial\"")
        }
        val input = CrearResenaRequest(5, "Genial")
        assertEquals("Genial", repository.crearResena(12, input).getOrThrow().comentario)
        assertEquals("POST /api/citas/12/resena", method)
        assertEquals("""{"puntuacion":5,"comentario":"Genial"}""", body)
        val conflict = repository { 409 to "{}" }.crearResena(12, input).exceptionOrNull()
        assertEquals(409, (conflict as HttpException).code())
    }
}
