package com.ide.astrocode.ui.screens

import android.webkit.WebView
import android.webkit.WebSettings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

private val PreviewBg      = Color(0xFF0A0A0A)
private val PreviewCard    = Color(0xFF141414)
private val PreviewDivider = Color(0xFF1E1E1E)
private val PreviewOrange  = Color(0xFFFF6A00)
private val PreviewText    = Color(0xFFEEEEEE)
private val PreviewHint    = Color(0xFF555555)

@Composable
fun LivePreviewSheet(
    filePath  : String,
    onDismiss : () -> Unit
) {
    // Cada incremento força recarregamento com limpeza de cache
    var refreshKey by remember { mutableStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(refreshKey) {
        webViewRef?.let { wv ->
            // Limpa cache do disco e memória antes de recarregar
            // Garante que CSS/JS editados sejam relidos do disco
            wv.clearCache(true)
            wv.reload()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(PreviewBg)
                .clickable(enabled = false) {}
        ) {

            // ── Header ───────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PreviewCard)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◈", color = PreviewOrange, fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text       = "Live Preview",
                            color      = PreviewText,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text       = File(filePath).name,
                            color      = PreviewHint,
                            fontSize   = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E1E))
                            .clickable {
                                // refreshKey++ dispara o LaunchedEffect
                                // que limpa cache e recarrega
                                refreshKey++
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Refresh, null, tint = PreviewHint, modifier = Modifier.size(18.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E1E))
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Close, null, tint = PreviewHint, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(PreviewDivider))

            // ── WebView ──────────────────────────────
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.apply {
                            javaScriptEnabled           = true
                            domStorageEnabled           = true
                            loadWithOverviewMode        = true
                            useWideViewPort             = true
                            builtInZoomControls         = true
                            displayZoomControls         = false
                            // Nunca usa cache — sempre lê do disco
                            cacheMode                   = WebSettings.LOAD_NO_CACHE
                            // Permite carregar CSS/JS relativos via file://
                            allowFileAccess             = true
                            @Suppress("SetJavaScriptEnabled")
                            allowFileAccessFromFileURLs = true
                        }
                        webViewRef = this
                        // Carrega o HTML diretamente do disco
                        // O WebView resolve paths relativos automaticamente
                        loadUrl("file://$filePath")
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        }
    }
}
