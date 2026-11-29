package com.luxray.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PendingActivity(
    val leccionId: String,
    val cursoId: String,
    val leccionTitulo: String,
    val cursoTitulo: String,
    val estado: String
)

data class WidgetSnapshot(
    val items: List<PendingActivity> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis(),
    val error: String? = null
)

object WidgetRepository {

    suspend fun refresh(context: Context): WidgetSnapshot {
        val token = TokenStore.get(context)
            ?: return WidgetSnapshot(error = context.getString(R.string.login_required))

        return try {
            val cursos = array(LuxRayApi.misCursos(token).optJSONArray("data"))
            val entregasPorLeccion = latestDeliveries(LuxRayApi.expediente(token).optJSONArray("data"))
            val pending = mutableListOf<PendingActivity>()

            for (i in 0 until minOf(cursos.length(), 6)) {
                val curso = cursos.optJSONObject(i) ?: continue
                val cursoId = text(curso, "cursoId")
                if (cursoId.isBlank()) continue
                val cursoTitulo = text(curso, "cursoTitulo", "Curso")
                val detalle = LuxRayApi.detalleCurso(token, cursoId).optJSONObject("data")
                    ?: continue
                val raiz = detalle.optJSONObject("curso") ?: detalle
                val titulo = text(raiz, "titulo", cursoTitulo)
                val lecciones = detalle.optJSONArray("lecciones")
                    ?: raiz.optJSONArray("lecciones")
                    ?: JSONArray()

                for (j in 0 until lecciones.length()) {
                    val leccion = lecciones.optJSONObject(j) ?: continue
                    val leccionId = text(leccion, "id")
                    if (leccionId.isBlank()) continue
                    val entrega = entregasPorLeccion[leccionId]
                    val estado = entrega?.let { text(it, "estado") } ?: ""
                    if (estado == "APROBADA" || estado == "SUPERADA") continue
                    pending += PendingActivity(
                        leccionId = leccionId,
                        cursoId = text(leccion, "cursoId", cursoId),
                        leccionTitulo = text(leccion, "titulo", "Actividad"),
                        cursoTitulo = titulo,
                        estado = when (estado) {
                            "PENDIENTE" -> "En revisión"
                            "RECHAZADA" -> "Rechazada"
                            "INCOMPLETA" -> "Incompleta"
                            else -> "Sin entregar"
                        }
                    )
                }
            }

            WidgetSnapshot(items = pending.take(6))
        } catch (e: ApiException) {
            if (e.code == 401 || e.code == 403) TokenStore.clear(context)
            WidgetSnapshot(error = e.message ?: "No se pudo sincronizar")
        } catch (e: Exception) {
            WidgetSnapshot(error = e.message ?: "No se pudo sincronizar")
        }
    }

    private fun array(value: JSONArray?): JSONArray = value ?: JSONArray()

    private fun latestDeliveries(data: JSONArray?): Map<String, JSONObject> {
        val result = mutableMapOf<String, JSONObject>()
        val entregas = data ?: return result
        for (i in 0 until entregas.length()) {
            val entrega = entregas.optJSONObject(i) ?: continue
            val leccionId = text(entrega, "leccionId")
            if (leccionId.isBlank()) continue
            val version = entrega.optInt("version", 0)
            val anterior = result[leccionId]
            if (anterior == null || anterior.optInt("version", 0) < version) {
                result[leccionId] = entrega
            }
        }
        return result
    }

    private fun text(obj: JSONObject, key: String, fallback: String = ""): String =
        if (obj.isNull(key)) fallback else obj.optString(key, fallback)

    fun toJson(snapshot: WidgetSnapshot): String {
        val items = JSONArray()
        snapshot.items.forEach {
            items.put(JSONObject()
                .put("leccionId", it.leccionId)
                .put("cursoId", it.cursoId)
                .put("leccionTitulo", it.leccionTitulo)
                .put("cursoTitulo", it.cursoTitulo)
                .put("estado", it.estado))
        }
        return JSONObject()
            .put("updatedAt", snapshot.updatedAt)
            .putOpt("error", snapshot.error)
            .put("items", items)
            .toString()
    }

    fun fromJson(json: String?): WidgetSnapshot {
        if (json.isNullOrBlank()) return WidgetSnapshot()
        return try {
            val root = JSONObject(json)
            val array = root.optJSONArray("items") ?: JSONArray()
            val items = (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                PendingActivity(
                    leccionId = text(o, "leccionId"),
                    cursoId = text(o, "cursoId"),
                    leccionTitulo = text(o, "leccionTitulo"),
                    cursoTitulo = text(o, "cursoTitulo"),
                    estado = text(o, "estado")
                )
            }
            WidgetSnapshot(
                items = items,
                updatedAt = root.optLong("updatedAt", System.currentTimeMillis()),
                error = root.optString("error").takeIf { it.isNotBlank() }
            )
        } catch (e: Exception) {
            WidgetSnapshot()
        }
    }
}
