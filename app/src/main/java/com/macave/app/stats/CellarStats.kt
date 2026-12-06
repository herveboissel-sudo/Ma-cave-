package com.macave.app.stats

import com.macave.app.data.Bottle
import com.macave.app.data.WineType

data class CountEntry(val label: String, val total: Int, val color: androidx.compose.ui.graphics.Color? = null)

data class CellarStats(
    val totalBottles: Int,
    val distinctWines: Int,
    val byType: List<CountEntry>,
    val byRegion: List<CountEntry>,
    val byCepage: List<CountEntry>
)

object CellarStatsCalculator {

    fun compute(bottles: List<Bottle>): CellarStats {
        val total = bottles.sumOf { it.quantity }
        val byType = WineType.entries
            .map { type ->
                CountEntry(
                    label = type.label,
                    total = bottles.filter { it.wineType == type }.sumOf { it.quantity },
                    color = type.color
                )
            }
            .filter { it.total > 0 }

        val byRegion = bottles
            .filter { it.region.isNotBlank() }
            .groupBy { it.region.trim() }
            .map { (region, list) -> CountEntry(region, list.sumOf { it.quantity }) }
            .sortedByDescending { it.total }

        val byCepage = bottles
            .filter { it.cepage.isNotBlank() }
            .flatMap { b -> b.cepage.split(",", ";", "/").map { it.trim() }.filter { it.isNotEmpty() }.map { it to b.quantity } }
            .groupBy({ it.first }, { it.second })
            .map { (cepage, quantities) -> CountEntry(cepage, quantities.sum()) }
            .sortedByDescending { it.total }

        return CellarStats(
            totalBottles = total,
            distinctWines = bottles.size,
            byType = byType,
            byRegion = byRegion,
            byCepage = byCepage
        )
    }
}
