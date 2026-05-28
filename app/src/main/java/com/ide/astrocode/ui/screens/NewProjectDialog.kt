@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)


package com.ide.astrocode.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// ─────────────────────────────────────────────
// Dialog principal
// ─────────────────────────────────────────────
@Composable
fun NewProjectDialog(
    onDismiss: (createdPath: String?) -> Unit,
    onProjectCreated: (path: String) -> Unit = {}
) {
    val categories = remember { makeCategories() }

    var step             by remember { mutableStateOf(DialogStep.CATEGORY) }
    var selectedCategory by remember { mutableStateOf<ProjectCategory?>(null) }
    var selectedTemplate by remember { mutableStateOf<TemplateItem?>(null) }
    var projectName      by remember { mutableStateOf("") }
    var creating         by remember { mutableStateOf(false) }
    var errorMsg         by remember { mutableStateOf("") }

    Dialog(onDismissRequest = { onDismiss(null) }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DlgBg)
                .padding(24.dp)
        ) {

            // Cabeçalho com botão voltar
            ProjDialogHeader(step = step, category = selectedCategory) {
                when (step) {
                    DialogStep.TEMPLATE -> { step = DialogStep.CATEGORY; selectedTemplate = null }
                    DialogStep.NAME     -> { step = DialogStep.TEMPLATE }
                    else                -> onDismiss(null)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Conteúdo animado por etapa
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 3 }) togetherWith
                    (fadeOut() + slideOutHorizontally { -it / 3 })
                }
            ) { currentStep ->
                when (currentStep) {
                    DialogStep.CATEGORY -> ProjCategoryStep(categories) { cat ->
                        selectedCategory = cat
                        step = DialogStep.TEMPLATE
                    }
                    DialogStep.TEMPLATE -> ProjTemplateStep(
                        category = selectedCategory!!,
                        selected = selectedTemplate,
                        onSelect = { selectedTemplate = it }
                    )
                    DialogStep.NAME -> ProjNameStep(
                        projectName = projectName,
                        onNameChange = { projectName = it; errorMsg = "" },
                        template = selectedTemplate!!,
                        category = selectedCategory!!,
                        errorMsg = errorMsg
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botões Cancelar / Próximo / Criar
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                OutlinedButton(
                    onClick = { onDismiss(null) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DlgSec)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        when (step) {
                            DialogStep.CATEGORY -> {}
                            DialogStep.TEMPLATE -> {
                                if (selectedTemplate != null) step = DialogStep.NAME
                            }
                            DialogStep.NAME -> {
                                if (projectName.isBlank()) {
                                    errorMsg = "Digite um nome para o projeto"
                                    return@Button
                                }
                                creating = true
                                val path = createProjectFiles(projectName, selectedTemplate!!)
                                creating = false
                                if (path != null) {
                                    onProjectCreated(path)
                                    onDismiss(path)
                                } else {
                                    errorMsg = "Erro ao criar os arquivos"
                                }
                            }
                        }
                    },
                    enabled = when (step) {
                        DialogStep.CATEGORY -> false
                        DialogStep.TEMPLATE -> selectedTemplate != null
                        DialogStep.NAME     -> projectName.isNotBlank() && !creating
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DlgOrange,
                        disabledContainerColor = DlgOrange.copy(alpha = 0.25f)
                    )
                ) {
                    if (creating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (step == DialogStep.NAME) "Criar" else "Próximo",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Cabeçalho com breadcrumb e botão voltar
// ─────────────────────────────────────────────
@Composable
fun ProjDialogHeader(
    step: DialogStep,
    category: ProjectCategory?,
    onBack: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (step != DialogStep.CATEGORY) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.ArrowBack, null, tint = DlgSec, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column {
            Text(
                text = when (step) {
                    DialogStep.CATEGORY -> "Novo Projeto"
                    DialogStep.TEMPLATE -> category?.label ?: ""
                    DialogStep.NAME     -> "Detalhes"
                },
                color = DlgPrim,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = when (step) {
                    DialogStep.CATEGORY -> "Escolha a categoria"
                    DialogStep.TEMPLATE -> "Escolha o template"
                    DialogStep.NAME     -> "Nome do projeto"
                },
                color = DlgSec,
                fontSize = 13.sp
            )
        }
    }
}
