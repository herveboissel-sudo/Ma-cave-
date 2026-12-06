package com.macave.app.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macave.app.MaCaveViewModel
import com.macave.app.data.Bottle
import com.macave.app.data.WineType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottleEditScreen(
    viewModel: MaCaveViewModel = viewModel(),
    bottleId: Long,
    onBack: () -> Unit
) {
    val existing by viewModel.bottle(bottleId).collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var producer by remember { mutableStateOf("") }
    var wineType by remember { mutableStateOf(WineType.AUTRE) }
    var appellation by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var cepage by remember { mutableStateOf("") }
    var vintage by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var price by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var drinkFrom by remember { mutableStateOf("") }
    var drinkTo by remember { mutableStateOf("") }
    var cellar by remember { mutableStateOf("") }
    var rack by remember { mutableStateOf("") }
    var slot by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        val b = existing
        if (b != null && !loaded) {
            name = b.name
            producer = b.producer
            wineType = b.wineType
            appellation = b.appellation
            region = b.region
            country = b.country
            cepage = b.cepage
            vintage = b.vintage?.toString() ?: ""
            quantity = b.quantity.toString()
            price = b.price?.toString() ?: ""
            rating = b.rating?.toString() ?: ""
            drinkFrom = b.drinkFrom?.toString() ?: ""
            drinkTo = b.drinkTo?.toString() ?: ""
            cellar = b.cellar
            rack = b.rack
            slot = b.slot
            notes = b.notes
            loaded = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (bottleId == -1L) "Nouvelle bouteille" else "Modifier la bouteille") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom du vin *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = producer,
                onValueChange = { producer = it },
                label = { Text("Domaine / Producteur") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Type de vin", style = MaterialTheme.typography.titleSmall)
            Column {
                WineType.entries.toList().chunked(3).forEach { rowTypes ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowTypes.forEach { type ->
                            FilterChip(
                                selected = wineType == type,
                                onClick = { wineType = type },
                                label = { Text(type.label) }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = appellation,
                    onValueChange = { appellation = it },
                    label = { Text("Appellation") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = vintage,
                    onValueChange = { vintage = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Millésime") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text("Région") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Pays") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = cepage,
                onValueChange = { cepage = it },
                label = { Text("Cépage (ex : Merlot, Chardonnay)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Emplacement dans la cave", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = cellar,
                    onValueChange = { cellar = it },
                    label = { Text("Cave") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = rack,
                    onValueChange = { rack = it },
                    label = { Text("Étagère") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = slot,
                    onValueChange = { slot = it },
                    label = { Text("Case") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Text("Détails", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Nombre") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Prix (€)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = rating,
                    onValueChange = { rating = it.filter { c -> c.isDigit() }.take(1) },
                    label = { Text("Note /5") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = drinkFrom,
                    onValueChange = { drinkFrom = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Boire dès") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = drinkTo,
                    onValueChange = { drinkTo = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Boire jusqu'à") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes de dégustation") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val current = existing
                        val saved = Bottle(
                            id = current?.id ?: 0L,
                            name = name.trim(),
                            producer = producer.trim(),
                            wineType = wineType,
                            appellation = appellation.trim(),
                            region = region.trim(),
                            country = country.trim(),
                            cepage = cepage.trim(),
                            vintage = vintage.toIntOrNull(),
                            quantity = quantity.toIntOrNull()?.coerceAtLeast(0) ?: 1,
                            price = price.trim().replace(',', '.').toDoubleOrNull(),
                            rating = rating.toIntOrNull()?.coerceIn(0, 5),
                            drinkFrom = drinkFrom.toIntOrNull(),
                            drinkTo = drinkTo.toIntOrNull(),
                            cellar = cellar.trim(),
                            rack = rack.trim(),
                            slot = slot.trim(),
                            notes = notes.trim(),
                            createdAt = current?.createdAt ?: System.currentTimeMillis()
                        )
                        viewModel.save(saved)
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enregistrer")
            }
            Spacer(Modifier.width(0.dp))
        }
    }
}
