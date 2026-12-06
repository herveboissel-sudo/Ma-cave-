package com.macave.app

import com.macave.app.data.WineType
import com.macave.app.importer.VivinoCsvImporter
import org.junit.Assert.assertEquals
import org.junit.Test

class VivinoCsvImporterTest {

    @Test
    fun `imports vivino style csv with headers`() {
        val csv = """
            Wine Name,Producer,Year,Type,Region,Country,Quantity,Price
            Château Margaux,Château Margaux,2016,Red,Bordeaux,France,2,350.00
            Puligny-Montrachet,Domaine Leflaive,2020,White,Bourgogne,France,1,89.90
        """.trimIndent()

        val bottles = VivinoCsvImporter.toBottles(csv)

        assertEquals(2, bottles.size)
        assertEquals("Château Margaux", bottles[0].name)
        assertEquals(2016, bottles[0].vintage)
        assertEquals(WineType.ROUGE, bottles[0].wineType)
        assertEquals("Bordeaux", bottles[0].region)
        assertEquals(2, bottles[0].quantity)
        assertEquals(350.0, bottles[0].price!!, 0.001)
        assertEquals(WineType.BLANC, bottles[1].wineType)
    }

    @Test
    fun `imports french headers with semicolons`() {
        val csv = "Nom;Domaine;Millésime;Type;Région;Pays;Quantité\n" +
            "Sancerre Rouge;Domaine Vacheron;2021;Rouge;Loire;France;3"

        val bottles = VivinoCsvImporter.toBottles(csv)

        assertEquals(1, bottles.size)
        assertEquals("Sancerre Rouge", bottles[0].name)
        assertEquals("Domaine Vacheron", bottles[0].producer)
        assertEquals(WineType.ROUGE, bottles[0].wineType)
        assertEquals(3, bottles[0].quantity)
    }

    @Test
    fun `falls back to positional mapping without headers`() {
        val csv = "Champagne Krug,House of Krug,2008,Champagne,Champagne,France,1"

        val bottles = VivinoCsvImporter.toBottles(csv)

        assertEquals(1, bottles.size)
        assertEquals("Champagne Krug", bottles[0].name)
        assertEquals(2008, bottles[0].vintage)
        assertEquals(WineType.CHAMPAGNE, bottles[0].wineType)
        assertEquals(1, bottles[0].quantity)
    }

    @Test
    fun `maps type labels to wine types`() {
        assertEquals(WineType.ROUGE, WineType.fromText("Red Wine"))
        assertEquals(WineType.BLANC, WineType.fromText("White"))
        assertEquals(WineType.ROSE, WineType.fromText("Rosé"))
        assertEquals(WineType.CHAMPAGNE, WineType.fromText("Champagne & Sparkling"))
        assertEquals(WineType.MOELLEUX, WineType.fromText("Dessert Wine"))
        assertEquals(WineType.AUTRE, WineType.fromText("Something else"))
        assertEquals(WineType.AUTRE, WineType.fromText(null))
    }

    @Test
    fun `applies default cellar when missing`() {
        val csv = "Wine Name,Producer\nMon vin,Mon domaine"
        val bottles = VivinoCsvImporter.toBottles(csv, defaultCellar = "Cave du salon")
        assertEquals("Cave du salon", bottles[0].cellar)
    }

    @Test
    fun `skips rows without name`() {
        val csv = "Wine Name,Producer\n,Vide\nBon vin,Bon domaine"
        val bottles = VivinoCsvImporter.toBottles(csv)
        assertEquals(1, bottles.size)
        assertEquals("Bon vin", bottles[0].name)
    }

    @Test
    fun `parses french price format`() {
        val csv = "Wine Name,Price,Rating\nVin A,\"12,50 €\",4"
        val bottles = VivinoCsvImporter.toBottles(csv)
        assertEquals(12.5, bottles[0].price!!, 0.001)
        assertEquals(4, bottles[0].rating)
    }

    @Test
    fun `parses rating on 20 scale and caps out of range`() {
        val csv = "Wine Name,Rating\nVin A,16\nVin B,99"
        val bottles = VivinoCsvImporter.toBottles(csv)
        assertEquals(4, bottles[0].rating)
        assertEquals(5, bottles[1].rating)
    }
}
