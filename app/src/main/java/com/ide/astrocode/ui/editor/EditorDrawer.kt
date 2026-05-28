package com.ide.astrocode.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ide.astrocode.models.ProjectModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class DrawerSection { FILES, SETTINGS }

// ─────────────────────────────────────────────
// Drawer lateral com explorador de arquivos
// ─────────────────────────────────────────────
@Composable
fun EditorDrawer(
    project           : ProjectModel,
    onFileClick       : (EditorTab) -> Unit,
    onCloseProject    : () -> Unit,
    onTerminalRequest : () -> Unit
) {
    var section      by remember { mutableStateOf(DrawerSection.FILES) }
    var nodes        by remember { mutableStateOf<List<FileNode>>(emptyList()) }
    var isLoading    by remember { mutableStateOf(true) }
    var refreshKey   by remember { mutableStateOf(0) }
    var activeDialog by remember { mutableStateOf<FileDialog?>(null) }
    val scope        = rememberCoroutineScope()

    LaunchedEffect(project.path, refreshKey) {
        isLoading = true
        nodes     = withContext(Dispatchers.IO) { buildFileTree(File(project.path)) }
        isLoading = false
    }

    // ── Diálogos ──────────────────────────────────────────────────────────
    when (val dialog = activeDialog) {

        is FileDialog.Create -> {
            var name by remember { mutableStateOf("") }
            val hint = if (dialog.isFolder) "nome-da-pasta" else "arquivo.kt"
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor   = Color(0xFF1A1A1A),
                title = {
                    Text(if (dialog.isFolder) "Nova Pasta" else "Novo Arquivo",
                        color = EdTextPrim, fontWeight = FontWeight.SemiBold)
                },
                text = {
                    BasicTextField(
                        value = name, onValueChange = { name = it }, singleLine = true,
                        textStyle = TextStyle(color = EdTextPrim, fontSize = 14.sp, fontFamily = FontFamily.Monospace),
                        decorationBox = { inner ->
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0A0A0A)).padding(12.dp)) {
                                if (name.isEmpty()) Text(hint, color = EdTextHint, fontSize = 14.sp, fontFamily = FontFamily.Monospace)
                                inner()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = name.isNotBlank(),
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                val target = File(dialog.parentPath, name.trim())
                                if (dialog.isFolder) target.mkdirs() else target.createNewFile()
                                withContext(Dispatchers.Main) { activeDialog = null; refreshKey++ }
                            }
                        }
                    ) { Text("Criar", color = EdOrange, fontWeight = FontWeight.SemiBold) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("Cancelar", color = EdTextSec) }
                }
            )
        }

        is FileDialog.Rename -> {
            var newName by remember { mutableStateOf(dialog.node.name) }
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor   = Color(0xFF1A1A1A),
                title = { Text("Renomear", color = EdTextPrim, fontWeight = FontWeight.SemiBold) },
                text = {
                    BasicTextField(
                        value = newName, onValueChange = { newName = it }, singleLine = true,
                        textStyle = TextStyle(color = EdTextPrim, fontSize = 14.sp, fontFamily = FontFamily.Monospace),
                        decorationBox = { inner ->
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0A0A0A)).padding(12.dp)) { inner() }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = newName.isNotBlank() && newName != dialog.node.name,
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                File(dialog.node.path).renameTo(File(File(dialog.node.path).parent, newName.trim()))
                                withContext(Dispatchers.Main) { activeDialog = null; refreshKey++ }
                            }
                        }
                    ) { Text("Renomear", color = EdOrange, fontWeight = FontWeight.SemiBold) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("Cancelar", color = EdTextSec) }
                }
            )
        }

        is FileDialog.Delete -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor   = Color(0xFF1A1A1A),
                title = { Text("Deletar", color = EdTextPrim, fontWeight = FontWeight.SemiBold) },
                text  = {
                    Text(
                        "Deletar \"${dialog.node.name}\"?" +
                        if (dialog.node.isDirectory) "\n\nTodas as subpastas e arquivos serão removidos." else "",
                        color = EdTextSec, fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch(Dispatchers.IO) {
                            File(dialog.node.path).deleteRecursively()
                            withContext(Dispatchers.Main) { activeDialog = null; refreshKey++ }
                        }
                    }) { Text("Deletar", color = Color(0xFFFF5252), fontWeight = FontWeight.SemiBold) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("Cancelar", color = EdTextSec) }
                }
            )
        }

        null -> {}
    }

    ModalDrawerSheet(drawerContainerColor = EdDrawerBg, modifier = Modifier.width(300.dp)) {
        Row(modifier = Modifier.fillMaxSize().statusBarsPadding()) {

            // ── Sidebar de ícones ──────────────────────────
            Column(
                modifier            = Modifier.width(52.dp).fillMaxHeight().background(Color(0xFF0A0A0A)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                DrawerIconButton(Icons.Outlined.FolderOpen, "Arquivos",
                    isSelected = section == DrawerSection.FILES,
                    tint = if (section == DrawerSection.FILES) EdOrange else EdTextHint
                ) { section = DrawerSection.FILES }
                Spacer(modifier = Modifier.height(4.dp))
                DrawerIconButton(Icons.Outlined.Terminal, "Terminal", tint = EdTextHint) { onTerminalRequest() }
                Spacer(modifier = Modifier.height(4.dp))
                DrawerIconButton(Icons.Outlined.Settings, "Config",
                    isSelected = section == DrawerSection.SETTINGS,
                    tint = if (section == DrawerSection.SETTINGS) EdOrange else EdTextHint
                ) { section = DrawerSection.SETTINGS }
                Spacer(modifier = Modifier.weight(1f))
                DrawerIconButton(Icons.Outlined.FolderOff, "Fechar", tint = Color(0xFFCF6679)) { onCloseProject() }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(EdBgDivider))

            // ── Conteúdo da seção ──────────────────────────
            Column(modifier = Modifier.fillMaxSize()) {

                Row(
                    modifier          = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (section) {
                            DrawerSection.FILES    -> project.name
                            DrawerSection.SETTINGS -> "Configurações"
                        },
                        color = EdTextPrim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (section == DrawerSection.FILES) {
                        var showAddMenu by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { showAddMenu = true }) {
                                Icon(Icons.Outlined.Add, null, tint = EdTextHint, modifier = Modifier.size(20.dp))
                            }
                            DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                                Box(modifier = Modifier.background(Color(0xFF1E1E1E))) {
                                    Column {
                                        DropdownMenuItem(
                                            text = { Text("Novo Arquivo", color = EdTextPrim, fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
                                            leadingIcon = { Icon(Icons.Outlined.InsertDriveFile, null, tint = EdTextSec, modifier = Modifier.size(16.dp)) },
                                            onClick = { showAddMenu = false; activeDialog = FileDialog.Create(project.path, false) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Nova Pasta", color = EdTextPrim, fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
                                            leadingIcon = { Icon(Icons.Outlined.CreateNewFolder, null, tint = EdTextSec, modifier = Modifier.size(16.dp)) },
                                            onClick = { showAddMenu = false; activeDialog = FileDialog.Create(project.path, true) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Divider(thickness = 1.dp, color = EdBgDivider)

                when (section) {
                    DrawerSection.FILES -> when {
                        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = EdOrange, strokeWidth = 2.dp)
                        }
                        nodes.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Pasta vazia", color = EdTextHint, fontSize = 13.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Use o + para criar um arquivo", color = EdTextHint, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                        else -> FileTreeView(
                            nodes       = nodes,
                            onFileClick = onFileClick,
                            onAction    = { action ->
                                when (action) {
                                    is FileTreeAction.CreateFile   -> activeDialog = FileDialog.Create(action.parentPath, false)
                                    is FileTreeAction.CreateFolder -> activeDialog = FileDialog.Create(action.parentPath, true)
                                    is FileTreeAction.Rename       -> activeDialog = FileDialog.Rename(action.node)
                                    is FileTreeAction.Delete       -> activeDialog = FileDialog.Delete(action.node)
                                }
                            }
                        )
                    }
                    DrawerSection.SETTINGS -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Settings, null, tint = EdTextHint, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Configurações", color = EdTextSec, fontSize = 14.sp)
                            Text("Em breve", color = EdTextHint, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Botão de ícone da sidebar do drawer
// ─────────────────────────────────────────────
@Composable
fun DrawerIconButton(
    icon       : ImageVector,
    label      : String,
    isSelected : Boolean = false,
    tint       : Color,
    onClick    : () -> Unit
) {
    Column(
        modifier            = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) EdOrange.copy(alpha = 0.10f) else Color.Transparent)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
    }
}
