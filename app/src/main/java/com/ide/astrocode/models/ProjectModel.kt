package com.ide.astrocode.models

import androidx.compose.ui.graphics.vector.ImageVector

data class ProjectModel(
    val name: String,
    val path: String,
    val type: String,
    val language: String,
    val icon: ImageVector,
    val lastModified: Long
)
