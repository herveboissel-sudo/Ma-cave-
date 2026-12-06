package com.macave.app.ui.stats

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macave.app.MaCaveViewModel
import com.macave.app.data.TypeCount
import com.macave.app.data.WineType
import com.macave.app.ui.theme.WineRed

@Composable
fun StatsScreen(viewModel: MaCaveViewModel = viewModel()) {
    val total by viewModel.totalBottles.collectAsState()
    val byType by viewModel.countsByType.collectAsState()
    val byRegion by viewModel.countsByRegion.collectAsState()
    val byCepage by viewModel.countsByCepage.collectAsState()
    val byCellar by viewModel.countsByCellar.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Total en cave",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Text(
                    text = "${total ?: 0}",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = WineRed
                )
            }
        }

        CountSection(title = "Par type de vin") {
            val max = byType.maxOfOrNull { it.total } ?: 0
            byType.forEach { entry ->
                CountBar(
                    label = WineType.entries.firstOrNull { it.name == entry.key }?.label ?: entry.key,
                    count = entry.total,
                    max = max,
                    barColor = WineType.entries.firstOrNull { it.name == entry.key }?.color ?: WineRed
                )
            }
        }

        CountSection(title = "Par région") {
            val max = byRegion.maxOfOrNull { it.total } ?: 0
            byRegion.take(12).forEach { entry ->
                CountBar(label = entry.key, count = entry.total, max = max)
            }
        }

        CountSection(title = "Par cépage") {
            val max = byCepage.maxOfOrNull { it.total } ?: 0
            byCepage.take(12).forEach { entry ->
                CountBar(label = entry.key, count = entry.total, max = max)
            }
        }

        if (byCellar.isNotEmpty()) {
            CountSection(title = "Par cave / armoire") {
                val max = byCellar.maxOfOrNull { it.total } ?: 0
                byCellar.forEach { entry ->
                    CountBar(label = entry.key, count = entry.total, max = max)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CountSection(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun CountBar(label: String, count: Int, max: Int, barColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "$count",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
        ) {
            val fraction = if (max > 0) count.toFloat() / max else 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.dp)
                    .background(barColor, RoundedCornerShape(4.dp))
            )
        }
    }
}
