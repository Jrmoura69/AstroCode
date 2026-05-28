package com.ide.astrocode.ui.screens

import android.os.Environment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import java.io.File

// ─────────────────────────────────────────────
// Definição das categorias e templates
// ─────────────────────────────────────────────
internal fun makeCategories(): List<ProjectCategory> {

    val d = "\$" // usado para gerar $ em strings de código

    return listOf(

        // ── MOBILE ────────────────────────────
        ProjectCategory(
            id = "mobile",
            label = "Mobile",
            icon = Icons.Outlined.PhoneAndroid,
            color = Color(0xFF4FC3F7),
            templates = listOf(

                TemplateItem(
                    id = "kotlin",
                    name = "Android Kotlin",
                    description = "Activity + Manifest + Gradle",
                    files = listOf("MainActivity.kt", "AndroidManifest.xml", "build.gradle.kts")
                ) { name ->
                    val pkg = "com.example.${name.lowercase().replace(" ", "")}"
                    val path = pkg.replace('.', '/')
                    listOf(
                        GeneratedFile(
                            "app/src/main/java/$path/MainActivity.kt",
                            "package $pkg\n\nimport androidx.appcompat.app.AppCompatActivity\nimport android.os.Bundle\n\nclass MainActivity : AppCompatActivity() {\n    override fun onCreate(savedInstanceState: Bundle?) {\n        super.onCreate(savedInstanceState)\n        setContentView(R.layout.activity_main)\n    }\n}\n"
                        ),
                        GeneratedFile(
                            "app/src/main/AndroidManifest.xml",
                            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n    <application\n        android:label=\"$name\"\n        android:theme=\"@style/Theme.AppCompat\">\n        <activity\n            android:name=\".MainActivity\"\n            android:exported=\"true\">\n            <intent-filter>\n                <action android:name=\"android.intent.action.MAIN\" />\n                <category android:name=\"android.intent.category.LAUNCHER\" />\n            </intent-filter>\n        </activity>\n    </application>\n</manifest>\n"
                        ),
                        GeneratedFile(
                            "app/build.gradle.kts",
                            "plugins {\n    id(\"com.android.application\")\n    id(\"org.jetbrains.kotlin.android\")\n}\n\nandroid {\n    compileSdk = 34\n    defaultConfig {\n        applicationId = \"$pkg\"\n        minSdk = 24\n        targetSdk = 34\n        versionCode = 1\n        versionName = \"1.0\"\n    }\n}\n\ndependencies {\n    implementation(\"androidx.appcompat:appcompat:1.6.1\")\n    implementation(\"com.google.android.material:material:1.11.0\")\n}\n"
                        )
                    )
                },

                TemplateItem(
                    id = "java",
                    name = "Android Java",
                    description = "Activity + Manifest + Gradle",
                    files = listOf("MainActivity.java", "AndroidManifest.xml", "build.gradle")
                ) { name ->
                    val pkg = "com.example.${name.lowercase().replace(" ", "")}"
                    val path = pkg.replace('.', '/')
                    listOf(
                        GeneratedFile(
                            "app/src/main/java/$path/MainActivity.java",
                            "package $pkg;\n\nimport androidx.appcompat.app.AppCompatActivity;\nimport android.os.Bundle;\n\npublic class MainActivity extends AppCompatActivity {\n    @Override\n    protected void onCreate(Bundle savedInstanceState) {\n        super.onCreate(savedInstanceState);\n        setContentView(R.layout.activity_main);\n    }\n}\n"
                        ),
                        GeneratedFile(
                            "app/src/main/AndroidManifest.xml",
                            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n    <application\n        android:label=\"$name\"\n        android:theme=\"@style/Theme.AppCompat\">\n        <activity\n            android:name=\".MainActivity\"\n            android:exported=\"true\">\n            <intent-filter>\n                <action android:name=\"android.intent.action.MAIN\" />\n                <category android:name=\"android.intent.category.LAUNCHER\" />\n            </intent-filter>\n        </activity>\n    </application>\n</manifest>\n"
                        ),
                        GeneratedFile(
                            "app/build.gradle",
                            "plugins {\n    id 'com.android.application'\n}\n\nandroid {\n    compileSdk 34\n    defaultConfig {\n        applicationId \"$pkg\"\n        minSdk 24\n        targetSdk 34\n    }\n}\n\ndependencies {\n    implementation 'androidx.appcompat:appcompat:1.6.1'\n    implementation 'com.google.android.material:material:1.11.0'\n}\n"
                        )
                    )
                },

                TemplateItem(
                    id = "compose",
                    name = "Jetpack Compose",
                    description = "Compose + Theme + Manifest",
                    files = listOf("MainActivity.kt", "Theme.kt", "AndroidManifest.xml", "build.gradle.kts")
                ) { name ->
                    val pkg = "com.example.${name.lowercase().replace(" ", "")}"
                    val cls = name.replace(" ", "")
                    val path = pkg.replace('.', '/')
                    listOf(
                        GeneratedFile(
                            "app/src/main/java/$path/MainActivity.kt",
                            "package $pkg\n\nimport android.os.Bundle\nimport androidx.activity.ComponentActivity\nimport androidx.activity.compose.setContent\nimport androidx.compose.material3.MaterialTheme\nimport androidx.compose.material3.Surface\nimport androidx.compose.material3.Text\nimport androidx.compose.runtime.Composable\nimport ${pkg}.ui.theme.${cls}Theme\n\nclass MainActivity : ComponentActivity() {\n    override fun onCreate(savedInstanceState: Bundle?) {\n        super.onCreate(savedInstanceState)\n        setContent {\n            ${cls}Theme {\n                Surface(color = MaterialTheme.colorScheme.background) {\n                    Greeting(\"Android\")\n                }\n            }\n        }\n    }\n}\n\n@Composable\nfun Greeting(name: String) {\n    Text(text = \"Olá, ${d}name!\")\n}\n"
                        ),
                        GeneratedFile(
                            "app/src/main/java/$path/ui/theme/Theme.kt",
                            "package ${pkg}.ui.theme\n\nimport androidx.compose.material3.MaterialTheme\nimport androidx.compose.material3.darkColorScheme\nimport androidx.compose.runtime.Composable\nimport androidx.compose.ui.graphics.Color\n\nprivate val DarkColorScheme = darkColorScheme(\n    primary = Color(0xFFFF6A00),\n    background = Color(0xFF0A0A0A)\n)\n\n@Composable\nfun ${cls}Theme(content: @Composable () -> Unit) {\n    MaterialTheme(colorScheme = DarkColorScheme, content = content)\n}\n"
                        ),
                        GeneratedFile(
                            "app/src/main/AndroidManifest.xml",
                            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n    <application\n        android:label=\"$name\"\n        android:theme=\"@style/Theme.AppCompat\">\n        <activity\n            android:name=\".MainActivity\"\n            android:exported=\"true\">\n            <intent-filter>\n                <action android:name=\"android.intent.action.MAIN\" />\n                <category android:name=\"android.intent.category.LAUNCHER\" />\n            </intent-filter>\n        </activity>\n    </application>\n</manifest>\n"
                        ),
                        GeneratedFile(
                            "app/build.gradle.kts",
                            "plugins {\n    id(\"com.android.application\")\n    id(\"org.jetbrains.kotlin.android\")\n}\n\nandroid {\n    compileSdk = 34\n    defaultConfig {\n        applicationId = \"$pkg\"\n        minSdk = 24\n        targetSdk = 34\n    }\n    buildFeatures { compose = true }\n    composeOptions { kotlinCompilerExtensionVersion = \"1.5.10\" }\n}\n\ndependencies {\n    implementation(platform(\"androidx.compose:compose-bom:2024.02.00\"))\n    implementation(\"androidx.compose.ui:ui\")\n    implementation(\"androidx.compose.material3:material3\")\n    implementation(\"androidx.activity:activity-compose:1.8.2\")\n}\n"
                        )
                    )
                }
            )
        ),

        // ── WEB ───────────────────────────────
        ProjectCategory(
            id = "web",
            label = "Web",
            icon = Icons.Outlined.Language,
            color = Color(0xFF81C784),
            templates = listOf(

                TemplateItem(
                    id = "html_full",
                    name = "HTML + CSS + JS",
                    description = "index.html, style.css, script.js",
                    files = listOf("index.html", "style.css", "script.js")
                ) { name ->
                    listOf(
                        GeneratedFile(
                            "index.html",
                            "<!DOCTYPE html>\n<html lang=\"pt-BR\">\n<head>\n    <meta charset=\"UTF-8\">\n    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n    <title>$name</title>\n    <link rel=\"stylesheet\" href=\"style.css\">\n</head>\n<body>\n    <h1>$name</h1>\n    <p>Bem-vindo ao seu projeto!</p>\n    <script src=\"script.js\"></script>\n</body>\n</html>\n"
                        ),
                        GeneratedFile(
                            "style.css",
                            "* { margin: 0; padding: 0; box-sizing: border-box; }\n\nbody {\n    font-family: sans-serif;\n    background: #0a0a0a;\n    color: #eeeeee;\n    display: flex;\n    flex-direction: column;\n    align-items: center;\n    justify-content: center;\n    min-height: 100vh;\n}\n\nh1 { color: #ff6a00; font-size: 2rem; margin-bottom: 12px; }\n"
                        ),
                        GeneratedFile(
                            "script.js",
                            "// $name\n\ndocument.addEventListener('DOMContentLoaded', () => {\n    console.log('$name carregado!');\n});\n"
                        )
                    )
                },

                TemplateItem(
                    id = "html_simple",
                    name = "HTML Simples",
                    description = "Apenas index.html",
                    files = listOf("index.html")
                ) { name ->
                    listOf(
                        GeneratedFile(
                            "index.html",
                            "<!DOCTYPE html>\n<html lang=\"pt-BR\">\n<head>\n    <meta charset=\"UTF-8\">\n    <title>$name</title>\n    <style>\n        body { font-family: sans-serif; background: #0a0a0a; color: #eee; display: flex; align-items: center; justify-content: center; height: 100vh; margin: 0; }\n        h1 { color: #ff6a00; }\n    </style>\n</head>\n<body>\n    <h1>$name</h1>\n</body>\n</html>\n"
                        )
                    )
                }
            )
        ),

        // ── SCRIPT ────────────────────────────
        ProjectCategory(
            id = "script",
            label = "Script",
            icon = Icons.Outlined.Terminal,
            color = Color(0xFFFFB74D),
            templates = listOf(

                TemplateItem(
                    id = "python",
                    name = "Python",
                    description = "main.py pronto para rodar",
                    files = listOf("main.py")
                ) { name ->
                    listOf(
                        GeneratedFile(
                            "main.py",
                            "# $name\n\ndef main():\n    print(\"$name - iniciado!\")\n\nif __name__ == \"__main__\":\n    main()\n"
                        )
                    )
                },

                TemplateItem(
                    id = "shell",
                    name = "Shell Script",
                    description = "script.sh executável",
                    files = listOf("script.sh")
                ) { name ->
                    listOf(
                        GeneratedFile(
                            "script.sh",
                            "#!/bin/bash\n# $name\n\necho \"$name - iniciado!\"\n"
                        )
                    )
                },

                TemplateItem(
                    id = "lua",
                    name = "Lua",
                    description = "main.lua script básico",
                    files = listOf("main.lua")
                ) { name ->
                    listOf(
                        GeneratedFile(
                            "main.lua",
                            "-- $name\n\nprint(\"$name - iniciado!\")\n"
                        )
                    )
                }
            )
        )
    )
}

// ─────────────────────────────────────────────
// Criação dos arquivos no armazenamento
// ─────────────────────────────────────────────
fun createProjectFiles(projectName: String, template: TemplateItem): String? {
    return try {
        val root = File(Environment.getExternalStorageDirectory(), "AstroCode/$projectName")
        template.generate(projectName).forEach { generated ->
            val file = File(root, generated.relativePath)
            file.parentFile?.mkdirs()
            file.writeText(generated.content)
        }
        root.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
