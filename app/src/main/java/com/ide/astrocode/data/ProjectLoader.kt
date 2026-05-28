package com.ide.astrocode.data

import android.os.Environment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.ui.graphics.vector.ImageVector
import com.ide.astrocode.models.ProjectModel
import java.io.File

fun loadProjects(): List<ProjectModel> {

    val root = File(
        Environment.getExternalStorageDirectory(),
        "AstroCode"
    )

    if (!root.exists()) return emptyList()

    return root.listFiles()
        ?.filter { it.isDirectory }
        ?.map { folder ->
            val type = detectProjectType(folder)
            ProjectModel(
                name         = folder.name,
                path         = folder.absolutePath,
                type         = type,
                language     = getLanguage(type),
                icon         = getProjectIcon(type),
                lastModified = folder.lastModified()
            )
        }
        ?.sortedByDescending { it.lastModified }
        ?: emptyList()
}

fun detectProjectType(folder: File): String = when {
    File(folder, "build.gradle").exists()    -> "Android"
    File(folder, "package.json").exists()    -> "Node API"
    File(folder, "requirements.txt").exists() -> "Python"
    File(folder, "index.html").exists()      -> "Website"
    else                                     -> "Project"
}

fun getLanguage(type: String): String = when (type) {
    "Android"  -> "Kotlin"
    "Node API" -> "JavaScript"
    "Python"   -> "Python"
    "Website"  -> "HTML"
    else       -> "Project"
}

fun getProjectIcon(type: String): ImageVector = when (type) {
    "Android"  -> Icons.Outlined.Android
    "Node API" -> Icons.Outlined.Storage
    "Python"   -> Icons.Outlined.Code
    "Website"  -> Icons.Outlined.Language
    else       -> Icons.Outlined.Code
}
