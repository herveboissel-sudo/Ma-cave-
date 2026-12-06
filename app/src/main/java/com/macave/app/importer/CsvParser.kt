package com.macave.app.importer

object CsvParser {

    fun detectDelimiter(content: String): Char {
        val firstLine = content.lineSequence().firstOrNull { it.isNotBlank() } ?: return ','
        val candidates = listOf(',', ';', '\t')
        var best = ','
        var bestCount = -1
        for (c in candidates) {
            val count = firstLine.count { it == c }
            if (count > bestCount) {
                best = c
                bestCount = count
            }
        }
        return if (bestCount <= 0) ',' else best
    }

    fun parse(content: String, delimiter: Char? = null): List<List<String>> {
        val sep = delimiter ?: detectDelimiter(content)
        val rows = mutableListOf<List<String>>()
        var field = StringBuilder()
        var record = mutableListOf<String>()
        var inQuotes = false
        var i = 0
        val text = content.replace("\r\n", "\n").replace("\r", "\n")

        fun endField() {
            record.add(field.toString())
            field = StringBuilder()
        }

        fun endRecord() {
            endField()
            if (record.any { it.isNotBlank() }) {
                rows.add(record)
            }
            record = mutableListOf()
        }

        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                when {
                    c == '"' && i + 1 < text.length && text[i + 1] == '"' -> {
                        field.append('"')
                        i += 2
                    }
                    c == '"' -> {
                        inQuotes = false
                        i++
                    }
                    else -> {
                        field.append(c)
                        i++
                    }
                }
            } else {
                when {
                    c == '"' && field.isBlank() -> {
                        inQuotes = true
                        i++
                    }
                    c == sep -> {
                        endField()
                        i++
                    }
                    c == '\n' -> {
                        endRecord()
                        i++
                    }
                    else -> {
                        field.append(c)
                        i++
                    }
                }
            }
        }
        if (field.isNotEmpty() || record.isNotEmpty()) {
            endRecord()
        }
        return rows
    }
}
