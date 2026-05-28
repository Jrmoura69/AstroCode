package com.ide.astrocode.ui.editor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ide.astrocode.plugins.PluginManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.draw.clip

// ─────────────────────────────────────────────
// Tela de boas-vindas (sem arquivo aberto)
// ─────────────────────────────────────────────
@Composable
fun EditorWelcome(
    projectName  : String,
    onOpenDrawer : () -> Unit
) {
    Column(
        modifier            = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text       = "</>",
            color      = EdTextHint,
            fontSize   = 48.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = projectName, color = EdTextPrim, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Abra um arquivo para começar a editar", color = EdTextSec, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(
            onClick = onOpenDrawer,
            colors  = ButtonDefaults.outlinedButtonColors(contentColor = EdOrange),
            border  = androidx.compose.foundation.BorderStroke(1.dp, EdOrange.copy(alpha = 0.5f))
        ) {
            Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Explorar arquivos", fontSize = 14.sp)
        }

        // Hello Astro Plugin — mostra banner se instalado
        if (PluginManager.isInstalled("hello-astro")) {
            Spacer(modifier = Modifier.height(28.dp))
            HelloAstroBanner()
        }
    }
}

// ─────────────────────────────────────────────
// Banner do plugin Hello Astro
// ─────────────────────────────────────────────
@Composable
fun HelloAstroBanner() {
    Column(
        modifier = Modifier
            .padding(horizontal = 32.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141414))
            .border(1.dp, EdOrange.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "★", color = EdOrange, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text       = "Hello Astro ativo!",
            color      = EdTextPrim,
            fontSize   = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text       = "Seu primeiro plugin está funcionando.",
            color      = EdTextSec,
            fontSize   = 12.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

// ─────────────────────────────────────────────
// Placeholder (arquivo sem suporte de edição)
// ─────────────────────────────────────────────
@Composable
fun EditorPlaceholder(tab: EditorTab) {
    Column(
        modifier            = Modifier.fillMaxSize().background(EdBgDeep),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = fileIcon(tab.fileName), fontSize = 40.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = tab.fileName, color = EdTextPrim, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = tab.filePath, color = EdTextHint, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Selecione um arquivo no explorador", color = EdTextSec, fontSize = 13.sp)
    }
}
