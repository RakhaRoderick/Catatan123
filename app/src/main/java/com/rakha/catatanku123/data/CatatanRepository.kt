package com.rakha.catatanku123.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Satu-satunya pintu data bagi ViewModel.
 * Menggabungkan operasi CRUD melalui Backend API Vercel (Express + Supabase)
 * serta PengaturanDataStore & AuthPreferences untuk sesi lokal.
 */
class CatatanRepository(
    private val pengaturan: PengaturanDataStore,
    private val authPreferences: AuthPreferences,
    private val client: HttpClient = defaultHttpClient
) {
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi

    @Serializable
    private data class CatatanPayload(
        val judul: String,
        val isi: String,
        val kategori: String
    )

    private suspend fun getBearerToken(): String {
        val token = authPreferences.tokenFlow.firstOrNull() ?: ""
        return "Bearer $token"
    }

    suspend fun getAllCatatan(): List<Catatan> {
        val bearerToken = getBearerToken()
        return client.get("$BASE_URL/catatan") {
            header(HttpHeaders.Authorization, bearerToken)
        }.body()
    }

    suspend fun insertCatatan(judul: String, isi: String, kategori: String): Catatan {
        val bearerToken = getBearerToken()
        val payload = CatatanPayload(
            judul = judul,
            isi = isi,
            kategori = kategori.ifBlank { "Umum" }
        )
        return client.post("$BASE_URL/catatan") {
            header(HttpHeaders.Authorization, bearerToken)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
    }

    suspend fun updateCatatan(id: Long, judul: String, isi: String, kategori: String): Catatan {
        val bearerToken = getBearerToken()
        val payload = CatatanPayload(
            judul = judul,
            isi = isi,
            kategori = kategori.ifBlank { "Umum" }
        )
        return client.put("$BASE_URL/catatan/$id") {
            header(HttpHeaders.Authorization, bearerToken)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
    }

    suspend fun deleteCatatan(id: Long) {
        val bearerToken = getBearerToken()
        client.delete("$BASE_URL/catatan/$id") {
            header(HttpHeaders.Authorization, bearerToken)
        }
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }

    suspend fun register(nama: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response = client.post("$BASE_URL/register") {
                contentType(ContentType.Application.Json)
                setBody(RegisterRequest(nama, email, password))
            }
            val body = response.body<AuthResponse>()
            if (response.status.isSuccess()) {
                Result.success(body)
            } else {
                Result.failure(Exception(body.error ?: "Registrasi gagal"))
            }
        } catch (e: ClientRequestException) {
            val errorBody = runCatching { e.response.body<AuthResponse>() }.getOrNull()
            Result.failure(Exception(errorBody?.error ?: "Data registrasi tidak valid"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = client.post("$BASE_URL/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(email, password))
            }
            val body = response.body<AuthResponse>()
            if (response.status.isSuccess() && !body.token.isNullOrBlank()) {
                val namaUser = body.user?.nama?.takeIf { it.isNotBlank() } ?: email.substringBefore("@")
                authPreferences.simpanSesi(
                    token = body.token,
                    nama = namaUser,
                    email = body.user?.email ?: email
                )
                pengaturan.simpanNama(namaUser)
                Result.success(body)
            } else {
                Result.failure(Exception(body.error ?: "Email atau password salah"))
            }
        } catch (e: ClientRequestException) {
            val errorBody = runCatching { e.response.body<AuthResponse>() }.getOrNull()
            Result.failure(Exception(errorBody?.error ?: "Email atau password salah"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val BASE_URL = "https://catatanku-backend-auth.vercel.app"

        val defaultHttpClient = HttpClient(Android) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }
    }
}