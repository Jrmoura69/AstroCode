package com.ide.astrocode.ui.terminal

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

enum class TerminalLineType { SYSTEM, COMMAND, STDOUT, STDERR }
data class TerminalLine(val text: String, val type: TerminalLineType)

class TerminalEngine {
    private var process: Process? = null
    private var writer: BufferedWriter? = null
    
    private val _outputFlow = MutableSharedFlow<TerminalLine>()
    val outputFlow: SharedFlow<TerminalLine> = _outputFlow

    private val scope = CoroutineScope(Dispatchers.IO)
    var currentDirectory: String = ""
        private set

    fun startTerminal(initialDir: String, internalBinPath: String) {
        currentDirectory = initialDir
        scope.launch {
            try {
                val pb = ProcessBuilder("/system/bin/sh")
                    .directory(File(currentDirectory))
                    .redirectErrorStream(true)

                // Injeta o caminho interno de scripts à frente do PATH padrão do Android
                pb.environment().apply {
                    put("PATH", "$internalBinPath:/system/bin:/system/xbin:/vendor/bin")
                    put("HOME", initialDir)
                    put("TERM", "xterm-256color")
                }

                val proc = pb.start()
                process = proc
                writer = BufferedWriter(OutputStreamWriter(proc.outputStream))
                val reader = BufferedReader(InputStreamReader(proc.inputStream))

                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    _outputFlow.emit(TerminalLine(line ?: "", TerminalLineType.STDOUT))
                }
            } catch (e: Exception) {
                _outputFlow.emit(TerminalLine("Erro ao abrir o Terminal: ${e.localizedMessage}", TerminalLineType.STDERR))
            }
        }
    }

    fun sendCommand(command: String) {
        scope.launch {
            try {
                val cleanCommand = command.trim()
                
                if (cleanCommand.startsWith("cd ")) {
                    val targetDir = cleanCommand.removePrefix("cd ").trim()
                    val newFile = File(currentDirectory, targetDir).canonicalFile
                    if (newFile.exists() && newFile.isDirectory) {
                        currentDirectory = newFile.absolutePath
                    }
                }

                writer?.write(command + "\n")
                writer?.flush()
            } catch (e: Exception) {
                _outputFlow.emit(TerminalLine("Erro ao processar: ${e.localizedMessage}", TerminalLineType.STDERR))
            }
        }
    }

    fun stopCurrentProcess() {
        scope.launch {
            try {
                writer?.write("\u0003")
                writer?.flush()
                _outputFlow.emit(TerminalLine("^C", TerminalLineType.SYSTEM))
            } catch (_: Exception) {}
        }
    }

    fun destroy() {
        process?.destroy()
    }
}
