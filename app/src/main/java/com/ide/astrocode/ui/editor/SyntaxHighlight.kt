package com.ide.astrocode.ui.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

// ─────────────────────────────────────────────
// Modelo de regra de sintaxe
// ─────────────────────────────────────────────
internal data class SyntaxRule(val pattern: Regex, val color: Color)

// ─────────────────────────────────────────────
// Regras por linguagem
// ─────────────────────────────────────────────
private val RULES_KOTLIN = listOf(
    SyntaxRule(Regex("//[^\n]*"), ColorComment),
    SyntaxRule(Regex("/\\*[\\s\\S]*?\\*/"), ColorComment),
    SyntaxRule(Regex("\"\"\"[\\s\\S]*?\"\"\""), ColorString),
    SyntaxRule(Regex("\"(?:[^\"\\\\]|\\\\.)*\""), ColorString),
    SyntaxRule(Regex("'(?:[^'\\\\]|\\\\.)*'"), ColorString),
    SyntaxRule(Regex("\\b(fun|val|var|class|object|interface|if|else|when|for|while|do|return|import|package|is|in|as|by|companion|data|sealed|enum|abstract|override|private|public|protected|internal|suspend|inline|reified|operator|infix|init|constructor|super|this|null|true|false|throw|try|catch|finally|typealias)\\b"), ColorKeyword),
    SyntaxRule(Regex("\\b([A-Z][a-zA-Z0-9]*)\\b"), ColorType),
    SyntaxRule(Regex("\\b([a-zA-Z_][a-zA-Z0-9_]*)(?=\\s*\\()"), ColorFunction),
    SyntaxRule(Regex("\\b\\d+(\\.\\d+)?[fFL]?\\b"), ColorNumber)
)

private val RULES_JAVA = listOf(
    SyntaxRule(Regex("//[^\n]*"), ColorComment),
    SyntaxRule(Regex("/\\*[\\s\\S]*?\\*/"), ColorComment),
    SyntaxRule(Regex("\"(?:[^\"\\\\]|\\\\.)*\""), ColorString),
    SyntaxRule(Regex("'(?:[^'\\\\]|\\\\.)*'"), ColorString),
    SyntaxRule(Regex("\\b(public|private|protected|static|final|class|interface|extends|implements|import|package|return|if|else|for|while|do|switch|case|break|continue|new|this|super|null|true|false|void|int|long|double|float|boolean|char|byte|short|try|catch|finally|throw|throws|instanceof|abstract|synchronized|volatile|transient|enum)\\b"), ColorKeyword),
    SyntaxRule(Regex("\\b([A-Z][a-zA-Z0-9]*)\\b"), ColorType),
    SyntaxRule(Regex("\\b([a-zA-Z_][a-zA-Z0-9_]*)(?=\\s*\\()"), ColorFunction),
    SyntaxRule(Regex("\\b\\d+(\\.\\d+)?[fFLlDd]?\\b"), ColorNumber)
)

private val RULES_JS = listOf(
    SyntaxRule(Regex("//[^\n]*"), ColorComment),
    SyntaxRule(Regex("/\\*[\\s\\S]*?\\*/"), ColorComment),
    SyntaxRule(Regex("`[^`]*`"), ColorString),
    SyntaxRule(Regex("\"(?:[^\"\\\\]|\\\\.)*\""), ColorString),
    SyntaxRule(Regex("'(?:[^'\\\\]|\\\\.)*'"), ColorString),
    SyntaxRule(Regex("\\b(const|let|var|function|return|if|else|for|while|do|class|extends|import|export|from|default|new|this|null|undefined|true|false|typeof|instanceof|async|await|try|catch|finally|throw|switch|case|break|continue|of|in|delete|void)\\b"), ColorKeyword),
    SyntaxRule(Regex("\\b([A-Z][a-zA-Z0-9]*)\\b"), ColorType),
    SyntaxRule(Regex("\\b([a-zA-Z_][a-zA-Z0-9_]*)(?=\\s*\\()"), ColorFunction),
    SyntaxRule(Regex("\\b\\d+(\\.\\d+)?\\b"), ColorNumber)
)

private val RULES_HTML = listOf(
    SyntaxRule(Regex("<!--[\\s\\S]*?-->"), ColorComment),
    SyntaxRule(Regex("\"[^\"]*\""), ColorString),
    SyntaxRule(Regex("'[^']*'"), ColorString),
    SyntaxRule(Regex("</?[a-zA-Z][a-zA-Z0-9]*"), ColorTag),
    SyntaxRule(Regex("\\b[a-zA-Z-]+="), ColorAttr),
    SyntaxRule(Regex("[<>/]"), ColorTag)
)

private val RULES_CSS = listOf(
    SyntaxRule(Regex("/\\*[\\s\\S]*?\\*/"), ColorComment),
    SyntaxRule(Regex("\"[^\"]*\"|'[^']*'"), ColorString),
    SyntaxRule(Regex("#[0-9a-fA-F]{3,8}\\b"), ColorNumber),
    SyntaxRule(Regex("\\b\\d+(\\.\\d+)?(px|em|rem|vh|vw|%|pt|s|ms)?\\b"), ColorNumber),
    SyntaxRule(Regex("\\b(color|background|margin|padding|font|border|display|position|width|height|flex|grid|top|left|right|bottom|overflow|opacity|transform|transition|animation|content|cursor|visibility|box-shadow|text-align|align-items|justify-content):"), ColorKeyword),
    SyntaxRule(Regex("\\.[a-zA-Z][a-zA-Z0-9_-]*"), ColorFunction),
    SyntaxRule(Regex(":[a-zA-Z-]+"), ColorAttr)
)

private val RULES_PYTHON = listOf(
    SyntaxRule(Regex("#[^\n]*"), ColorComment),
    SyntaxRule(Regex("\"\"\"[\\s\\S]*?\"\"\"|'''[\\s\\S]*?'''"), ColorString),
    SyntaxRule(Regex("\"(?:[^\"\\\\]|\\\\.)*\""), ColorString),
    SyntaxRule(Regex("'(?:[^'\\\\]|\\\\.)*'"), ColorString),
    SyntaxRule(Regex("\\b(def|class|import|from|return|if|elif|else|for|while|in|not|and|or|is|None|True|False|try|except|finally|raise|with|as|pass|break|continue|lambda|yield|global|nonlocal|del|assert|async|await)\\b"), ColorKeyword),
    SyntaxRule(Regex("\\b([A-Z][a-zA-Z0-9]*)\\b"), ColorType),
    SyntaxRule(Regex("\\b([a-zA-Z_][a-zA-Z0-9_]*)(?=\\s*\\()"), ColorFunction),
    SyntaxRule(Regex("\\b\\d+(\\.\\d+)?\\b"), ColorNumber)
)

private val RULES_JSON = listOf(
    SyntaxRule(Regex("\"(?:[^\"\\\\]|\\\\.)*\"\\s*:"), ColorAttr),
    SyntaxRule(Regex("\"(?:[^\"\\\\]|\\\\.)*\""), ColorString),
    SyntaxRule(Regex("\\b(true|false|null)\\b"), ColorKeyword),
    SyntaxRule(Regex("\\b-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?\\b"), ColorNumber)
)

private val RULES_XML = listOf(
    SyntaxRule(Regex("<!--[\\s\\S]*?-->"), ColorComment),
    SyntaxRule(Regex("\"[^\"]*\"|'[^']*'"), ColorString),
    SyntaxRule(Regex("</?[a-zA-Z][a-zA-Z0-9.:_-]*"), ColorTag),
    SyntaxRule(Regex("\\b[a-zA-Z_][a-zA-Z0-9_:.]*(?==)"), ColorAttr),
    SyntaxRule(Regex("[<>/]"), ColorTag)
)

private val RULES_MAP = mapOf(
    "kt"     to RULES_KOTLIN,
    "kts"    to RULES_KOTLIN,
    "gradle" to RULES_KOTLIN,
    "java"   to RULES_JAVA,
    "js"     to RULES_JS,
    "ts"     to RULES_JS,
    "html"   to RULES_HTML,
    "css"    to RULES_CSS,
    "py"     to RULES_PYTHON,
    "json"   to RULES_JSON,
    "xml"    to RULES_XML
)

internal fun rulesFor(ext: String): List<SyntaxRule> =
    RULES_MAP[ext.lowercase()] ?: emptyList()

// ─────────────────────────────────────────────
// Engine de highlight + busca
// ─────────────────────────────────────────────
fun highlight(code: String, ext: String, searchQuery: String = ""): AnnotatedString {
    val rules   = rulesFor(ext)
    val colored = BooleanArray(code.length)

    data class Match(val start: Int, val end: Int, val color: Color, val bg: Color? = null)
    val matches = mutableListOf<Match>()

    for (rule in rules) {
        rule.pattern.findAll(code).forEach { result ->
            val s = result.range.first
            val e = result.range.last + 1
            if ((s until e).none { colored[it] }) {
                matches.add(Match(s, e, rule.color))
                for (i in s until e) colored[i] = true
            }
        }
    }

    if (searchQuery.isNotBlank()) {
        val q = searchQuery.lowercase()
        var idx = code.lowercase().indexOf(q)
        while (idx >= 0) {
            matches.add(Match(idx, idx + q.length, ColorText, ColorSearchHL))
            idx = code.lowercase().indexOf(q, idx + 1)
        }
    }

    matches.sortBy { it.start }

    return buildAnnotatedString {
        var cursor = 0
        for (m in matches) {
            if (m.start > cursor) {
                withStyle(SpanStyle(color = ColorText)) { append(code.substring(cursor, m.start)) }
            }
            val style = if (m.bg != null)
                SpanStyle(color = m.color, background = m.bg)
            else
                SpanStyle(color = m.color)
            withStyle(style) { append(code.substring(m.start, m.end)) }
            cursor = m.end
        }
        if (cursor < code.length) {
            withStyle(SpanStyle(color = ColorText)) { append(code.substring(cursor)) }
        }
    }
}
