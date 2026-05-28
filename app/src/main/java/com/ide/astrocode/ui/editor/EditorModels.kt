package com.ide.astrocode.ui.editor

import java.io.File

// ─────────────────────────────────────────────
// Modelos de dados do editor
// ─────────────────────────────────────────────

data class EditorTab(
    val fileName  : String,
    val filePath  : String,
    val isModified: Boolean = false
)

data class FileNode(
    val name        : String,
    val path        : String,
    val isDirectory : Boolean,
    val children    : List<FileNode> = emptyList()
)

val IGNORED_DIRS = setOf(
    ".git", ".gradle", ".idea", "build", "__pycache__",
    "node_modules", ".dart_tool", ".flutter-plugins"
)

fun fileIcon(name: String): String = when {
    name.endsWith(".kt")   -> "🟣"
    name.endsWith(".java") -> "☕"
    name.endsWith(".html") -> "🌐"
    name.endsWith(".css")  -> "🎨"
    name.endsWith(".js")   -> "🟡"
    name.endsWith(".py")   -> "🐍"
    name.endsWith(".json") -> "📋"
    name.endsWith(".xml")  -> "📄"
    name.endsWith(".md")   -> "📝"
    else                   -> "📄"
}

fun buildFileTree(dir: File): List<FileNode> {
    val entries = dir.listFiles() ?: return emptyList()
    return entries
        .filter { it.name !in IGNORED_DIRS }
        .sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
        .map { file ->
            FileNode(
                name        = file.name,
                path        = file.absolutePath,
                isDirectory = file.isDirectory,
                children    = if (file.isDirectory) buildFileTree(file) else emptyList()
            )
        }
}

fun flattenTree(nodes: List<FileNode>, expandedPaths: Set<String>): List<FileNode> {
    val result = mutableListOf<FileNode>()
    nodes.forEach { node ->
        result.add(node)
        if (node.isDirectory && node.path in expandedPaths) {
            result.addAll(flattenTree(node.children, expandedPaths))
        }
    }
    return result
}

// ─────────────────────────────────────────────
// Ações do file tree
// ─────────────────────────────────────────────
sealed class FileTreeAction {
    data class CreateFile  (val parentPath: String) : FileTreeAction()
    data class CreateFolder(val parentPath: String) : FileTreeAction()
    data class Rename      (val node: FileNode)     : FileTreeAction()
    data class Delete      (val node: FileNode)     : FileTreeAction()
}

// ─────────────────────────────────────────────
// Diálogos de gerenciamento de arquivos
// ─────────────────────────────────────────────
sealed class FileDialog {
    data class Create(val parentPath: String, val isFolder: Boolean) : FileDialog()
    data class Rename(val node: FileNode)                            : FileDialog()
    data class Delete(val node: FileNode)                            : FileDialog()
}
