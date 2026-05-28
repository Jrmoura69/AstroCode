package com.ide.astrocode.ui.editor

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────
// Paleta do Editor — compartilhada por todos
// os arquivos do pacote ui.editor
// ─────────────────────────────────────────────

// UI geral
internal val EdBgDeep    = Color(0xFF0A0A0A)
internal val EdBgCard    = Color(0xFF141414)
internal val EdBgDivider = Color(0xFF1E1E1E)
internal val EdOrange    = Color(0xFFFF6A00)
internal val EdTextPrim  = Color(0xFFEEEEEE)
internal val EdTextSec   = Color(0xFF777777)
internal val EdTextHint  = Color(0xFF444444)
internal val EdDrawerBg  = Color(0xFF0F0F0F)
internal val EdTabActive = Color(0xFF1C1C1C)

// AstroCodeEditor
internal val BgEditor    = Color(0xFF0D0D0D)
internal val BgLineNum   = Color(0xFF111111)
internal val ColorText   = Color(0xFFD4D4D4)
internal val ColorLineNum= Color(0xFF4A4A4A)
internal val ColorOrange = Color(0xFFFF6A00)
internal val ColorDivider= Color(0xFF1E1E1E)

// EditorToolbar
internal val BgToolbar   = Color(0xFF111111)
internal val BgSearch    = Color(0xFF141414)

// Busca — highlight de resultado
internal val ColorSearchHL = Color(0xFFFF6A00).copy(alpha = 0.35f)

// SyntaxHighlight — cores por token
internal val ColorKeyword  = Color(0xFFCC99FF)   // violeta
internal val ColorType     = Color(0xFF4EC9B0)   // teal
internal val ColorFunction = Color(0xFFDCDCAA)   // amarelo
internal val ColorString   = Color(0xFFCE9178)   // laranja-terra
internal val ColorNumber   = Color(0xFFB5CEA8)   // verde
internal val ColorComment  = Color(0xFF6A9955)   // verde-musgo
internal val ColorTag      = Color(0xFF4FC3F7)   // azul-claro
internal val ColorAttr     = Color(0xFF9CDCFE)   // azul-pastel
