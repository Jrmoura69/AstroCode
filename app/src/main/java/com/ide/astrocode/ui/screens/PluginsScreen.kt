@file:OptIn(ExperimentalMaterial3Api::class)

package com.ide.astrocode.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ide.astrocode.plugins.PluginCatalog
import com.ide.astrocode.plugins.PluginManifest
import com.ide.astrocode.plugins.PluginManager
import com.ide.astrocode.plugins.PluginRepository
import com.ide.astrocode.plugins.PluginType
import kotlinx.coroutines.delay

private val BgDeep    = Color(0xFF0A0A0A)
private val BgCard    = Color(0xFF141414)
private val BgDivider = Color(0xFF1E1E1E)
private val Orange    = Color(0xFFFF6A00)
private val OrangeB   = Color(0xFFFF8C00)
private val TextPrim  = Color(0xFFEEEEEE)
private val TextSec   = Color(0xFF777777)
private val TextHint  = Color(0xFF444444)
private val Green     = Color(0xFF4CAF50)

private fun hexToColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor("#${hex.trimStart('#')}"))
} catch (e: Exception) { Orange }

// ─────────────────────────────────────────────
// Estado de carregamento
// ─────────────────────────────────────────────
private sealed class PluginsState {
    object Loading                                       : PluginsState()
    data class Success(val plugins: List<PluginManifest>) : PluginsState()
    data class Error(val message: String)                : PluginsState()
}

// ─────────────────────────────────────────────
// PluginsScreen principal
// ─────────────────────────────────────────────
@Composable
fun PluginsScreen(navController: NavController) {

    var state          by remember { mutableStateOf<PluginsState>(PluginsState.Loading) }
    var search         by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf<PluginType?>(null) }
    var installedIds   by remember { mutableStateOf(PluginManager.getInstalledIds()) }
    var toastMessage   by remember { mutableStateOf<String?>(null) }

    // Carrega plugins (local ou futuramente via API)
    LaunchedEffect(Unit) {
        state = PluginsState.Loading
        state = try {
            PluginsState.Success(PluginRepository.load())
        } catch (e: Exception) {
            PluginsState.Error("Não foi possível carregar os plugins.")
        }
    }

    val plugins = (state as? PluginsState.Success)?.plugins ?: emptyList()

    val filtered = remember(search, activeCategory, installedIds, state) {
        plugins.filter { plugin ->
            val matchCat    = activeCategory == null || plugin.type == activeCategory
            val matchSearch = search.isBlank() ||
                plugin.name.contains(search, ignoreCase = true) ||
                plugin.description.contains(search, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    val featured = remember(installedIds, state) {
        plugins.firstOrNull { it.featured && it.price > 0 && !installedIds.contains(it.id) }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2500)
            toastMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {

        LazyColumn(
            modifier       = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {

            // ── Header sempre visível ─────────────
            item {
                PluginsHeader(
                    installedCount     = installedIds.size,
                    totalCount         = plugins.size,
                    search             = search,
                    onSearchChange     = { search = it },
                    activeCategory     = activeCategory,
                    onCategorySelected = { cat ->
                        activeCategory = if (activeCategory == cat) null else cat
                    }
                )
            }

            // ── Estados ───────────────────────────
            when (val s = state) {

                is PluginsState.Loading -> {
                    // Skeleton de carregamento
                    items(5) { index ->
                        Spacer(Modifier.height(if (index == 0) 16.dp else 10.dp))
                        PluginCardSkeleton()
                    }
                }

                is PluginsState.Error -> {
                    item {
                        PluginsErrorState(
                            message = s.message,
                            onRetry = {
                                // Retry
                            }
                        )
                    }
                }

                is PluginsState.Success -> {

                    // Banner destaque
                    if (featured != null && activeCategory == null && search.isBlank()) {
                        item {
                            Spacer(Modifier.height(16.dp))
                            FeaturedBanner(
                                plugin = featured,
                                onBuy  = { toastMessage = "🔒 Abrindo pagamento para \"${featured.name}\"..." }
                            )
                        }
                    }

                    // Label da seção
                    item {
                        Spacer(Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                text          = if (activeCategory != null) activeCategory!!.label else "Todos os Plugins",
                                color         = TextHint,
                                fontSize      = 11.sp,
                                fontWeight    = FontWeight.Bold,
                                fontFamily    = FontFamily.Monospace,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text       = "${filtered.size} plugins",
                                color      = TextHint,
                                fontSize   = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    // Lista
                    if (filtered.isEmpty()) {
                        item { PluginsEmptyState() }
                    } else {
                        items(filtered, key = { it.id }) { plugin ->
                            PluginCard(
                                plugin      = plugin,
                                isInstalled = installedIds.contains(plugin.id),
                                onInstall   = {
                                    PluginManager.install(plugin.id)
                                    installedIds = PluginManager.getInstalledIds()
                                    toastMessage = "✓  \"${plugin.name}\" instalado!"
                                },
                                onUninstall = {
                                    PluginManager.uninstall(plugin.id)
                                    installedIds = PluginManager.getInstalledIds()
                                    toastMessage = "\"${plugin.name}\" removido."
                                },
                                onBuy = {
                                    toastMessage = "🔒 Abrindo pagamento para \"${plugin.name}\"..."
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // Toast
        AnimatedVisibility(
            visible  = toastMessage != null,
            enter    = fadeIn() + slideInVertically { it },
            exit     = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp)
        ) {
            Text(
                text       = toastMessage ?: "",
                color      = TextPrim,
                fontSize   = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier   = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Orange.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────
// Skeleton — card de carregamento animado
// ─────────────────────────────────────────────
@Composable
fun PluginCardSkeleton() {
    val shimmer by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue   = 0.3f,
        targetValue    = 0.7f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors   = CardDefaults.cardColors(containerColor = BgCard),
        shape    = RoundedCornerShape(16.dp),
        border   = androidx.compose.foundation.BorderStroke(1.dp, BgDivider)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                // Ícone placeholder
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = shimmer * 0.08f))
                )
                // Badge placeholder
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = shimmer * 0.08f))
                )
            }

            Spacer(Modifier.height(14.dp))

            // Nome placeholder
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = shimmer * 0.1f))
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = shimmer * 0.06f))
            )

            Spacer(Modifier.height(10.dp))

            // Descrição placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = shimmer * 0.06f))
            )
            Spacer(Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = shimmer * 0.06f))
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = BgDivider, thickness = 0.5.dp)
            Spacer(Modifier.height(12.dp))

            // Rodapé placeholder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = shimmer * 0.06f))
                )
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = shimmer * 0.08f))
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────
@Composable
fun PluginsHeader(
    installedCount    : Int,
    totalCount        : Int,
    search            : String,
    onSearchChange    : (String) -> Unit,
    activeCategory    : PluginType?,
    onCategorySelected: (PluginType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgDeep)
            .statusBarsPadding()
            .padding(top = 20.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text       = "Plugins",
                    color      = Orange,
                    fontSize   = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text       = "$installedCount instalado${if (installedCount != 1) "s" else ""}  ·  $totalCount disponíveis",
                    color      = TextHint,
                    fontSize   = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Icon(
                imageVector        = Icons.Outlined.Extension,
                contentDescription = null,
                tint               = TextHint,
                modifier           = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BgCard)
                .border(1.dp, BgDivider, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = TextHint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value         = search,
                onValueChange = onSearchChange,
                singleLine    = true,
                textStyle     = TextStyle(color = TextPrim, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                decorationBox = { inner ->
                    Box {
                        if (search.isEmpty()) Text("Buscar plugins...", color = TextHint, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        inner()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PluginType.entries.forEach { type ->
                val isActive = activeCategory == type
                Text(
                    text       = type.label,
                    color      = if (isActive) Orange else TextHint,
                    fontSize   = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = FontFamily.Monospace,
                    modifier   = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isActive) Orange.copy(alpha = 0.12f) else Color.Transparent)
                        .border(1.dp, if (isActive) Orange.copy(alpha = 0.4f) else BgDivider, RoundedCornerShape(8.dp))
                        .clickable { onCategorySelected(type) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = BgDivider, thickness = 0.5.dp, modifier = Modifier.padding(top = 12.dp))
    }
}

// ─────────────────────────────────────────────
// Featured banner
// ─────────────────────────────────────────────
@Composable
fun FeaturedBanner(plugin: PluginManifest, onBuy: () -> Unit) {
    val pluginColor = hexToColor(plugin.iconColorHex)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF111111), Color(0xFF1A0A00))))
            .border(1.dp, Orange.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Box(modifier = Modifier.align(Alignment.TopEnd).size(120.dp)
            .background(Brush.radialGradient(listOf(Orange.copy(alpha = 0.12f), Color.Transparent))))

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("★ DESTAQUE", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Orange).padding(horizontal = 8.dp, vertical = 3.dp))
                Spacer(Modifier.width(8.dp))
                Text("Plugin da semana", color = TextHint, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp))
                    .background(pluginColor.copy(alpha = 0.15f)).border(1.dp, pluginColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center) { Text(plugin.iconEmoji, fontSize = 24.sp) }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(plugin.name, color = TextPrim, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text(plugin.description, color = TextSec, fontSize = 12.sp, lineHeight = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("★", color = Color(0xFFFFB74D), fontSize = 13.sp)
                    Text(" ${plugin.rating}  ·  ${plugin.reviewCount} avaliações", color = TextHint, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                Button(onClick = onBuy, colors = ButtonDefaults.buttonColors(containerColor = Orange),
                    shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    Text("Comprar · R$ ${"%.2f".format(plugin.price).replace('.', ',')}",
                        color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Plugin card
// ─────────────────────────────────────────────
@Composable
fun PluginCard(plugin: PluginManifest, isInstalled: Boolean, onInstall: () -> Unit, onUninstall: () -> Unit, onBuy: () -> Unit) {
    val pluginColor = hexToColor(plugin.iconColorHex)
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BgDivider)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(pluginColor.copy(alpha = 0.12f)).border(1.dp, pluginColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center) { Text(plugin.iconEmoji, fontSize = 20.sp) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (plugin.official)                  PluginBadge("OFICIAL", Orange)
                    if (isInstalled)                      PluginBadge("✓ ATIVO", Green)
                    if (plugin.price > 0 && !isInstalled) PluginBadge("PRO", Color(0xFFFFB74D))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(plugin.name, color = TextPrim, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
            Text("por ${plugin.author}  ·  v${plugin.version}", color = TextHint, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(8.dp))
            Text(plugin.description, color = TextSec, fontSize = 12.sp, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = BgDivider, thickness = 0.5.dp)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("★", color = Color(0xFFFFB74D), fontSize = 12.sp)
                    Text(" ${plugin.rating}  (${plugin.reviewCount})", color = TextHint, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (plugin.price == 0.0)          PluginBadge("GRÁTIS", Green)
                    else if (!isInstalled)             PluginBadge("R$ ${"%.2f".format(plugin.price).replace('.', ',')}", Orange)
                    when {
                        isInstalled -> Text("Remover", color = Color(0xFFFF5252), fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).border(1.dp, Color(0xFFFF5252).copy(alpha = 0.4f), RoundedCornerShape(8.dp)).clickable { onUninstall() }.padding(horizontal = 12.dp, vertical = 6.dp))
                        plugin.price > 0 -> Text("Comprar", color = Color.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Brush.linearGradient(listOf(Orange, OrangeB))).clickable { onBuy() }.padding(horizontal = 14.dp, vertical = 7.dp))
                        else -> Text("Instalar", color = Orange, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Orange.copy(alpha = 0.12f)).border(1.dp, Orange.copy(alpha = 0.4f), RoundedCornerShape(8.dp)).clickable { onInstall() }.padding(horizontal = 14.dp, vertical = 7.dp))
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Badge
// ─────────────────────────────────────────────
@Composable
fun PluginBadge(label: String, color: Color) {
    Text(label, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace,
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 7.dp, vertical = 3.dp))
}

// ─────────────────────────────────────────────
// Estado vazio
// ─────────────────────────────────────────────
@Composable
fun PluginsEmptyState() {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("{ }", color = TextHint, fontSize = 36.sp, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(14.dp))
        Text("Nenhum plugin encontrado", color = TextSec, fontSize = 14.sp)
        Text("Tente outro termo ou categoria", color = TextHint, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

// ─────────────────────────────────────────────
// Estado de erro
// ─────────────────────────────────────────────
@Composable
fun PluginsErrorState(message: String, onRetry: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("⚠", color = Color(0xFFFF5252), fontSize = 36.sp)
        Spacer(Modifier.height(14.dp))
        Text(message, color = TextSec, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        Text("Tentar novamente", color = Orange, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Orange.copy(alpha = 0.12f))
                .border(1.dp, Orange.copy(alpha = 0.4f), RoundedCornerShape(8.dp)).clickable { onRetry() }.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}
