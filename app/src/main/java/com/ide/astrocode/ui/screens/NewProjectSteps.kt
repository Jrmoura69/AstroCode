@file:OptIn(ExperimentalMaterial3Api::class)

package com.ide.astrocode.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─────────────────────────────────────────────
// Etapa 1 — Categorias  (sem alteração)
// ─────────────────────────────────────────────
@Composable
fun ProjCategoryStep(
    categories: List<ProjectCategory>,
    onSelect: (ProjectCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.forEach { cat ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DlgCard)
                    .clickable { onSelect(cat) }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cat.color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(cat.icon, null, tint = cat.color, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(cat.label, color = DlgPrim, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text("${cat.templates.size} templates", color = DlgHint, fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = DlgHint, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────
// Etapa 2 — Templates em grid 2 colunas
// ─────────────────────────────────────────────
@Composable
fun ProjTemplateStep(
    category: ProjectCategory,
    selected: TemplateItem?,
    onSelect: (TemplateItem) -> Unit
) {
    LazyVerticalGrid(
        columns               = GridCells.Fixed(2),
        modifier              = Modifier
            .fillMaxWidth()
            .heightIn(max = 370.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement   = Arrangement.spacedBy(10.dp),
        contentPadding        = PaddingValues(vertical = 2.dp)
    ) {
        items(category.templates) { template ->
            TemplateGridCell(
                template      = template,
                categoryColor = category.color,
                isSelected    = selected?.id == template.id,
                onClick       = { onSelect(template) }
            )
        }
    }
}

// ─────────────────────────────────────────────
// Célula individual do grid
// ─────────────────────────────────────────────
@Composable
private fun TemplateGridCell(
    template      : TemplateItem,
    categoryColor : Color,
    isSelected    : Boolean,
    onClick       : () -> Unit
) {
    val bg     = if (isSelected) DlgOrange.copy(alpha = 0.08f) else DlgCard
    val border = if (isSelected) DlgOrange                     else DlgDivider
    val nameColor = if (isSelected) DlgOrange else DlgPrim

    Column(
        modifier = Modifier
            .aspectRatio(0.82f)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Miniatura estilizada de celular/tela
        TemplateThumbnail(
            icon       = templateIcon(template.name),
            accent     = if (isSelected) categoryColor else DlgHint,
            hasFab     = template.files.any { it.contains("activity", ignoreCase = true) },
            isSelected = isSelected
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Nome
        Text(
            text       = template.name,
            color      = nameColor,
            fontSize   = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign  = TextAlign.Center,
            lineHeight = 16.sp,
            maxLines   = 2
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Descrição reduzida
        Text(
            text      = template.description,
            color     = if (isSelected) DlgSec else DlgHint,
            fontSize  = 10.sp,
            textAlign = TextAlign.Center,
            maxLines  = 1
        )
    }
}

// ─────────────────────────────────────────────
// Miniatura de "tela de dispositivo"
// ─────────────────────────────────────────────
@Composable
private fun TemplateThumbnail(
    icon       : ImageVector,
    accent     : Color,
    hasFab     : Boolean,
    isSelected : Boolean
) {
    val bg     = if (isSelected) accent.copy(alpha = 0.10f) else Color(0xFF1A1A1A)
    val bColor = if (isSelected) accent.copy(alpha = 0.40f) else DlgDivider

    Box(
        modifier = Modifier
            .size(width = 62.dp, height = 78.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, bColor, RoundedCornerShape(10.dp))
    ) {
        // AppBar simulada
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(if (isSelected) accent.copy(alpha = 0.35f) else Color(0xFF222222))
        )

        // Ícone central
        Icon(
            imageVector        = icon,
            contentDescription = null,
            tint               = accent,
            modifier           = Modifier
                .size(26.dp)
                .align(Alignment.Center)
        )

        // FAB
        if (hasFab) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) accent else Color(0xFF2A2A2A))
            )
        }
    }
}

// ─────────────────────────────────────────────
// Ícone por nome de template
// ─────────────────────────────────────────────
private fun templateIcon(name: String): ImageVector {
    val n = name.lowercase()
    return when {
        "compose"  in n -> Icons.Outlined.AutoAwesome
        "kotlin"   in n -> Icons.Outlined.Code
        "java"     in n -> Icons.Outlined.Code
        "drawer"   in n -> Icons.Outlined.Menu
        "bottom"   in n -> Icons.Outlined.ViewStream
        "tab"      in n -> Icons.Outlined.Tab
        "login"    in n -> Icons.Outlined.Lock
        "empty"    in n -> Icons.Outlined.WebAsset
        "basic"    in n -> Icons.Outlined.Widgets
        "react"    in n -> Icons.Outlined.Hub
        "vue"      in n -> Icons.Outlined.Layers
        "express"  in n -> Icons.Outlined.Terminal
        "flask"    in n -> Icons.Outlined.Science
        "script"   in n -> Icons.Outlined.TextSnippet
        "html"     in n -> Icons.Outlined.Code
        "no "      in n -> Icons.Outlined.CropSquare
        else            -> Icons.Outlined.FileCopy
    }
}

// ─────────────────────────────────────────────
// Etapa 3 — Nome e preview dos arquivos (sem alteração)
// ─────────────────────────────────────────────
@Composable
fun ProjNameStep(
    projectName  : String,
    onNameChange : (String) -> Unit,
    template     : TemplateItem,
    category     : ProjectCategory,
    errorMsg     : String
) {
    Column {
        OutlinedTextField(
            value         = projectName,
            onValueChange = onNameChange,
            placeholder   = { Text("Ex: MeuApp", color = DlgHint) },
            singleLine    = true,
            isError       = errorMsg.isNotEmpty(),
            shape         = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
    focusedTextColor     = DlgPrim,
    unfocusedTextColor   = DlgPrim,
    focusedBorderColor   = DlgOrange,
    unfocusedBorderColor = DlgDivider,
    errorBorderColor     = DlgError,
    cursorColor          = DlgOrange
),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(errorMsg, color = DlgError, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Arquivos que serão criados:", color = DlgSec, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DlgCard)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            template.files.forEach { file ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.InsertDriveFile,
                        null,
                        tint     = DlgHint,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(file, color = DlgSec, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val folderName = projectName.ifBlank { "MeuProjeto" }
        Text(
            text       = "📁 /AstroCode/$folderName/",
            color      = DlgHint,
            fontSize   = 11.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}
