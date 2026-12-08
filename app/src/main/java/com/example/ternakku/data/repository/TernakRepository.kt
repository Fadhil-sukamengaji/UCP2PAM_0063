package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response

class TernakRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (errorBody != null) {
                val json = JSONObject(errorBody)
                when {
                    json.has("message") -> json.getString("message")
                    json.has("errors") -> {
                        val arr = json.getJSONArray("errors")
                        if (arr.length() > 0) arr.getJSONObject(0).getString("msg")
                        else "Validasi gagal"
                    }
                    else -> "Terjadi kesalahan (${response.code()})"
                }
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.token != null && body.user != null) {
                    sessionManager.saveSession(body.token, body.user.username)
                }
                Result.success(body)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun getAllHewan(): Result<List<HewanItem>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<HewanItem> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data berhasil ditambahkan")
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan data: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Update berhasil")
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.localizedMessage}"))
        }
    }

    fun isLoggedIn(): Boolean = !sessionManager.getToken().isNullOrEmpty()
    fun getUsername(): String = sessionManager.getUsername() ?: "User"
    fun logout() = sessionManager.clearSession()
}