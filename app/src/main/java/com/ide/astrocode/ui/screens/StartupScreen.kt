package com.ide.astrocode.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch
import com.ide.astrocode.core.permissions.PermissionManager

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StartupScreen(onFinish: () -> Unit) { // ← recebe o callback de navegação

    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black,
                        Color(0xFF101010),
                        Color(0xFF1A1A1A)
                    )
                )
            )
    ) {

        HorizontalPager(state = pagerState) { page ->
            when (page) {
                0 -> WelcomePage()
                1 -> PermissionsPage()
                2 -> DownloadPage()
            }
        }

        // DOTS
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            repeat(3) { index ->

                val selected = pagerState.currentPage == index

                val width by animateDpAsState(
                    targetValue = if (selected) 28.dp else 10.dp,
                    label = ""
                )

                Box(
                    modifier = Modifier
                        .height(10.dp)
                        .width(width)
                        .background(
                            if (selected) Color(0xFFFF6A00) else Color.DarkGray,
                            CircleShape
                        )
                )
            }
        }

        FloatingActionButton(
            onClick = {
                coroutineScope.launch {
                    if (pagerState.currentPage < 2) {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    } else {
                        onFinish() // ← navega para o Home
                    }
                }
            },
            containerColor = Color(0xFFFF6A00),
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {

            Icon(
                imageVector =
                if (pagerState.currentPage == 2)
                    Icons.Default.Check
                else
                    Icons.Default.ArrowForward,
                contentDescription = null
            )
        }
    }
}

@Composable
fun WelcomePage() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "AstroCode",
            color = Color.White,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Aprenda, construa e execute projetos Android diretamente no seu celular.",
            color = Color.Gray,
            fontSize = 18.sp
        )
    }
}

@Composable
fun PermissionsPage() {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var filesEnabled by remember { mutableStateOf(false) }
    var installEnabled by remember { mutableStateOf(false) }
    var overlayEnabled by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(false) }

    fun refreshPermissions() {
        filesEnabled = try {
            PermissionManager.hasFileAccess()
        } catch (_: Exception) { false }

        installEnabled = try {
            PermissionManager.canInstallApks(context)
        } catch (_: Exception) { false }

        overlayEnabled = try {
            PermissionManager.canDrawOverlay(context)
        } catch (_: Exception) { false }

        notificationsEnabled = try {
            PermissionManager.hasNotificationPermission(context)
        } catch (_: Exception) { false }
    }

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "Permissões",
            color = Color.White,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Configure o AstroCode para funcionar corretamente.",
            color = Color.Gray,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        PermissionSwitchCard(
            icon = Icons.Default.FolderOpen,
            title = "Gerenciar Arquivos",
            description = "Acesso total ao armazenamento.",
            checked = filesEnabled
        ) {
            PermissionManager.openFilesPermission(context)
        }

        Spacer(modifier = Modifier.height(16.dp))

        PermissionSwitchCard(
            icon = Icons.Default.Notifications,
            title = "Notificações",
            description = "Alertas e progresso de builds.",
            checked = notificationsEnabled
        ) {
            PermissionManager.openNotificationPermission(context)
        }

        Spacer(modifier = Modifier.height(16.dp))

        PermissionSwitchCard(
            icon = Icons.Default.InstallMobile,
            title = "Instalar APKs",
            description = "Permitir instalação de aplicativos.",
            checked = installEnabled
        ) {
            PermissionManager.openInstallApkPermission(context)
        }

        Spacer(modifier = Modifier.height(16.dp))

        PermissionSwitchCard(
            icon = Icons.Default.Settings,
            title = "Sobrepor Apps",
            description = "Janelas sobre outros aplicativos.",
            checked = overlayEnabled
        ) {
            PermissionManager.openOverlayPermission(context)
        }
    }
}

@Composable
fun DownloadPage() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "Downloads",
            color = Color.White,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Baixe os componentes necessários.",
            color = Color.Gray,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        DownloadCard(Icons.Default.Build, "Android SDK", "120 MB")
        Spacer(modifier = Modifier.height(16.dp))
        DownloadCard(Icons.Default.InstallMobile, "Build Tools", "60 MB")
        Spacer(modifier = Modifier.height(16.dp))
        DownloadCard(Icons.Default.Settings, "Platform Tools", "15 MB")
    }
}

@Composable
fun PermissionSwitchCard(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onClick: () -> Unit
) {

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(title, color = Color.White, fontSize = 20.sp)

                Spacer(modifier = Modifier.height(4.dp))

                Text(description, color = Color.Gray, fontSize = 14.sp)
            }

            Switch(
                checked = checked,
                onCheckedChange = { onClick() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFFFF6A00),
                    uncheckedThumbColor = Color.Gray,
                    uncheckedTrackColor = Color.DarkGray
                )
            )
        }
    }
}

@Composable
fun DownloadCard(icon: ImageVector, title: String, size: String) {

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(title, color = Color.White, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(size, color = Color.Gray)
                }
            }

            CircularProgressIndicator(
                progress = 0.68f,
                color = Color(0xFFFF6A00)
            )
        }
    }
}
