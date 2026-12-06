package com.macave.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bottles")
data class Bottle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val producer: String = "",
    val wineType: WineType = WineType.AUTRE,
    val appellation: String = "",
    val region: String = "",
    val country: String = "",
    val cepage: String = "",
    val vintage: Int? = null,
    val quantity: Int = 1,
    val price: Double? = null,
    val rating: Int? = null,
    val drinkFrom: Int? = null,
    val drinkTo: Int? = null,
    val cellar: String = "",
    val rack: String = "",
    val slot: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val locationLabel: String
        get() = listOf(cellar, rack, slot)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" › ")

    val vintageLabel: String
        get() = vintage?.toString() ?: "NV"
}
