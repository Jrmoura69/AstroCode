package com.ide.astrocode.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Snippet de aspas — definido como val pra evitar problemas com escape em string literal
val QUOTES_SNIPPET = "\"".repeat(2)

// ─────────────────────────────────────────────
// Barra de busca
// ─────────────────────────────────────────────
@Composable
fun EditorSearchBar(
    query       : String,
    onQuery     : (String) -> Unit,
    resultCount : Int,
    onClose     : () -> Unit,
    focusReq    : FocusRequester
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSearch)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, null, tint = ColorOrange, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))

        BasicTextField(
            value         = query,
            onValueChange = onQuery,
            modifier      = Modifier
                .weight(1f)
                .focusRequester(focusReq),
            textStyle     = TextStyle(
                color      = ColorText,
                fontSize   = 14.sp,
                fontFamily = FontFamily.Monospace
            ),
            cursorBrush   = SolidColor(ColorOrange),
            singleLine    = true,
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text("Buscar no arquivo...", color = ColorLineNum, fontSize = 14.sp)
                }
                inner()
            }
        )

        if (query.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "$resultCount resultado${if (resultCount != 1) "s" else ""}",
                color    = ColorLineNum,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            Icons.Outlined.Close, null,
            tint     = ColorLineNum,
            modifier = Modifier.size(18.dp).clickable { onClose() }
        )
    }
    Divider(color = ColorDivider, thickness = 1.dp)
}

// ─────────────────────────────────────────────
// Barra de atalhos
// ─────────────────────────────────────────────
@Composable
fun EditorToolBar(
    canUndo         : Boolean,
    canRedo         : Boolean,
    showSearch      : Boolean,
    wordWrap        : Boolean = false,
    fontSize        : Float   = 13f,
    onUndo          : () -> Unit,
    onRedo          : () -> Unit,
    onSearch        : () -> Unit,
    onWordWrapToggle: () -> Unit = {},
    onFontSizeChange: (Float) -> Unit = {},
    onInsert        : (String) -> Unit
) {
    val snippets = listOf(
        "tab" to "    ",
        "{}"  to "{}",
        "()"  to "()",
        "[]"  to "[]",
        "<>"  to "<>",
        "aspas" to QUOTES_SNIPPET,
        "''"  to "''",
        ";"   to ";",
        ":"   to ":",
        "="   to " = ",
        "=>"  to " => ",
        "//"  to "// "
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgToolbar)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EditorIconBtn(Icons.Outlined.Undo, enabled = canUndo, onClick = onUndo)
        EditorIconBtn(Icons.Outlined.Redo, enabled = canRedo, onClick = onRedo)
        EditorIconBtn(
            icon    = Icons.Outlined.Search,
            enabled = true,
            tint    = if (showSearch) ColorOrange else Color(0xFF888888),
            onClick = onSearch
        )

        // Word Wrap toggle
        EditorIconBtn(
            icon    = Icons.Outlined.WrapText,
            enabled = true,
            tint    = if (wordWrap) ColorOrange else Color(0xFF888888),
            onClick = onWordWrapToggle
        )

        // Font size − e +
        Box(modifier = Modifier.width(1.dp).height(24.dp).background(ColorDivider))
        EditorIconBtn(
            icon    = Icons.Outlined.TextDecrease,
            enabled = fontSize > 10f,
            onClick = { onFontSizeChange((fontSize - 1f).coerceAtLeast(10f)) }
        )
        Box(
            modifier         = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1A1A1A))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text       = "${fontSize.toInt()}sp",
                color      = Color(0xFF888888),
                fontSize   = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            )
        }
        EditorIconBtn(
            icon    = Icons.Outlined.TextIncrease,
            enabled = fontSize < 24f,
            onClick = { onFontSizeChange((fontSize + 1f).coerceAtMost(24f)) }
        )

        Box(modifier = Modifier.width(1.dp).height(24.dp).background(ColorDivider))

        snippets.forEach { (label, snippet) ->
            EditorTextBtn(label = label, onClick = { onInsert(snippet) })
        }
    }
}

// ─────────────────────────────────────────────
// Botão ícone
// ─────────────────────────────────────────────
@Composable
fun EditorIconBtn(
    icon    : ImageVector,
    enabled : Boolean,
    tint    : Color = if (enabled) Color(0xFF888888) else Color(0xFF3A3A3A),
    onClick : () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1A1A1A))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

// ─────────────────────────────────────────────
// Botão texto (snippets)
// ─────────────────────────────────────────────
@Composable
fun EditorTextBtn(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1A1A1A))
            .border(1.dp, ColorDivider, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = label,
            color      = Color(0xFFAAAAAA),
            fontSize   = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}
