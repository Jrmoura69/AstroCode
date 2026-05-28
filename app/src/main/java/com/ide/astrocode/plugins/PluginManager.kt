package com.ide.astrocode.plugins

import android.content.Context
import android.content.SharedPreferences

// ─────────────────────────────────────────────
// PluginManager — controla estado dos plugins
// Salva instalados/habilitados via SharedPrefs
// ─────────────────────────────────────────────
object PluginManager {

    private const val PREFS_NAME  = "astrocode_plugins"
    private const val KEY_PREFIX  = "plugin_installed_"

    private lateinit var prefs: SharedPreferences

    // Chame isso na sua Application.onCreate()
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ── Instalação / Desinstalação ────────────

    fun install(pluginId: String) {
        prefs.edit().putBoolean("$KEY_PREFIX$pluginId", true).apply()
    }

    fun uninstall(pluginId: String) {
        prefs.edit().remove("$KEY_PREFIX$pluginId").apply()
    }

    // ── Consultas ─────────────────────────────

    fun isInstalled(pluginId: String): Boolean =
        prefs.getBoolean("$KEY_PREFIX$pluginId", false)

    fun getInstalledIds(): Set<String> =
        prefs.all.keys
            .filter { it.startsWith(KEY_PREFIX) && prefs.getBoolean(it, false) }
            .map { it.removePrefix(KEY_PREFIX) }
            .toSet()

    fun getInstalledPlugins(): List<PluginManifest> =
        PluginCatalog.all.filter { isInstalled(it.id) }

    // ── Helpers para features do app ──────────
    // Use em qualquer tela para checar se um plugin está ativo:
    // if (PluginManager.isInstalled("ai-assistant")) { ... }

    fun hasAiAssistant()  = isInstalled("ai-assistant")
    fun hasLivePreview()  = isInstalled("live-preview")
    fun hasAstroCloud()   = isInstalled("astro-cloud")
}
