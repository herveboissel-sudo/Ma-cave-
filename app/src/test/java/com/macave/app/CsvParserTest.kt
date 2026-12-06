package com.macave.app

import com.macave.app.importer.CsvParser
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvParserTest {

    @Test
    fun `parse simple comma rows`() {
        val rows = CsvParser.parse("Nom,Année\nChâteau X,2018")
        assertEquals(listOf("Nom", "Année"), rows[0])
        assertEquals(listOf("Château X", "2018"), rows[1])
    }

    @Test
    fun `detects delimiter`() {
        assertEquals(';', CsvParser.detectDelimiter("a;b;c\n1;2;3"))
        assertEquals(',', CsvParser.detectDelimiter("a,b,c\n1,2,3"))
        assertEquals('\t', CsvParser.detectDelimiter("a\tb\tc\n1\t2\t3"))
    }

    @Test
    fun `handles quoted fields with delimiter and newline`() {
        val csv = "Nom,\"Notes\"\n\"Château \"\"X\"\"\",\"Ligne 1\nLigne 2\""
        val rows = CsvParser.parse(csv)
        assertEquals(2, rows.size)
        assertEquals("Château \"X\"", rows[1][0])
        assertEquals("Ligne 1\nLigne 2", rows[1][1])
    }

    @Test
    fun `ignores blank lines`() {
        val rows = CsvParser.parse("\n\na,b\n\n\nc,d\n")
        assertEquals(2, rows.size)
    }

    @Test
    fun `quoted field keeps inner spaces`() {
        val rows = CsvParser.parse("a,\"  spaced  \"")
        assertEquals("a", rows[0][0])
        assertEquals("  spaced  ", rows[0][1])
    }
}
