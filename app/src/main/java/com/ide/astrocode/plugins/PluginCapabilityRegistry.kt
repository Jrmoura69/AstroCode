package com.ide.astrocode.plugins

// ─────────────────────────────────────────────
// Ação que um plugin executa no editor
// ─────────────────────────────────────────────
enum class PluginAction { RUN, PREVIEW }

// ─────────────────────────────────────────────
// Capability — associa plugin a extensões
// ─────────────────────────────────────────────
data class PluginCapability(
    val pluginId   : String,
    val extensions : List<String>,
    val action     : PluginAction
)

// ─────────────────────────────────────────────
// Registry — carregado do backend
// Fallback local caso a API esteja offline
// ─────────────────────────────────────────────
object PluginCapabilityRegistry {

    // Fallback local — garante que o app funciona offline
    private val localCapabilities = listOf(
        PluginCapability("python-runner",    listOf("py"),         PluginAction.RUN),
        PluginCapability("live-preview",     listOf("html","htm"), PluginAction.PREVIEW),
        PluginCapability("markdown-preview", listOf("md"),         PluginAction.PREVIEW)
    )

    // Capabilities carregadas da API (substitui local quando online)
    private var remoteCapabilities: List<PluginCapability>? = null

    private val active: List<PluginCapability>
        get() = remoteCapabilities ?: localCapabilities

    // ── Chamado ao iniciar o app ou ao abrir Plugins ──
    suspend fun syncFromApi() {
        val remote = PluginApi.fetchCapabilities()
        if (remote.isNotEmpty()) {
            remoteCapabilities = remote.map { r ->
                PluginCapability(
                    pluginId   = r.pluginId,
                    extensions = r.extensions,
                    action     = when (r.action.uppercase()) {
                        "RUN"     -> PluginAction.RUN
                        "PREVIEW" -> PluginAction.PREVIEW
                        else      -> PluginAction.RUN
                    }
                )
            }
        }
    }

    // ── Consultas usadas no EditorScreen ─────────────

    /** Plugin instalado que atende essa extensão */
    fun findFor(ext: String): PluginCapability? =
        active.firstOrNull {
            ext.lowercase() in it.extensions &&
            PluginManager.isInstalled(it.pluginId)
        }

    /** Existe algum plugin (instalado ou não) para essa extensão? */
    fun existsFor(ext: String): Boolean =
        active.any { ext.lowercase() in it.extensions }

    /** Tem plugin instalado para essa extensão? */
    fun isInstalledFor(ext: String): Boolean =
        active.any {
            ext.lowercase() in it.extensions &&
            PluginManager.isInstalled(it.pluginId)
        }

    /** Nome do plugin que atende essa extensão (para o toast) */
    fun pluginNameFor(ext: String): String =
        active.firstOrNull { ext.lowercase() in it.extensions }
            ?.pluginId
            ?.replace("-", " ")
            ?.split(" ")
            ?.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            ?: "plugin"
}
