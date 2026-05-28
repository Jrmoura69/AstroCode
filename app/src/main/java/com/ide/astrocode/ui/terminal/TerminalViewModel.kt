package com.ide.astrocode.ui.terminal

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class TerminalViewModel : ViewModel() {
    private val engine = TerminalEngine()

    val lines = mutableStateListOf<TerminalLine>()
    var directoryPrompt by mutableStateOf("")
        private set

    // Guarda o contexto apenas para os comandos built-in que precisam de filesDir
    private var appContext: Context? = null

    fun initTerminal(baseDir: String, context: Context) {
        if (lines.isNotEmpty()) return // Previne duplicar sessões na rotação de tela

        appContext = context.applicationContext
        directoryPrompt = baseDir
        lines.add(TerminalLine("AstroIDE Terminal v2.6 (Automação Ativa)", TerminalLineType.SYSTEM))

        viewModelScope.launch {
            engine.outputFlow.collect { terminalLine ->
                lines.add(terminalLine)
                directoryPrompt = engine.currentDirectory
            }
        }

        // Não precisamos mais de scripts externos — os comandos são interceptados no Kotlin.
        // Apenas iniciamos o shell normalmente, sem injetar PATH de scripts.
        engine.startTerminal(baseDir, "")
    }

    fun executeCommand(cmd: String) {
        val trimmed = cmd.trim()
        if (trimmed.isEmpty()) return

        // --- Comandos built-in interceptados antes de chegar ao shell ---
        when {
            trimmed.equals("clear", ignoreCase = true) -> {
                lines.clear()
                return
            }

            trimmed.equals("sysinfo", ignoreCase = true) -> {
                lines.add(TerminalLine(trimmed, TerminalLineType.COMMAND))
                runBuiltInSysInfo()
                return
            }

            trimmed.equals("init-project", ignoreCase = true) -> {
                lines.add(TerminalLine(trimmed, TerminalLineType.COMMAND))
                runBuiltInInitProject()
                return
            }
        }

        // Qualquer outro comando vai direto para o shell
        lines.add(TerminalLine(trimmed, TerminalLineType.COMMAND))
        engine.sendCommand(cmd)
    }

    // -------------------------------------------------------------------------
    // Comandos built-in implementados em Kotlin puro
    // Motivo: partições /data no Android 10+ têm flag noexec — scripts shell
    //         armazenados em filesDir recebem "Permission denied" ao executar,
    //         independente das permissões de arquivo (chmod).
    // -------------------------------------------------------------------------

    private fun runBuiltInSysInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            emit("=== AstroIDE Core Info ===", TerminalLineType.STDOUT)
            emit("Diretório Atual: ${engine.currentDirectory}", TerminalLineType.STDOUT)
            emit("Uso de Memória:", TerminalLineType.STDOUT)

            try {
                // Tenta 'free -h' primeiro; se falhar, lê /proc/meminfo
                val proc = Runtime.getRuntime().exec(arrayOf("/system/bin/sh", "-c", "free -h 2>/dev/null"))
                val output = proc.inputStream.bufferedReader().readText().trim()
                proc.waitFor()

                if (output.isNotEmpty()) {
                    output.lines().forEach { emit(it, TerminalLineType.STDOUT) }
                } else {
                    File("/proc/meminfo").bufferedReader().useLines { seq ->
                        seq.take(3).forEach { emit(it, TerminalLineType.STDOUT) }
                    }
                }
            } catch (e: Exception) {
                emit("Erro ao ler memória: ${e.localizedMessage}", TerminalLineType.STDERR)
            }
        }
    }

    private fun runBuiltInInitProject() {
        viewModelScope.launch(Dispatchers.IO) {
            val baseDir = engine.currentDirectory
            emit("Criando estrutura de pastas AstroCode...", TerminalLineType.STDOUT)

            try {
                File(baseDir, "src/main/java").mkdirs()
                File(baseDir, "src/main/assets").mkdirs()
                emit("Criando arquivo main.txt padrão...", TerminalLineType.STDOUT)
                File(baseDir, "src/main/main.txt").writeText("Hello AstroCode\n")
                emit("Estrutura criada com sucesso!", TerminalLineType.STDOUT)
            } catch (e: Exception) {
                emit("Erro ao criar estrutura: ${e.localizedMessage}", TerminalLineType.STDERR)
            }
        }
    }

    private suspend fun emit(text: String, type: TerminalLineType) {
        kotlinx.coroutines.withContext(Dispatchers.Main) {
            lines.add(TerminalLine(text, type))
        }
    }

    fun forceStop() {
        engine.stopCurrentProcess()
    }

    override fun onCleared() {
        super.onCleared()
        engine.destroy()
    }
}
