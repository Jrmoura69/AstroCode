package com.ide.astrocode

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ide.astrocode.models.ProjectModel
import com.ide.astrocode.ui.screens.EditorScreen
import com.ide.astrocode.ui.screens.HomeScreen
import com.ide.astrocode.ui.screens.StartupScreen
import com.ide.astrocode.ui.screens.PluginsScreen
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite que o app controle as insets (necessário pro imePadding funcionar)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {

            val prefs = remember {
                getSharedPreferences("astrocode_prefs", Context.MODE_PRIVATE)
            }

            var showSplash by remember { mutableStateOf(true) }
            var onboardingDone by remember {
                mutableStateOf(prefs.getBoolean("onboarding_done", false))
            }

            // Tempo da Splash — 2s é suficiente
            LaunchedEffect(Unit) {
                delay(2000)
                showSplash = false
            }

            // Splash
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SplashScreen()
            }

            // Startup Screen
            AnimatedVisibility(
                visible = !showSplash && !onboardingDone,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                StartupScreen(onFinish = {
                    prefs.edit().putBoolean("onboarding_done", true).apply()
                    onboardingDone = true
                })
            }

            // Home + Editor com NavHost
            AnimatedVisibility(
                visible = onboardingDone && !showSplash,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                val navController = rememberNavController()

                NavHost(
                    navController    = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(navController = navController)
                    }

                    composable("editor/{path}") { backStack ->
                        val path    = Uri.decode(backStack.arguments?.getString("path") ?: "")
                        val file    = File(path)
                        val project = ProjectModel(
                            name         = file.name,
                            path         = path,
                            type         = "Project",
                            language     = "",
                            icon         = Icons.Outlined.Code,
                            lastModified = file.lastModified()
                        )
                        EditorScreen(
                            project = project,
                            onBack  = { navController.popBackStack() }
                        )
                    }
                       composable("plugins") {
        PluginsScreen(navController = navController)
    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {

    val infiniteTransition = rememberInfiniteTransition()

    // Pulsação da logo
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Rotação das barras
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 5000,
                easing = LinearEasing
            )
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {

        // Barras girando
        Box(
            modifier = Modifier
                .size(350.dp)
                .rotate(rotation)
        ) {

            repeat(6) { index ->

                Box(
                    modifier = Modifier
                        .offset(
                            x = (120 * cos(Math.toRadians((index * 60).toDouble()))).dp,
                            y = (120 * sin(Math.toRadians((index * 60).toDouble()))).dp
                        )
                        .size(
                            width = 80.dp,
                            height = 6.dp
                        )
                        .background(
                            Color(0xFFFF6A00),
                            shape = CircleShape
                        )
                )
            }
        }

        // Logo central
        Text(
            text = "ASTRO",
            color = Color.White,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.scale(scale)
        )
    }
}