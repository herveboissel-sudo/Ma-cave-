package com.macave.app.importer

import com.macave.app.data.Bottle
import com.macave.app.data.WineType
import kotlin.math.roundToInt

data class ImportResult(
    val imported: Int,
    val skipped: Int,
    val errors: List<String>
)

object VivinoCsvImporter {

    private val headerAliases = mapOf(
        "name" to listOf("wine name", "name", "wine", "nom", "vin", "cuvee", "cuvée"),
        "producer" to listOf("producer", "producer name", "winery", "winery name", "producteur", "domaine", "maison"),
        "vintage" to listOf("year", "vintage", "millesime", "millésime", "annee", "année"),
        "type" to listOf("type", "wine type", "couleur", "categorie", "catégorie"),
        "appellation" to listOf("appellation", "aoc", "aop", "denomination"),
        "region" to listOf("region", "région", "subregion", "sous-region", "sous-région"),
        "country" to listOf("country", "pays"),
        "cepage" to listOf("grape", "grapes", "grape varieties", "cepage", "cépage", "cepages", "cépages"),
        "quantity" to listOf("quantity", "qty", "count", "nombre", "quantite", "quantité", "stock"),
        "price" to listOf("price", "purchase price", "prix", "prix d'achat", "prix d’achat"),
        "rating" to listOf("rating", "my rating", "note", "ma note", "stars"),
        "drinkFrom" to listOf("drink from", "apogee debut", "apogée début", "boire à partir de"),
        "drinkTo" to listOf("drink to", "apogee fin", "apogée fin", "boire jusqu'à", "boire jusqu’au"),
        "cellar" to listOf("cellar", "cave", "frigo", "armoire"),
        "rack" to listOf("rack", "shelf", "level", "etagere", "étagère", "niveau", "rangee", "rangée", "emplacement"),
        "slot" to listOf("slot", "position", "case", "emplacement precis", "emplacement précis"),
        "notes" to listOf("notes", "comment", "comments", "commentaire", "commentaires", "remarque")
    )

    private val fallbackOrder = listOf(
        "name", "producer", "vintage", "type", "region", "country", "quantity"
    )

    fun toBottles(content: String, defaultCellar: String = ""): List<Bottle> {
        val rows = CsvParser.parse(content)
        if (rows.isEmpty()) return emptyList()
        val header = rows.first()
        val mapping = mapHeader(header)
        val dataRows = if (mapping.isNotEmpty()) rows.drop(1) else rows
        val effectiveMapping: Map<Int, String?> = if (mapping.isNotEmpty()) {
            mapping
        } else {
            header.indices.associateWith { fallbackOrder.getOrNull(it) }
        }

        return dataRows.mapNotNull { cells ->
            fun value(field: String): String {
                val col = effectiveMapping.entries.firstOrNull { it.value == field }?.key ?: return ""
                return cells.getOrNull(col)?.trim().orEmpty()
            }
            val name = value("name")
            if (name.isBlank()) return@mapNotNull null
            val quantity = value("quantity").toIntOrNull() ?: 1
            if (quantity <= 0) return@mapNotNull null
            Bottle(
                name = name,
                producer = value("producer"),
                wineType = WineType.fromText(value("type")),
                appellation = value("appellation"),
                region = value("region"),
                country = value("country"),
                cepage = value("cepage"),
                vintage = value("vintage").toIntOrNull(),
                quantity = quantity,
                price = value("price").parsePrice(),
                rating = value("rating").parseRating(),
                drinkFrom = value("drinkFrom").toIntOrNull(),
                drinkTo = value("drinkTo").toIntOrNull(),
                cellar = value("cellar").ifBlank { defaultCellar },
                rack = value("rack"),
                slot = value("slot"),
                notes = value("notes")
            )
        }
    }

    fun preview(content: String): ImportResult {
        val bottles = toBottles(content)
        val totalRows = CsvParser.parse(content).let { rows ->
            if (mapHeader(rows.firstOrNull() ?: emptyList()).isNotEmpty()) rows.size - 1 else rows.size
        }.coerceAtLeast(0)
        return ImportResult(
            imported = bottles.size,
            skipped = (totalRows - bottles.size).coerceAtLeast(0),
            errors = emptyList()
        )
    }

    private fun mapHeader(header: List<String>): Map<Int, String> {
        val mapping = mutableMapOf<Int, String>()
        val normalized = header.map { it.trim().lowercase().replace("_", " ").trim() }
        normalized.forEachIndexed { index, cell ->
            if (cell.isEmpty()) return@forEachIndexed
            val field = headerAliases.entries.firstOrNull { (_, aliases) ->
                aliases.any { cell == it || cell.contains(it) }
            }?.key
            if (field != null && field !in mapping.values) {
                mapping[index] = field
            }
        }
        return mapping
    }

    private fun String.parsePrice(): Double? {
        val cleaned = trim()
            .replace("€", "")
            .replace("EUR", "")
            .replace(" ", "")
            .replace(',', '.')
        return cleaned.toDoubleOrNull()
    }

    private fun String.parseRating(): Int? {
        val cleaned = trim().replace(",", ".")
        val value = cleaned.toDoubleOrNull() ?: return null
        val scaled = if (value <= 5.0) value else value / 4.0
        return scaled.coerceIn(0.0, 5.0).roundToInt().coerceIn(0, 5)
    }
}
