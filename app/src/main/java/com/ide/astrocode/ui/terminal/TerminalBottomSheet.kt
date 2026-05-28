@file:OptIn(ExperimentalMaterial3Api::class)

package com.ide.astrocode.ui.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TerminalBottomSheet(
    startPath: String,
    onDismiss: () -> Unit,
    viewModel: TerminalViewModel = viewModel()
) {
    // CORRIGIDO: O context agora está aqui dentro, onde o Compose aceita!
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        // Envia o caminho e o contexto para criar os scripts internos
        viewModel.initTerminal(startPath, context)
    }

    LaunchedEffect(viewModel.lines.size) {
        if (viewModel.lines.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.lines.lastIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF1E1E1E),
        dragHandle = null,
        windowInsets = WindowInsets(0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .imePadding()
        ) {
            // Top Bar do Terminal
            Row(
                modifier = Modifier.fillMaxWidth().height(38.dp).background(Color(0xFF252526)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(12.dp))
                Text("TERMINAL INTERNO", color = Color(0xFF888888), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.weight(1f))
                
                IconButton(onClick = { viewModel.forceStop() }) {
                    Icon(Icons.Outlined.Stop, "Parar", tint = Color(0xFFF44747), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, "Fechar", tint = Color(0xFF888888), modifier = Modifier.size(16.dp))
                }
            }

            // Área de Logs do Histórico
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 12.dp)
            ) {
                items(viewModel.lines.size) { index ->
                    val line = viewModel.lines[index]
                    if (line.type == TerminalLineType.COMMAND) {
                        PromptLabel(path = viewModel.directoryPrompt)
                    }
                    TerminalLineRow(line)
                }
            }

            HorizontalDivider(color = Color(0xFF2D2D2D))

            // Campo Ativo Inferior para Digitação
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PromptLabel(path = viewModel.directoryPrompt, compact = true)
                Spacer(Modifier.width(6.dp))

                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = TextStyle(color = Color(0xFFE3E3E3), fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    cursorBrush = SolidColor(Color(0xFFFF6A00)),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (input.isNotBlank()) {
                            viewModel.executeCommand(input)
                            input = ""
                        }
                    }),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PromptLabel(path: String, compact: Boolean = false) {
    val folderName = path.substringAfterLast("/")
    Text(
        text = buildAnnotatedString {
            if (!compact) {
                withStyle(SpanStyle(color = Color(0xFF4EC9B0), fontWeight = FontWeight.Bold)) { append("➜ ") }
            }
            withStyle(SpanStyle(color = Color(0xFF569CD6), fontWeight = FontWeight.Bold)) { append(folderName) }
            withStyle(SpanStyle(color = Color(0xFFFF6A00), fontWeight = FontWeight.Bold)) { append(" $") }
        },
        fontSize = 13.sp,
        fontFamily = FontFamily.Monospace
    )
}

@Composable
private fun TerminalLineRow(line: TerminalLine) {
    val color = when (line.type) {
        TerminalLineType.SYSTEM -> Color(0xFF6A9955)
        TerminalLineType.COMMAND -> Color(0xFFFFFFFF)
        TerminalLineType.STDOUT -> Color(0xFFCCCCCC)
        TerminalLineType.STDERR -> Color(0xFFF44747)
    }
    Text(
        text = line.text,
        color = color,
        fontSize = 13.sp,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(vertical = 1.dp)
    )
}
