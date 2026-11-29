package com.luxray.widget

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ApiException(val code: Int, message: String) : Exception(message)

object LuxRayApi {
    const val BASE = "https://luxray-gateway-q3l3.onrender.com/api"
    const val FRONTEND = "https://luxray-front-74c6.vercel.app"

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .callTimeout(40, TimeUnit.SECONDS)
        .connectTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun login(email: String, password: String): String = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .toString()
            .toRequestBody(jsonMedia)
        val response = execute(Request.Builder().url("$BASE/auth/login").post(body).build(), null)
        val data = response.optJSONObject("data")
            ?: throw ApiException(0, "La respuesta de login no incluyó datos")
        data.optString("token").takeIf { it.isNotBlank() }
            ?: throw ApiException(0, "La respuesta de login no incluyó un token")
    }

    suspend fun misCursos(token: String): JSONObject = withContext(Dispatchers.IO) {
        execute(Request.Builder().url("$BASE/cursos/mis-cursos").build(), token)
    }

    suspend fun expediente(token: String): JSONObject = withContext(Dispatchers.IO) {
        execute(Request.Builder().url("$BASE/cursos/expediente").build(), token)
    }

    suspend fun detalleCurso(token: String, cursoId: String): JSONObject =
        withContext(Dispatchers.IO) {
            execute(Request.Builder().url("$BASE/cursos/$cursoId").build(), token)
        }

    private fun execute(request: Request, token: String?): JSONObject {
        val signed = token?.let {
            request.newBuilder().header("Authorization", "Bearer $it").build()
        } ?: request
        val response = client.newCall(signed).execute()
        val text = response.body?.string().orEmpty()
        val json = try {
            JSONObject(text)
        } catch (ex: Exception) {
            throw ApiException(response.code, "Respuesta inesperada del servidor (${response.code})")
        }
        val success = json.optBoolean("success", response.isSuccessful)
        if (!response.isSuccessful || !success) {
            throw ApiException(
                response.code,
                json.optString("message").takeIf { it.isNotBlank() }
                    ?: "No se pudo consultar LuxRay (${response.code})"
            )
        }
        return json
    }
}
