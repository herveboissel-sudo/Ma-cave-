package com.macave.app.ui.list

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macave.app.MaCaveViewModel
import com.macave.app.data.Bottle
import com.macave.app.data.WineType
import com.macave.app.importer.VivinoCsvImporter
import kotlinx.coroutines.launch

@Composable
fun BottleListScreen(
    viewModel: MaCaveViewModel = viewModel(),
    onBottleClick: (Long) -> Unit,
    onAddClick: () -> Unit
) {
    val bottles by viewModel.bottles.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var search by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }
    var showPasteDialog by rememberSaveable { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val content = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (content.isNullOrBlank()) {
                    snackbarHostState.showSnackbar("Fichier illisible ou vide.")
                } else {
                    val imported = VivinoCsvImporter.toBottles(content)
                    if (imported.isEmpty()) {
                        snackbarHostState.showSnackbar("Aucune bouteille reconnue dans le fichier.")
                    } else {
                        viewModel.importBottles(imported) { count ->
                            scope.launch {
                                snackbarHostState.showSnackbar("$count bouteille(s) importée(s).")
                            }
                        }
                    }
                }
            }
        }
    }

    val filtered = bottles.filter { bottle ->
        val matchesType = selectedType == null || bottle.wineType.name == selectedType
        val query = search.trim()
        val matchesSearch = query.isEmpty() || listOf(
            bottle.name, bottle.producer, bottle.appellation, bottle.region,
            bottle.cepage, bottle.cellar, bottle.rack, bottle.slot
        ).any { it.contains(query, ignoreCase = true) }
        matchesType && matchesSearch
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Rechercher (nom, région, emplacement…)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true
                )
            }
            Spacer(Modifier.size(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(
                    onClick = { filePicker.launch("*/*") },
                    label = { Text("Importer un CSV (Vivino)") },
                    leadingIcon = { Icon(Icons.Filled.UploadFile, contentDescription = null) }
                )
                Spacer(Modifier.width(8.dp))
                AssistChip(
                    onClick = { showPasteDialog = true },
                    label = { Text("Coller un CSV") }
                )
            }
            Spacer(Modifier.size(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("Tous (${bottles.sumOf { it.quantity }})") }
                    )
                }
                items(WineType.entries.toList()) { type ->
                    val count = bottles.filter { it.wineType == type }.sumOf { it.quantity }
                    if (count > 0) {
                        FilterChip(
                            selected = selectedType == type.name,
                            onClick = { selectedType = if (selectedType == type.name) null else type.name },
                            label = { Text("${type.label} ($count)") }
                        )
                    }
                }
            }
            Spacer(Modifier.size(8.dp))
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (bottles.isEmpty()) "Votre cave est vide.\nAjoutez une bouteille ou importez votre cave Vivino."
                        else "Aucune bouteille ne correspond à la recherche.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { bottle ->
                        BottleRow(bottle = bottle, onClick = { onBottleClick(bottle.id) })
                    }
                    item { Spacer(Modifier.size(72.dp)) }
                }
            }
        }
    }

    if (showPasteDialog) {
        var pasted by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasteDialog = false },
            title = { Text("Coller le CSV") },
            text = {
                OutlinedTextField(
                    value = pasted,
                    onValueChange = { pasted = it },
                    placeholder = { Text("Collez ici le contenu de votre export CSV…") },
                    minLines = 4,
                    maxLines = 10
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showPasteDialog = false
                    val imported = VivinoCsvImporter.toBottles(pasted)
                    if (imported.isEmpty()) {
                        scope.launch { snackbarHostState.showSnackbar("Aucune bouteille reconnue.") }
                    } else {
                        viewModel.importBottles(imported) { count ->
                            scope.launch {
                                snackbarHostState.showSnackbar("$count bouteille(s) importée(s).")
                            }
                        }
                    }
                }) { Text("Importer") }
            },
            dismissButton = {
                TextButton(onClick = { showPasteDialog = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun BottleRow(bottle: Bottle, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(bottle.wineType.color, CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${bottle.name} ${bottle.vintageLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (bottle.producer.isNotBlank() || bottle.locationLabel.isNotBlank()) {
                    Text(
                        text = listOf(bottle.producer, bottle.locationLabel)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            Text(
                text = "×${bottle.quantity}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
