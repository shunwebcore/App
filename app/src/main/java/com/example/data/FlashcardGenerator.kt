package com.example.data

data class DraftFlashcard(
    val front: String,
    val back: String
)

/**
 * Deterministic on-device study-note parser that converts plain text, Markdown,
 * CSV/TSV, or structured notes into real question/answer flashcards.
 */
object FlashcardGenerator {
    private const val MAX_CARDS = 40

    fun parseFromText(raw: String): List<DraftFlashcard> {
        val cleaned = raw
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .trim()
        if (cleaned.isEmpty()) return emptyList()

        val results = mutableListOf<DraftFlashcard>()
        val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }

        // 1. Try explicit Q:/A: or P:/R: pairs first
        var pendingQ: String? = null
        val qaRegex = Regex("^(?:q|p|pregunta|question)\\s*[:.)-]\\s*(.+)", RegexOption.IGNORE_CASE)
        val ansRegex = Regex("^(?:a|r|respuesta|answer)\\s*[:.)-]\\s*(.+)", RegexOption.IGNORE_CASE)
        for (line in lines) {
            val qMatch = qaRegex.find(line)
            val aMatch = ansRegex.find(line)
            when {
                qMatch != null -> pendingQ = qMatch.groupValues[1].trim()
                aMatch != null && pendingQ != null -> {
                    addIfValid(results, pendingQ, aMatch.groupValues[1].trim())
                    pendingQ = null
                }
            }
        }
        if (results.isNotEmpty()) return results.distinctBy { it.front.lowercase() }.take(MAX_CARDS)

        // 2. Parse line-by-line delimiters: tab, semicolon, colon, dash, equals, or simple CSV
        for (line in lines) {
            if (results.size >= MAX_CARDS) break
            val stripped = line
                .removePrefix("- ")
                .removePrefix("* ")
                .removePrefix("• ")
                .replace(Regex("^\\d+[.)]\\s+"), "")
                .trim()
            if (stripped.startsWith("#")) continue

            val pair = splitPair(stripped)
            if (pair != null) {
                addIfValid(results, pair.first, pair.second)
            }
        }
        if (results.isNotEmpty()) return results.distinctBy { it.front.lowercase() }.take(MAX_CARDS)

        // 3. Fallback: pair consecutive short lines / paragraphs into concept + explanation
        val blocks = cleaned.split(Regex("\n\\s*\n")).map { it.trim() }.filter { it.isNotEmpty() }
        if (blocks.size >= 2) {
            var i = 0
            while (i + 1 < blocks.size && results.size < MAX_CARDS) {
                val head = blocks[i].lines().first().removePrefix("#").trim()
                val body = if (blocks[i].lines().size > 1) {
                    blocks[i].lines().drop(1).joinToString(" ").trim()
                } else {
                    blocks[++i].replace("\n", " ").trim()
                }
                addIfValid(results, head, body)
                i++
            }
        }
        if (results.isNotEmpty()) return results.distinctBy { it.front.lowercase() }.take(MAX_CARDS)

        // 4. Last fallback: split sentences into "Idea clave #N" cards
        val sentences = cleaned
            .split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.length >= 16 }
        sentences.take(12).forEachIndexed { idx, sentence ->
            val words = sentence.split(Regex("\\s+"))
            if (words.size >= 4) {
                val cue = words.take(3).joinToString(" ").trimEnd(',', ';', ':')
                addIfValid(results, "¿Qué significa o describe \"$cue...\"?", sentence)
            } else {
                addIfValid(results, "Punto clave ${idx + 1}", sentence)
            }
        }
        return results.distinctBy { it.front.lowercase() }.take(MAX_CARDS)
    }

    private fun splitPair(line: String): Pair<String, String>? {
        val delimiters = listOf("\t", " :: ", "::", " -> ", " => ", ": ", " = ", " - ", " — ", " – ", ";")
        for (delim in delimiters) {
            val idx = line.indexOf(delim)
            if (idx in 2..160) {
                val left = line.substring(0, idx).trim().trim('"')
                val right = line.substring(idx + delim.length).trim().trim('"')
                if (left.isNotEmpty() && right.isNotEmpty() && !left.equals("pregunta", true)) {
                    return left to right
                }
            }
        }
        // Simple 2-column CSV (no internal quotes juggling)
        val commaIdx = line.indexOf(',')
        if (commaIdx in 2..120 && line.count { it == ',' } == 1) {
            val left = line.substring(0, commaIdx).trim().trim('"')
            val right = line.substring(commaIdx + 1).trim().trim('"')
            if (left.isNotEmpty() && right.isNotEmpty() &&
                !left.equals("front", true) && !left.equals("pregunta", true)
            ) {
                return left to right
            }
        }
        return null
    }

    private fun addIfValid(list: MutableList<DraftFlashcard>, front: String, back: String) {
        val cleanFront = front.trim().take(240)
        val cleanBack = back.trim().take(600)
        if (cleanFront.length >= 2 && cleanBack.length >= 2) {
            list.add(DraftFlashcard(cleanFront, cleanBack))
        }
    }
}
