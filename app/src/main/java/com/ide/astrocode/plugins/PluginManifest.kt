package com.ide.astrocode.plugins

// ─────────────────────────────────────────────
// Tipos de plugin suportados pelo AstroCode
// ─────────────────────────────────────────────
enum class PluginType(val label: String) {
    AI("IA"),
    LANGUAGE("Linguagem"),
    PREVIEW("Preview"),
    CLOUD("Cloud"),
    THEME("Tema"),
    TOOL("Ferramentas")
}

// ─────────────────────────────────────────────
// Manifesto — descreve um plugin disponível
// ─────────────────────────────────────────────
data class PluginManifest(
    val id: String,
    val name: String,
    val description: String,
    val author: String,
    val version: String,
    val type: PluginType,
    val iconEmoji: String,
    val iconColorHex: String,
    val price: Double,           // 0.0 = grátis
    val rating: Float,
    val reviewCount: Int,
    val official: Boolean = false,
    val featured: Boolean = false,
    val minAppVersion: String = "1.0.0",
    val permissions: List<String> = emptyList()
)

// ─────────────────────────────────────────────
// Catálogo oficial de plugins do AstroCode
// Plugins ficam aqui até termos um backend real
// ─────────────────────────────────────────────
object PluginCatalog {

    val all: List<PluginManifest> = listOf(

        PluginManifest(
            id = "ai-assistant",
            name = "AI Assistant",
            description = "Sugestões inteligentes de código, autocomplete com IA e explicação de erros em tempo real.",
            author = "AstroCode Official",
            version = "1.2.0",
            type = PluginType.AI,
            iconEmoji = "✦",
            iconColorHex = "#FF6A00",
            price = 14.90,
            rating = 4.8f,
            reviewCount = 312,
            official = true,
            featured = true,
            permissions = listOf("EDITOR_ACCESS", "NETWORK")
        ),

        PluginManifest(
            id = "live-preview",
            name = "Live Preview",
            description = "Visualize seu HTML/CSS/JS em tempo real enquanto digita, sem sair do editor.",
            author = "AstroCode Official",
            version = "1.0.3",
            type = PluginType.PREVIEW,
            iconEmoji = "◈",
            iconColorHex = "#4FC3F7",
            price = 0.0,
            rating = 4.6f,
            reviewCount = 198,
            official = true,
            featured = true,
            permissions = listOf("EDITOR_ACCESS")
        ),

        PluginManifest(
            id = "lang-python",
            name = "Python Language Pack",
            description = "Syntax highlighting, snippets e linting completo para projetos Python.",
            author = "AstroCode Official",
            version = "2.1.0",
            type = PluginType.LANGUAGE,
            iconEmoji = "⬡",
            iconColorHex = "#FFB74D",
            price = 0.0,
            rating = 4.9f,
            reviewCount = 541,
            official = true,
            permissions = listOf("EDITOR_ACCESS")
        ),

        PluginManifest(
            id = "astro-cloud",
            name = "Astro Cloud Sync",
            description = "Sincronize seus projetos com a nuvem, acesse de qualquer dispositivo e faça backup automático.",
            author = "AstroCode Official",
            version = "1.0.0",
            type = PluginType.CLOUD,
            iconEmoji = "⬡",
            iconColorHex = "#81C784",
            price = 9.90,
            rating = 4.4f,
            reviewCount = 87,
            official = true,
            permissions = listOf("READ_FILES", "WRITE_FILES", "NETWORK")
        ),

        PluginManifest(
            id = "theme-midnight",
            name = "Midnight Theme",
            description = "Tema escuro de alta precisão com tokens de cor balanceados para longas sessões de código.",
            author = "devstudio_br",
            version = "1.3.2",
            type = PluginType.THEME,
            iconEmoji = "◐",
            iconColorHex = "#CE93D8",
            price = 0.0,
            rating = 4.7f,
            reviewCount = 229
        ),

        PluginManifest(
            id = "git-panel",
            name = "Git Panel",
            description = "Interface visual para Git: commits, branches, diff viewer e histórico direto no app.",
            author = "opensrc_labs",
            version = "0.9.1",
            type = PluginType.TOOL,
            iconEmoji = "⌥",
            iconColorHex = "#90A4AE",
            price = 0.0,
            rating = 4.2f,
            reviewCount = 103
        ),

        // ── Plugin de teste simples ──────────────
        PluginManifest(
            id = "hello-astro",
            name = "Hello Astro",
            description = "Plugin de teste. Só aparece instalado e mostra uma mensagem no editor. Perfeito para validar o sistema.",
            author = "AstroCode Official",
            version = "1.0.0",
            type = PluginType.TOOL,
            iconEmoji = "★",
            iconColorHex = "#FF6A00",
            price = 0.0,
            rating = 5.0f,
            reviewCount = 1,
            official = true
        )
    )
}
