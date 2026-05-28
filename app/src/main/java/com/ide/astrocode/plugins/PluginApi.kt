package com.ide.astrocode.plugins

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL

// ─────────────────────────────────────────────
// Modelos da API
// Campos mínimos que o backend retorna
// ─────────────────────────────────────────────
data class RemotePlugin(
    val id          : String,
    val name        : String,
    val description : String,
    val price       : Double = 0.0
)

data class RemoteCapability(
    val pluginId   : String,
    val extensions : List<String>,
    val action     : String          // "RUN" | "PREVIEW"
)

// ─────────────────────────────────────────────
// Cliente da API — usa só URLConnection
// sem precisar de Retrofit ou Ktor
// ─────────────────────────────────────────────
object PluginApi {

    private const val BASE = "https://astrocode-server.onrender.com"

    // ── Busca plugins do backend ──────────────
    suspend fun fetchPlugins(): List<RemotePlugin> = withContext(Dispatchers.IO) {
        try {
            val json = URL("$BASE/plugins").readText()
            val arr  = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                RemotePlugin(
                    id          = obj.getString("id"),
                    name        = obj.getString("name"),
                    description = obj.getString("description"),
                    price       = obj.optDouble("price", 0.0)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ── Busca capabilities do backend ─────────
    suspend fun fetchCapabilities(): List<RemoteCapability> = withContext(Dispatchers.IO) {
        try {
            val json = URL("$BASE/plugin-capabilities").readText()
            val arr  = JSONArray(json)
            List(arr.length()) { i ->
                val obj  = arr.getJSONObject(i)
                val exts = obj.getJSONArray("extensions")
                RemoteCapability(
                    pluginId   = obj.getString("pluginId"),
                    extensions = List(exts.length()) { j -> exts.getString(j) },
                    action     = obj.getString("action")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
