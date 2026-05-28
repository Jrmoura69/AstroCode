@file:OptIn(ExperimentalMaterial3Api::class)

package com.ide.astrocode.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.Divider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import androidx.navigation.NavController
import com.ide.astrocode.data.loadProjects
import com.ide.astrocode.models.ProjectModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

// ─────────────────────────────────────────────
// Paleta
// ─────────────────────────────────────────────
private val BgDeep    = Color(0xFF0A0A0A)
private val BgCard    = Color(0xFF141414)
private val BgDivider = Color(0xFF1E1E1E)
private val Orange    = Color(0xFFFF6A00)
private val OrangeB   = Color(0xFFFF8C00)
private val TextPrim  = Color(0xFFEEEEEE)
private val TextSec   = Color(0xFF777777)
private val TextHint  = Color(0xFF444444)

// ─────────────────────────────────────────────
// Cor por tipo de projeto
// ─────────────────────────────────────────────
private fun projectColor(type: String): Color = when (type) {
    "Android"  -> Color(0xFF4FC3F7)
    "Node API" -> Color(0xFF81C784)
    "Python"   -> Color(0xFFFFB74D)
    "Website"  -> Color(0xFFCE93D8)
    else       -> Color(0xFF90A4AE)
}

// ─────────────────────────────────────────────
// Formatação de data
// ─────────────────────────────────────────────
private fun formatLastModified(timestamp: Long): String {
    val now     = Calendar.getInstance()
    val cal     = Calendar.getInstance().apply { timeInMillis = timestamp }
    val diffMs  = System.currentTimeMillis() - timestamp
    val diffDays = (diffMs / (1000L * 60 * 60 * 24)).toInt()

    val sameYear = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
    val sameDay  = cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)

    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val wasYesterday = cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                       cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)

    val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')

    return when {
        sameYear && sameDay -> "Hoje, $h:$m"
        wasYesterday        -> "Ontem, $h:$m"
        diffDays < 30       -> "Há $diffDays dias"
        else                -> {
            val months = diffDays / 30
            if (months == 1) "Há 1 mês" else "Há $months meses"
        }
    }
}

// ─────────────────────────────────────────────
// HomeScreen
// ─────────────────────────────────────────────
@Composable
fun HomeScreen(navController: NavController) {

    var showDialog      by remember { mutableStateOf(false) }
    var refreshKey      by remember { mutableStateOf(0) }
    var projects        by remember { mutableStateOf<List<ProjectModel>>(emptyList()) }
    var isLoading       by remember { mutableStateOf(true) }

    // Carrega projetos reais do disco
    LaunchedEffect(refreshKey) {
        isLoading = true
        projects  = withContext(Dispatchers.IO) { loadProjects() }
        isLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item { HomeHeader() }

            item {
                Spacer(modifier = Modifier.height(28.dp))
                NewProjectButton { showDialog = true }
            }

            item {
                Spacer(modifier = Modifier.height(36.dp))
                SectionLabel("Recentes")
            }

            when {
                isLoading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Orange, strokeWidth = 2.dp)
                    }
                }

                projects.isEmpty() -> item { EmptyState() }

                else -> items(projects.size) { i ->
                    Spacer(modifier = Modifier.height(if (i == 0) 14.dp else 10.dp))
                    ProjectCard(
                        project   = projects[i],
                        onOpen    = {
                            navController.navigate("editor/${Uri.encode(projects[i].path)}")
                        },
                        onDelete  = {
                            // Exclui a pasta do projeto e recarrega a lista
                            File(projects[i].path).deleteRecursively()
                            refreshKey++
                        },
                        onGitPush = {
                            // Placeholder — implementar integração Git futuramente
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(36.dp))
                SectionLabel("Ferramentas")
                Spacer(modifier = Modifier.height(14.dp))
                ToolsRow(navController)
            }
        }

        FloatingActionButton(
            onClick         = { showDialog = true },
            containerColor  = Orange,
            contentColor    = Color.White,
            shape           = CircleShape,
            modifier        = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Novo Projeto")
        }
    }

    if (showDialog) {
        NewProjectDialog(
            onDismiss = { createdPath ->
                showDialog = false
                if (createdPath != null) {
                    // Navega direto pro editor ao criar um projeto
                    navController.navigate("editor/${Uri.encode(createdPath)}")
                } else {
                    refreshKey++
                }
            }
        )
    }
}

// ─────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────
@Composable
fun HomeHeader() {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {

        Column {
            Text(
                text       = "Astro Code",
                color      = Orange,
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))

            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val greeting = when (hour) {
                in 0..4   -> "Boa madrugada"
                in 5..11  -> "Bom dia"
                in 12..17 -> "Boa tarde"
                else      -> "Boa noite"
            }

            Text(
                text     = "$greeting, Dev",
                color    = TextSec,
                fontSize = 14.sp
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(BgCard)
                .border(1.dp, BgDivider, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, null, tint = TextSec, modifier = Modifier.size(20.dp))
        }
    }
}

// ─────────────────────────────────────────────
// Botão principal de novo projeto
// ─────────────────────────────────────────────
@Composable
fun NewProjectButton(onClick: () -> Unit) {

    val interactionSource = remember { MutableInteractionSource() }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.03f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1200, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .scale(pulse)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(colors = listOf(Orange, OrangeB)))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(26.dp))
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column {
                Text("Novo Projeto",        color = Color.White,                    fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Comece do zero ou use um template", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            Icon(Icons.Default.ArrowForwardIos, null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
        }
    }
}

// ─────────────────────────────────────────────
// Label de seção
// ─────────────────────────────────────────────
@Composable
fun SectionLabel(text: String) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text          = text.uppercase(),
            color         = TextHint,
            fontSize      = 11.sp,
            fontWeight    = FontWeight.Bold,
            letterSpacing = 2.sp,
            fontFamily    = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.width(12.dp))

        Divider(
            modifier  = Modifier.weight(1f),
            thickness = 1.dp,
            color     = BgDivider
        )
    }
}

// ─────────────────────────────────────────────
// Card de projeto recente (com menu funcional)
// ─────────────────────────────────────────────
@Composable
fun ProjectCard(
    project   : ProjectModel,
    onOpen    : () -> Unit,
    onDelete  : () -> Unit,
    onGitPush : () -> Unit
) {
    val color = projectColor(project.type)

    // Estados do menu de três pontos
    var menuExpanded        by remember { mutableStateOf(false) }
    var showDeleteDialog    by remember { mutableStateOf(false) }
    var showGitDialog       by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        shape  = RoundedCornerShape(14.dp),
        onClick = { onOpen() }
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícone do projeto
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = project.icon,
                    contentDescription = project.type,
                    tint               = color,
                    modifier           = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Nome e metadados
            Column(modifier = Modifier.weight(1f)) {
                Text(project.name, color = TextPrim, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(project.language, color = TextSec, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text("  ·  ${formatLastModified(project.lastModified)}", color = TextHint, fontSize = 12.sp)
                }
            }

            // Três pontos com DropdownMenu
            Box {
                Icon(
                    imageVector        = Icons.Default.MoreVert,
                    contentDescription = "Opções",
                    tint               = TextHint,
                    modifier           = Modifier
                        .size(18.dp)
                        .clickable { menuExpanded = true }
                )

                DropdownMenu(
                    expanded        = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    // Opção: Subir no Git
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector        = Icons.Outlined.CloudUpload,
                                    contentDescription = null,
                                    tint               = TextSec,
                                    modifier           = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Subir no Git", color = TextSec, fontSize = 14.sp)
                            }
                        },
                        onClick = {
                            menuExpanded  = false
                            showGitDialog = true
                        }
                    )

                    Divider(color = BgDivider, thickness = 0.5.dp)

                    // Opção: Excluir
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector        = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint               = Color(0xFFFF5252),
                                    modifier           = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Excluir projeto", color = Color(0xFFFF5252), fontSize = 14.sp)
                            }
                        },
                        onClick = {
                            menuExpanded     = false
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    // ── Diálogo de confirmação de exclusão ──
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor   = Color(0xFF1C1C1C),
            title = {
                Text("Excluir projeto", color = TextPrim, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Text(
                    "Tem certeza que deseja excluir \"${project.name}\"?\nEssa ação não pode ser desfeita.",
                    color    = TextSec,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) {
                    Text("Excluir", color = Color(0xFFFF5252), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = TextSec)
                }
            }
        )
    }

    // ── Diálogo placeholder do Git ──
    if (showGitDialog) {
        AlertDialog(
            onDismissRequest = { showGitDialog = false },
            containerColor   = Color(0xFF1C1C1C),
            icon = {
                Icon(Icons.Outlined.CloudUpload, null, tint = Orange, modifier = Modifier.size(28.dp))
            },
            title = {
                Text("Subir no Git", color = TextPrim, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Text(
                    "A integração com Git estará disponível em breve.\nFique ligado nas próximas atualizações!",
                    color    = TextSec,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showGitDialog = false }) {
                    Text("Entendi", color = Orange)
                }
            }
        )
    }
}

// ─────────────────────────────────────────────
// Estado vazio
// ─────────────────────────────────────────────
@Composable
fun EmptyState() {
    Column(
        modifier              = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment   = Alignment.CenterHorizontally
    ) {
        Text("{ }",                    color = TextHint, fontSize = 40.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(14.dp))
        Text("Nenhum projeto ainda",    color = TextSec,  fontSize = 15.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Crie seu primeiro projeto acima", color = TextHint, fontSize = 13.sp)
    }
}

// ─────────────────────────────────────────────
// Ferramentas rápidas
// ─────────────────────────────────────────────
@Composable
fun ToolsRow(navController: NavController) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        ToolChip(Icons.Outlined.Terminal,   "Terminal", Modifier.weight(1f)) { navController.navigate("terminal") }
        ToolChip(Icons.Outlined.FolderOpen, "Arquivos", Modifier.weight(1f))
        ToolChip(
            icon     = Icons.Outlined.Extension,
            label    = "Plugins",
            modifier = Modifier.weight(1f),
            onClick  = { navController.navigate("plugins") }
        )
    }
}

@Composable
fun ToolChip(
    icon     : ImageVector,
    label    : String,
    modifier : Modifier = Modifier,
    onClick  : () -> Unit = {}
) {

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            icon,
            contentDescription = label,
            tint               = TextSec,
            modifier           = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text     = label,
            color    = TextSec,
            fontSize = 12.sp
        )
    }
}
