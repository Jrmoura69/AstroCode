package com.ide.astrocode.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// ─────────────────────────────────────────────
// Auto-close de pares de caracteres
// ─────────────────────────────────────────────
private val CLOSE_PAIRS = mapOf(
    '{' to '}',
    '(' to ')',
    '[' to ']',
    '"' to '"',
    '\'' to '\''
)

private fun applyAutoClose(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
    val oldText = old.text
    val newText = new.text
    val cursor  = new.selection.start

    // Só age quando exatamente 1 char foi inserido
    if (newText.length != oldText.length + 1 || cursor <= 0) return new

    val inserted = newText[cursor - 1]
    val closing  = CLOSE_PAIRS[inserted] ?: return new

    // Não duplica se já tem o fechamento na frente
    val nextChar = newText.getOrNull(cursor)
    if (nextChar == closing) return new

    // Insere o fechamento e mantém o cursor entre os dois
    val result = newText.substring(0, cursor) + closing + newText.substring(cursor)
    return TextFieldValue(text = result, selection = TextRange(cursor))
}

// ─────────────────────────────────────────────
// Auto-indent ao quebrar linha
// ─────────────────────────────────────────────
private fun applyAutoIndent(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
    val oldText = old.text
    val newText = new.text
    val cursor  = new.selection.start

    // Detecta quebra de linha
    if (newText.length != oldText.length + 1) return new
    if (cursor <= 0 || newText[cursor - 1] != '\n') return new

    // Pega a linha anterior e extrai a indentação (espaços/tabs no início)
    val lineStart = oldText.lastIndexOf('\n', cursor - 2) + 1
    val prevLine  = oldText.substring(lineStart, cursor - 1)
    val indent    = prevLine.takeWhile { it == ' ' || it == '\t' }

    // Se a linha anterior termina com '{', adiciona +4 espaços
    val extraIndent = if (prevLine.trimEnd().endsWith('{')) "    " else ""
    val totalIndent = indent + extraIndent

    if (totalIndent.isEmpty()) return new

    val result = newText.substring(0, cursor) + totalIndent + newText.substring(cursor)
    return TextFieldValue(text = result, selection = TextRange(cursor + totalIndent.length))
}

// ─────────────────────────────────────────────
// Composable principal do editor
// ─────────────────────────────────────────────
@Composable
fun AstroCodeEditor(
    filePath    : String,
    onSaveReady : (saveAction: () -> Unit) -> Unit = {},
    onModified  : () -> Unit = {}
) {
    val ext            = remember(filePath) { File(filePath).extension }
    var loading        by remember { mutableStateOf(true) }
    var textFieldValue by remember { mutableStateOf(TextFieldValue()) }
    val history        = remember { EditorHistory() }
    val scope          = rememberCoroutineScope()
    var highlightJob   by remember { mutableStateOf<Job?>(null) }

    // ── Configurações do editor ──
    var fontSize  by remember { mutableStateOf(13f) }   // ajustável via pinch/slider
    var wordWrap  by remember { mutableStateOf(false) }  // toggle na toolbar

    var showSearch  by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val searchFocus = remember { FocusRequester() }

    // Helper: roda highlight em background e atualiza o estado
    fun reHighlight(text: String, query: String, onDone: (TextFieldValue) -> Unit) {
        scope.launch {
            val annotated = withContext(Dispatchers.Default) { highlight(text, ext, query) }
            if (isActive) onDone(TextFieldValue(annotatedString = annotated))
        }
    }

    // Lê o arquivo do disco
    LaunchedEffect(filePath) {
        loading = true
        val raw = withContext(Dispatchers.IO) {
            try { File(filePath).readText() } catch (e: Exception) { "" }
        }

        val annotated = withContext(Dispatchers.Default) { highlight(raw, ext) }
        val initial   = TextFieldValue(annotatedString = annotated)

        textFieldValue = initial
        history.push(initial)
        loading = false
    }

    // Expõe ação de salvar para o EditorScreen
    LaunchedEffect(filePath) {
        onSaveReady {
            try {
                File(filePath).writeText(textFieldValue.text)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (loading) {
        Box(
            modifier         = Modifier
                .fillMaxSize()
                .background(BgEditor),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = ColorOrange,
                strokeWidth = 2.dp
            )
        }
        return
    }

    val vertScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgEditor)
            .imePadding()
    ) {

        // ── Barra de busca ──
        if (showSearch) {
            LaunchedEffect(Unit) {
                searchFocus.requestFocus()
            }

            EditorSearchBar(
                query = searchQuery,
                onQuery = {
                    searchQuery = it

                    scope.launch {
                        val annotated = withContext(Dispatchers.Default) {
                            highlight(textFieldValue.text, ext, it)
                        }
                        textFieldValue = textFieldValue.copy(annotatedString = annotated)
                    }
                },
                resultCount = if (searchQuery.isBlank()) {
                    0
                } else {
                    Regex(
                        Regex.escape(searchQuery),
                        RegexOption.IGNORE_CASE
                    ).findAll(textFieldValue.text).count()
                },
                onClose = {
                    showSearch = false
                    searchQuery = ""

                    scope.launch {
                        val annotated = withContext(Dispatchers.Default) {
                            highlight(textFieldValue.text, ext, "")
                        }
                        textFieldValue = textFieldValue.copy(annotatedString = annotated)
                    }
                },
                focusReq = searchFocus
            )
        }

        // ── Área de código ──
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        fontSize = (fontSize * zoom).coerceIn(10f, 24f)
                    }
                }
        ) {
            val lineCount = remember(textFieldValue.text) {
                textFieldValue.text.count { it == '\n' } + 1
            }

            // ── Números de linha ──
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .fillMaxHeight()
                    .background(BgLineNum)
                    .verticalScroll(vertScroll)
                    .padding(top = 12.dp, bottom = 12.dp, end = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(lineCount) { i ->
                        Text(
                            text       = "${i + 1}",
                            color      = ColorLineNum,
                            fontSize   = fontSize.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = (fontSize * 1.6f).sp
                        )
                    }
                }
            }

            // Divisor
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(ColorDivider))

            // ── Editor — com word wrap opcional ──
            BasicTextField(
                value         = textFieldValue,
                onValueChange = { rawValue ->
                    var processed = applyAutoClose(textFieldValue, rawValue)
                    processed     = applyAutoIndent(textFieldValue, processed)
                    if (processed.text != textFieldValue.text) onModified()
                    textFieldValue = processed
                    history.push(processed)
                    highlightJob?.cancel()
                    highlightJob = scope.launch {
                        val annotated = withContext(Dispatchers.Default) {
                            highlight(processed.text, ext, searchQuery)
                        }
                        if (isActive) textFieldValue = processed.copy(annotatedString = annotated)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(vertScroll)
                    .then(if (!wordWrap) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                textStyle = TextStyle(
                    color      = ColorText,
                    fontSize   = fontSize.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = (fontSize * 1.6f).sp
                ),
                cursorBrush = SolidColor(ColorOrange)
            )
        }

        // ── Barra de atalhos ──
        Divider(color = ColorDivider, thickness = 1.dp)

        EditorToolBar(
            canUndo    = history.canUndo,
            canRedo    = history.canRedo,
            showSearch = showSearch,
            wordWrap   = wordWrap,
            fontSize   = fontSize,
            onUndo = {
                history.undo()?.let { prev ->
                    textFieldValue = prev
                    scope.launch {
                        val annotated = withContext(Dispatchers.Default) { highlight(prev.text, ext, searchQuery) }
                        textFieldValue = prev.copy(annotatedString = annotated)
                    }
                }
            },
            onRedo = {
                history.redo()?.let { next ->
                    textFieldValue = next
                    scope.launch {
                        val annotated = withContext(Dispatchers.Default) { highlight(next.text, ext, searchQuery) }
                        textFieldValue = next.copy(annotatedString = annotated)
                    }
                }
            },
            onSearch = {
                showSearch = !showSearch
                if (!showSearch) {
                    searchQuery = ""
                    scope.launch {
                        val annotated = withContext(Dispatchers.Default) { highlight(textFieldValue.text, ext, "") }
                        textFieldValue = textFieldValue.copy(annotatedString = annotated)
                    }
                }
            },
            onWordWrapToggle = { wordWrap = !wordWrap },
            onFontSizeChange = { fontSize = it },
            onInsert = { snippet ->
                val cur     = textFieldValue.selection.start.coerceAtLeast(0)
                val text    = textFieldValue.text
                val newText = text.substring(0, cur) + snippet + text.substring(cur)
                val newPos  = cur + snippet.length
                val base    = TextFieldValue(text = newText, selection = TextRange(newPos))
                textFieldValue = base
                history.push(base)
                scope.launch {
                    val annotated = withContext(Dispatchers.Default) { highlight(newText, ext, searchQuery) }
                    textFieldValue = base.copy(annotatedString = annotated)
                }
            }
        )
    }
}