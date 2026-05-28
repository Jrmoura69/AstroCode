package com.ide.astrocode.ui.editor

import androidx.compose.ui.text.input.TextFieldValue

// ─────────────────────────────────────────────
// Histórico — Desfazer / Refazer
// ─────────────────────────────────────────────
class EditorHistory {

    private val stack = mutableListOf<TextFieldValue>()
    private var index = -1

    fun push(value: TextFieldValue) {
        // Remove tudo à frente do índice atual ao digitar algo novo
        if (index < stack.lastIndex) stack.subList(index + 1, stack.size).clear()
        // Só adiciona se o texto mudou (ignora mudanças de cursor)
        if (stack.isEmpty() || stack.last().text != value.text) {
            stack.add(value)
            if (stack.size > 100) stack.removeAt(0) else index++
        }
    }

    fun undo(): TextFieldValue? = if (index > 0) stack[--index] else null

    fun redo(): TextFieldValue? = if (index < stack.lastIndex) stack[++index] else null

    val canUndo get() = index > 0
    val canRedo get() = index < stack.lastIndex
}
