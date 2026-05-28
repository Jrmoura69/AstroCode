package com.ide.astrocode.plugins

// ─────────────────────────────────────────────
// PluginRepository — fonte única de plugins
// Online: busca da API + sincroniza capabilities
// Offline: usa catálogo local como fallback
// ─────────────────────────────────────────────
object PluginRepository {

    // Converte RemotePlugin → PluginManifest
    private fun RemotePlugin.toManifest(): PluginManifest {
        // Aproveita metadados do catálogo local se o ID existir
        val local = PluginCatalog.all.firstOrNull { it.id == this.id }
        return local?.copy(
            name        = this.name,
            description = this.description,
            price       = this.price
        ) ?: PluginManifest(
            id           = this.id,
            name         = this.name,
            description  = this.description,
            author       = "AstroCode Official",
            version      = "1.0.0",
            type         = PluginType.TOOL,
            iconEmoji    = "⬡",
            iconColorHex = "#FF6A00",
            price        = this.price,
            rating       = 0f,
            reviewCount  = 0,
            official     = true
        )
    }

    suspend fun load(): List<PluginManifest> {
        // Busca da API e sincroniza capabilities em paralelo
        val remote = PluginApi.fetchPlugins()
        PluginCapabilityRegistry.syncFromApi()

        return if (remote.isEmpty()) {
            // Offline — catálogo local completo
            PluginCatalog.all
        } else {
            // Online — API + locais que não vieram da API
            val remoteIds      = remote.map { it.id }.toSet()
            val remoteManifests = remote.map { it.toManifest() }
            val localOnly      = PluginCatalog.all.filter { it.id !in remoteIds }
            remoteManifests + localOnly
        }
    }
}
