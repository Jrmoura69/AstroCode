package com.ide.astrocode.ui.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─────────────────────────────────────────────
// Árvore de arquivos do projeto
// ─────────────────────────────────────────────
@Composable
fun FileTreeView(
    nodes       : List<FileNode>,
    onFileClick : (EditorTab) -> Unit,
    onAction    : (FileTreeAction) -> Unit = {}
) {
    val expanded = remember { mutableStateOf(setOf<String>()) }

    LazyColumn(
        modifier       = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        fun renderNodes(list: List<FileNode>, depth: Int) {
            list.forEach { node ->
                item(key = node.path) {
                    FileTreeNodeItem(
                        node        = node,
                        depth       = depth,
                        isExpanded  = node.path in expanded.value,
                        onToggle    = {
                            expanded.value = if (node.path in expanded.value)
                                expanded.value - node.path
                            else
                                expanded.value + node.path
                        },
                        onFileClick = onFileClick,
                        onAction    = onAction
                    )
                }
                if (node.isDirectory && node.path in expanded.value) {
                    renderNodes(node.children, depth + 1)
                }
            }
        }
        renderNodes(nodes, depth = 0)
    }
}

// ─────────────────────────────────────────────
// Item da árvore com long press → menu
// ─────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileTreeNodeItem(
    node        : FileNode,
    depth       : Int,
    isExpanded  : Boolean,
    onToggle    : () -> Unit,
    onFileClick : (EditorTab) -> Unit,
    onAction    : (FileTreeAction) -> Unit = {}
) {
    val chevronRotation by animateFloatAsState(
        targetValue   = if (isExpanded) 90f else 0f,
        animationSpec = tween(150),
        label         = "chevron"
    )
    var showMenu by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick     = {
                        if (node.isDirectory) onToggle()
                        else onFileClick(EditorTab(fileName = node.name, filePath = node.path))
                    },
                    onLongClick = { showMenu = true }
                )
                .padding(start = (18 + depth * 14).dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (node.isDirectory) {
                Icon(Icons.Outlined.ChevronRight, null,
                    tint = EdTextHint, modifier = Modifier.size(16.dp).rotate(chevronRotation))
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    if (isExpanded) Icons.Outlined.FolderOpen else Icons.Outlined.Folder,
                    null, tint = EdOrange.copy(alpha = 0.8f), modifier = Modifier.size(16.dp)
                )
            } else {
                Spacer(modifier = Modifier.width(20.dp))
                Text(text = fileIcon(node.name), fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text       = node.name,
                color      = if (node.isDirectory) EdTextPrim else EdTextSec,
                fontSize   = 13.sp,
                fontFamily = FontFamily.Monospace,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis,
                modifier   = Modifier.weight(1f)
            )
        }

        // Menu contextual (long press)
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            Box(modifier = Modifier.background(Color(0xFF1E1E1E))) {
                Column {
                    if (node.isDirectory) {
                        DropdownMenuItem(
                            text = { Text("Novo Arquivo", color = EdTextPrim, fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
                            leadingIcon = { Icon(Icons.Outlined.InsertDriveFile, null, tint = EdTextSec, modifier = Modifier.size(16.dp)) },
                            onClick = { showMenu = false; onAction(FileTreeAction.CreateFile(node.path)) }
                        )
                        DropdownMenuItem(
                            text = { Text("Nova Pasta", color = EdTextPrim, fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
                            leadingIcon = { Icon(Icons.Outlined.CreateNewFolder, null, tint = EdTextSec, modifier = Modifier.size(16.dp)) },
                            onClick = { showMenu = false; onAction(FileTreeAction.CreateFolder(node.path)) }
                        )
                        Divider(color = Color(0xFF2A2A2A), thickness = 0.5.dp)
                    }
                    DropdownMenuItem(
                        text = { Text("Renomear", color = EdTextPrim, fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
                        leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = EdTextSec, modifier = Modifier.size(16.dp)) },
                        onClick = { showMenu = false; onAction(FileTreeAction.Rename(node)) }
                    )
                    DropdownMenuItem(
                        text = { Text("Deletar", color = Color(0xFFFF5252), fontSize = 13.sp, fontFamily = FontFamily.Monospace) },
                        leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp)) },
                        onClick = { showMenu = false; onAction(FileTreeAction.Delete(node)) }
                    )
                }
            }
        }
    }
}
