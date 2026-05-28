package com.ide.astrocode.ui.editor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─────────────────────────────────────────────
// TopBar com abas do editor
// ─────────────────────────────────────────────
@Composable
fun EditorTopBar(
    projectName            : String,
    tabs                   : List<EditorTab>,
    activeTab              : Int,
    onMenuClick            : () -> Unit,
    onTabClick             : (Int) -> Unit,
    onTabClose             : (Int) -> Unit,
    onSave                 : () -> Unit,
    hasUnsaved             : Boolean = false,
    currentExt             : String  = "",   // extensão do arquivo aberto ex: "py", "html", "md"
    // Live Preview
    livePreviewInstalled   : Boolean = false,
    livePreviewEnabled     : Boolean = false,
    onPreview              : () -> Unit = {},
    // Markdown Preview
    markdownInstalled      : Boolean = false,
    markdownPreviewEnabled : Boolean = false,
    onMarkdownPreview      : () -> Unit = {},
    // Python Runner
    pythonInstalled        : Boolean = false,
    pythonRunnerEnabled    : Boolean = false,
    onRunPython            : () -> Unit = {},
    onGlobalSearch         : () -> Unit = {}
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(EdBgCard)
            .statusBarsPadding()
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Menu
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Outlined.Menu, null, tint = EdTextSec, modifier = Modifier.size(22.dp))
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Nome do projeto
            Text(
                text       = projectName,
                color      = EdOrange,
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis,
                modifier   = Modifier.weight(1f)
            )

            // Busca global
            IconButton(onClick = onGlobalSearch) {
                Icon(Icons.Outlined.ManageSearch, null,
                    tint = EdTextSec, modifier = Modifier.size(20.dp))
            }

            // ── Botão ▶ único e inteligente ──────────
            // Adapta ao arquivo aberto + plugin instalado
            // Sempre visível — cinza quando sem ação disponível
            IconButton(onClick = {
                when {
                    pythonRunnerEnabled    -> onRunPython()
                    livePreviewEnabled     -> onPreview()
                    markdownPreviewEnabled -> onMarkdownPreview()
                    // Plugin não instalado para o tipo do arquivo
                    !pythonInstalled && currentExt == "py"   ->
                        Toast.makeText(context, "Instale o plugin Python Runner no Marketplace", Toast.LENGTH_SHORT).show()
                    !livePreviewInstalled && currentExt == "html" ->
                        Toast.makeText(context, "Instale o plugin Live Preview no Marketplace", Toast.LENGTH_SHORT).show()
                    !markdownInstalled && currentExt == "md" ->
                        Toast.makeText(context, "Instale o plugin Markdown Preview no Marketplace", Toast.LENGTH_SHORT).show()
                    // Arquivo sem plugin associado
                    else -> {}
                }
            }) {
                Icon(
                    Icons.Outlined.PlayCircle,
                    contentDescription = "Executar",
                    tint = when {
                        pythonRunnerEnabled || livePreviewEnabled || markdownPreviewEnabled ->
                            EdOrange  // ativo — plugin instalado + arquivo correto
                        currentExt in listOf("py", "html", "md") ->
                            EdTextSec // plugin não instalado — branco/cinza clicável
                        else ->
                            EdTextHint // arquivo sem suporte — cinza escuro
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            // Salvar
            IconButton(onClick = onSave) {
                Icon(
                    Icons.Outlined.Save,
                    contentDescription = "Salvar",
                    tint     = if (hasUnsaved) EdOrange else EdTextSec,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (tabs.isNotEmpty()) {
            Divider(thickness = 1.dp, color = EdBgDivider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                tabs.forEachIndexed { index, tab ->
                    EditorTabItem(
                        tab      = tab,
                        isActive = index == activeTab,
                        onClick  = { onTabClick(index) },
                        onClose  = { onTabClose(index) }
                    )
                }
            }
        }

        Divider(thickness = 1.dp, color = EdBgDivider)
    }
}

// ─────────────────────────────────────────────
// Item de aba individual
// ─────────────────────────────────────────────
@Composable
fun EditorTabItem(
    tab      : EditorTab,
    isActive : Boolean,
    onClick  : () -> Unit,
    onClose  : () -> Unit
) {
    val bgColor   = if (isActive) EdTabActive else Color.Transparent
    val textColor = if (isActive) EdTextPrim  else EdTextHint
    val indicator = if (isActive) EdOrange    else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .background(bgColor)
            .clickable { onClick() }
    ) {
        Row(
            modifier          = Modifier
                .fillMaxHeight()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = fileIcon(tab.fileName), fontSize = 11.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text       = tab.fileName,
                color      = textColor,
                fontSize   = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines   = 1
            )
            Spacer(modifier = Modifier.width(8.dp))

            if (tab.isModified) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(EdOrange)
                )
            } else {
                Icon(
                    imageVector        = Icons.Outlined.Close,
                    contentDescription = "Fechar",
                    tint               = EdTextHint,
                    modifier           = Modifier.size(14.dp).clickable { onClose() }
                )
            }
        }

        if (isActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(indicator)
                    .align(Alignment.BottomCenter)
            )
        }
    }
}
