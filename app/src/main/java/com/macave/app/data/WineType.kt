package com.macave.app.data

import androidx.compose.ui.graphics.Color

enum class WineType(val label: String, val color: Color) {
    ROUGE("Rouge", Color(0xFF8E2420)),
    BLANC("Blanc", Color(0xFFE3C15B)),
    ROSE("Rosé", Color(0xFFEF8A8A)),
    CHAMPAGNE("Champagne", Color(0xFFC9A9A6)),
    MOELLEUX("Moelleux / Doux", Color(0xFFD89B2C)),
    AUTRE("Autre", Color(0xFF8D8D8D));

    companion object {
        fun fromText(raw: String?): WineType {
            val text = raw?.trim()?.lowercase() ?: return AUTRE
            return when {
                text.contains("champagne") -> CHAMPAGNE
                text.contains("sparkling") || text.contains("effervescent") || text.contains("crémant") || text.contains("cremant") -> CHAMPAGNE
                text.contains("rouge") || text.contains("red") -> ROUGE
                text.contains("blanc") || text.contains("white") -> BLANC
                text.contains("rosé") || text.contains("rose") || text.contains("pink") -> ROSE
                text.contains("moelleux") || text.contains("doux") || text.contains("sweet") || text.contains("dessert") || text.contains("liquoreux") || text.contains("porto") || text.contains("sauternes") -> MOELLEUX
                else -> AUTRE
            }
        }
    }
}
