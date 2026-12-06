package com.macave.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macave.app.MaCaveViewModel
import com.macave.app.data.Bottle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottleDetailScreen(
    viewModel: MaCaveViewModel = viewModel(),
    bottleId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val bottle by viewModel.bottle(bottleId).collectAsState(initial = null)
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bottle?.name ?: "Détail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(bottleId) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                    }
                }
            )
        }
    ) { padding ->
        val current = bottle
        if (current == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Chargement…")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(current.wineType.color, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = current.wineType.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.weight(1f))
                    FilledIconButton(onClick = { viewModel.adjustQuantity(current, -1) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Retirer une bouteille")
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "${current.quantity}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(12.dp))
                    FilledIconButton(onClick = { viewModel.adjustQuantity(current, 1) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Ajouter une bouteille")
                    }
                }

                InfoCard(title = "Identification") {
                    InfoRow("Nom", current.name)
                    InfoRow("Domaine / Producteur", current.producer)
                    InfoRow("Millésime", current.vintageLabel)
                    InfoRow("Appellation", current.appellation)
                    InfoRow("Région", current.region)
                    InfoRow("Pays", current.country)
                    InfoRow("Cépage", current.cepage)
                }

                InfoCard(title = "Emplacement dans la cave") {
                    InfoRow("Cave", current.cellar)
                    InfoRow("Étagère / Niveau", current.rack)
                    InfoRow("Case / Position", current.slot)
                }

                InfoCard(title = "Dégustation") {
                    InfoRow("Note", current.rating?.let { "$it/5" } ?: "")
                    InfoRow("Prix d'achat", current.price?.let { "%.2f €".format(it) } ?: "")
                    InfoRow(
                        "À boire entre",
                        if (current.drinkFrom != null || current.drinkTo != null)
                            "${current.drinkFrom ?: "?"} – ${current.drinkTo ?: "?"}"
                        else ""
                    )
                    InfoRow("Notes", current.notes)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    bottle?.let { current ->
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Supprimer cette bouteille ?") },
                text = { Text("« ${current.name} » sera retirée de votre cave.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        viewModel.delete(current)
                        onBack()
                    }) { Text("Supprimer") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") }
                }
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.width(150.dp)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
