package com.ide.astrocode.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// ─────────────────────────────────────────────
// Paleta compartilhada do dialog
// ─────────────────────────────────────────────
internal val DlgBg      = Color(0xFF141414)
internal val DlgCard    = Color(0xFF1A1A1A)
internal val DlgDivider = Color(0xFF252525)
internal val DlgOrange  = Color(0xFFFF6A00)
internal val DlgPrim    = Color(0xFFEEEEEE)
internal val DlgSec     = Color(0xFF777777)
internal val DlgHint    = Color(0xFF444444)
internal val DlgError   = Color(0xFFCF6679)

// ─────────────────────────────────────────────
// Modelos
// ─────────────────────────────────────────────
data class ProjectCategory(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val templates: List<TemplateItem>
)

data class TemplateItem(
    val id: String,
    val name: String,
    val description: String,
    val files: List<String>,
    val generate: (projectName: String) -> List<GeneratedFile>
)

data class GeneratedFile(
    val relativePath: String,
    val content: String
)

enum class DialogStep { CATEGORY, TEMPLATE, NAME }
