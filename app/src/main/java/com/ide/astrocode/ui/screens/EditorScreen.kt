@file:OptIn(ExperimentalMaterial3Api::class)

package com.ide.astrocode.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ide.astrocode.models.ProjectModel
import com.ide.astrocode.plugins.PluginManager
import com.ide.astrocode.ui.editor.*
import com.ide.astrocode.ui.terminal.TerminalBottomSheet
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────
// EditorScreen — composable principal
// Componentes divididos em ui/editor/:
//   EditorColors.kt   — paleta
//   EditorModels.kt   — EditorTab, FileNode, etc.
//   EditorTopBar.kt   — TopBar + TabItem
//   EditorDrawer.kt   — Drawer + diálogos
//   FileTree.kt       — FileTreeView + NodeItem
//   EditorWelcome.kt  — Welcome + Placeholder
// ─────────────────────────────────────────────
@Composable
fun EditorScreen(
    project : ProjectModel,
    onBack  : () -> Unit
) {
    val drawerState    = rememberDrawerState(DrawerValue.Closed)
    val scope          = rememberCoroutineScope()

    var tabs           by remember { mutableStateOf(listOf<EditorTab>()) }
    var activeTab      by remember { mutableStateOf(0) }
    var saveAction     by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }

    var showTerminal        by remember { mutableStateOf(false) }
    var showPreview         by remember { mutableStateOf(false) }

    // ── Plugin: Live Preview ──
    val livePreviewInstalled by remember { derivedStateOf { PluginManager.isInstalled("live-preview") } }
    val livePreviewEnabled   by remember(tabs, activeTab) {
        derivedStateOf {
            livePreviewInstalled &&
            tabs.getOrNull(activeTab)?.fileName?.endsWith(".html") == true
        }
    }

    BackHandler {
        when {
            showTerminal        -> showTerminal = false
            drawerState.isOpen  -> scope.launch { drawerState.close() }
            else                -> showExitDialog = true
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor   = Color(0xFF1A1A1A),
            title = { Text("Fechar projeto", color = Color(0xFFEEEEEE), fontWeight = FontWeight.SemiBold) },
            text  = {
                Text(
                    "Deseja fechar \"${project.name}\"?\nAlterações não salvas serão perdidas.",
                    color = Color(0xFF777777), fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showExitDialog = false; onBack() }) {
                    Text("Fechar", color = Color(0xFFFF6A00), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Cancelar", color = Color(0xFF777777))
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState   = drawerState,
        drawerContent = {
            EditorDrawer(
                project           = project,
                onCloseProject    = { showExitDialog = true },
                onTerminalRequest = {
                    scope.launch { drawerState.close() }
                    showTerminal = true
                },
                onFileClick = { tab ->
                    saveAction?.invoke()
                    val existing = tabs.indexOfFirst { it.filePath == tab.filePath }
                    if (existing != -1) activeTab = existing
                    else { tabs = tabs + tab; activeTab = tabs.lastIndex }
                    scope.launch { drawerState.close() }
                }
            )
        },
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Scaffold(
                containerColor = EdBgDeep,
                topBar = {
                    EditorTopBar(
                        projectName            = project.name,
                        tabs                   = tabs,
                        activeTab              = activeTab,
                        onMenuClick            = { scope.launch { drawerState.open() } },
                        onTabClick             = { newIndex ->
                            if (newIndex != activeTab) {
                                saveAction?.invoke()
                                activeTab = newIndex
                            }
                        },
                        onTabClose             = { index ->
                            if (index == activeTab) saveAction?.invoke()
                            tabs = tabs.toMutableList().also { it.removeAt(index) }
                            if (activeTab >= tabs.size) activeTab = (tabs.size - 1).coerceAtLeast(0)
                        },
                        onSave                 = {
                            saveAction?.invoke()
                            tabs = tabs.toMutableList().also { list ->
                                if (activeTab < list.size)
                                    list[activeTab] = list[activeTab].copy(isModified = false)
                            }
                        },
                        hasUnsaved             = tabs.getOrNull(activeTab)?.isModified == true,
                        currentExt             = tabs.getOrNull(activeTab)?.fileName
                                                     ?.substringAfterLast(".", "") ?: "",
                        livePreviewInstalled   = livePreviewInstalled,
                        livePreviewEnabled     = livePreviewEnabled,
                        onPreview              = { showPreview = true },
                        onRunPython            = {
                            saveAction?.invoke()
                            tabs = tabs.toMutableList().also { list ->
                                if (activeTab < list.size)
                                    list[activeTab] = list[activeTab].copy(isModified = false)
                            }
                            val filePath = tabs.getOrNull(activeTab)?.filePath ?: ""
                            showTerminal = true
                        },
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(EdBgDeep)
                ) {
                    if (tabs.isEmpty()) {
                        EditorWelcome(
                            projectName  = project.name,
                            onOpenDrawer = { scope.launch { drawerState.open() } }
                        )
                    } else {
                        key(tabs[activeTab].filePath) {
                            com.ide.astrocode.ui.editor.AstroCodeEditor(
                                filePath    = tabs[activeTab].filePath,
                                onSaveReady = { action -> saveAction = action },
                                onModified  = {
                                    tabs = tabs.toMutableList().also { list ->
                                        if (activeTab < list.size)
                                            list[activeTab] = list[activeTab].copy(isModified = true)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // ── Overlays (Terminal, Preview, Busca) ──
            if (showTerminal) {
                TerminalBottomSheet(
                    startPath = project.path,
                    onDismiss = {
                        showTerminal = false
                    }
                )
            }


            if (showPreview) {
                LivePreviewSheet(
                    filePath  = tabs.getOrNull(activeTab)?.filePath ?: "",
                    onDismiss = { showPreview = false }
                )
            }
        }
    }
}
