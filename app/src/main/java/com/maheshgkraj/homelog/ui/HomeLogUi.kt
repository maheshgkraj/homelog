package com.maheshgkraj.homelog.ui

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.maheshgkraj.homelog.data.AppDatabase
import com.maheshgkraj.homelog.data.UtilityCategory
import com.maheshgkraj.homelog.data.UtilityEntry
import com.maheshgkraj.homelog.util.CsvExporter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun computeReadingDeltasByEntryId(entries: List<UtilityEntry>): Map<Long, Double> {
    val deltas = mutableMapOf<Long, Double>()
    val byCategory = entries
        .filter { it.reading != null }
        .groupBy { it.category }

    byCategory.values.forEach { catEntries ->
        val sorted = catEntries.sortedWith(
            compareBy<UtilityEntry> { it.dateMillis }.thenBy { it.id }
        )
        for (i in 1 until sorted.size) {
            val prevReading = sorted[i - 1].reading ?: continue
            val currReading = sorted[i].reading ?: continue
            deltas[sorted[i].id] = currReading - prevReading
        }
    }
    return deltas
}

class HomeLogViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "homelog.db")
        .build()
        .utilityDao()

    private val monthStart = startOfCurrentMonthMillis()

    val entries: StateFlow<List<UtilityEntry>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingDeltas: StateFlow> = entries
        .map { computeReadingDeltasByEntryId(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val monthlyTotal: StateFlow<Double> = dao.observeMonthlyTotal(monthStart)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val categoryMonthlyTotals: StateFlow> = dao.observeSince(monthStart)
        .map { monthEntries ->
            val totals = UtilityCategory.entries.associateWith { 0.0 }.toMutableMap()
            monthEntries.forEach { e ->
                val cat = runCatching { UtilityCategory.valueOf(e.category) }
                    .getOrDefault(UtilityCategory.OTHER)
                totals[cat] = (totals[cat] ?: 0.0) + e.amount
            }
            totals
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            UtilityCategory.entries.associateWith { 0.0 }
        )

    fun add(cat: UtilityCategory, amt: Double, reading: Double?, note: String) {
        viewModelScope.launch {
            dao.insert(
                UtilityEntry(
                    category = cat.name,
                    amount = amt,
                    reading = reading,
                    note = note.trim()
                )
            )
        }
    }

    fun delete(entry: UtilityEntry) {
        viewModelScope.launch { dao.delete(entry) }
    }

    fun exportCsv(context: Context, onResult: (String) -> Unit) {
        val current = entries.value
        if (current.isEmpty()) {
            onResult("No entries to export")
            return
        }
        CsvExporter.shareEntriesCsv(context, current, readingDeltas.value)
            .onSuccess { onResult("CSV ready to share") }
            .onFailure { onResult("Export failed: ${it.message ?: "error"}") }
    }

    private fun startOfCurrentMonthMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(vm: HomeLogViewModel) {
    val context = LocalContext.current
    val entries by vm.entries.collectAsState()
    val deltas by vm.readingDeltas.collectAsState()
    val total by vm.monthlyTotal.collectAsState()
    val categoryTotals by vm.categoryMonthlyTotals.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HomeLog") },
                actions = {
                    IconButton(onClick = {
                        vm.exportCsv(context) { statusMsg = it }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export CSV")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("This Month", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "₹%.2f".format(total),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UtilityCategory.entries.forEach { cat ->
                            val catSum = categoryTotals[cat] ?: 0.0
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text("${cat.label.substringBefore(" ")}: ₹%.0f".format(catSum))
                                }
                            )
                        }
                    }
                }
            }

            statusMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.id }) { e ->
                    val cat = runCatching { UtilityCategory.valueOf(e.category) }
                        .getOrDefault(UtilityCategory.OTHER)
                    val dt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        .format(Date(e.dateMillis))
                    val delta = deltas[e.id]
                    val unitRate = if (delta != null && delta > 0.0 && e.amount > 0.0) {
                        e.amount / delta
                    } else {
                        null
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = buildString {
                                        append(dt)
                                        e.reading?.let { append(" • $it ${cat.unit}") }
                                        delta?.let { d ->
                                            val sign = if (d >= 0.0) "+" else ""
                                            append(" • $sign${"%.1f".format(Locale.US, d)} ${cat.unit}".trimEnd())
                                        }
                                        unitRate?.let { rate ->
                                            if (cat.unit.isNotBlank()) {
                                                append(" • ₹${"%.2f".format(Locale.US, rate)}/${cat.unit}")
                                            }
                                        }
                                        if (e.note.isNotBlank()) append(" • ${e.note}")
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("₹%.0f".format(e.amount), style = MaterialTheme.typography.titleMedium)
                                IconButton(onClick = { vm.delete(e) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddEntryDialog(
            onDismiss = { showAdd = false },
            onSave = { cat, amt, r, note ->
                vm.add(cat, amt, r, note)
                showAdd = false
            }
        )
    }
}

@Composable
fun AddEntryDialog(
    onDismiss: () -> Unit,
    onSave: (UtilityCategory, Double, Double?, String) -> Unit
) {
    var selected by remember { mutableStateOf(UtilityCategory.ELECTRICITY) }
    var amtText by remember { mutableStateOf("") }
    var readText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Utility Entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UtilityCategory.entries.take(3).forEach { c ->
                        FilterChip(
                            selected = selected == c,
                            onClick = { selected = c },
                            label = { Text(c.label.substringBefore(" ")) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UtilityCategory.entries.drop(3).forEach { c ->
                        FilterChip(
                            selected = selected == c,
                            onClick = { selected = c },
                            label = { Text(c.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amtText,
                    onValueChange = { amtText = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = readText,
                    onValueChange = { readText = it },
                    label = { Text("Reading / Units (${selected.unit.ifBlank { "opt" }})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amtText.toDoubleOrNull()
                if (amt != null && amt > 0) {
                    onSave(selected, amt, readText.toDoubleOrNull(), noteText)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}