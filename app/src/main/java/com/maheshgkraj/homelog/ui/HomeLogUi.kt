package com.maheshgkraj.homelog.ui
import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*; import androidx.compose.material.icons.Icons; import androidx.compose.material.icons.filled.*; import androidx.compose.material3.*
import androidx.compose.runtime.*; import androidx.compose.ui.Alignment; import androidx.compose.ui.Modifier; import androidx.compose.ui.text.input.KeyboardType; import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions; import androidx.lifecycle.*; import androidx.room.Room
import com.maheshgkraj.homelog.data.*; import kotlinx.coroutines.flow.*; import kotlinx.coroutines.launch
import java.text.SimpleDateFormat; import java.util.*
class HomeLogViewModel(app: Application) : AndroidViewModel(app) {
  private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "homelog.db").build().utilityDao()
  val entries: StateFlow<List<UtilityEntry>> = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
  val monthlyTotal: StateFlow<Double> = dao.observeMonthlyTotal(Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
  fun add(cat: UtilityCategory, amt: Double, reading: Double?, note: String) = viewModelScope.launch { dao.insert(UtilityEntry(category = cat.name, amount = amt, reading = reading, note = note.trim())) }
  fun delete(entry: UtilityEntry) = viewModelScope.launch { dao.delete(entry) }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: HomeLogViewModel) {
  val entries by vm.entries.collectAsState(); val total by vm.monthlyTotal.collectAsState(); var showAdd by remember { mutableStateOf(false) }
  Scaffold(topBar = { TopAppBar(title = { Text("HomeLog") }) }, floatingActionButton = { FloatingActionButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, contentDescription = "Add") } }) { pad ->
    Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("This Month", style = MaterialTheme.typography.labelLarge); Text("₹%.2f".format(total), style = MaterialTheme.typography.headlineMedium) } }
      LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(entries, key = { it.id }) { e ->
          val cat = runCatching { UtilityCategory.valueOf(e.category) }.getOrDefault(UtilityCategory.OTHER)
          val dt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(e.dateMillis))
          Card(Modifier.fillMaxWidth()) { Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(cat.label, style = MaterialTheme.typography.titleMedium); Text(buildString { append(dt); e.reading?.let { append(" • $it ${cat.unit}") }; if (e.note.isNotBlank()) append(" • ${e.note}") }, style = MaterialTheme.typography.bodySmall) }
            Row(verticalAlignment = Alignment.CenterVertically) { Text("₹%.0f".format(e.amount), style = MaterialTheme.typography.titleMedium); IconButton(onClick = { vm.delete(e) }) { Icon(Icons.Default.Delete, contentDescription = "Delete") } }
          } }
        }
      }
    }
  }
  if (showAdd) AddEntryDialog(onDismiss = { showAdd = false }) { cat, amt, r, note -> vm.add(cat, amt, r, note); showAdd = false }
}
@Composable
fun AddEntryDialog(onDismiss: () -> Unit, onSave: (UtilityCategory, Double, Double?, String) -> Unit) {
  var selected by remember { mutableStateOf(UtilityCategory.ELECTRICITY) }; var amtText by remember { mutableStateOf("") }; var readText by remember { mutableStateOf("") }; var noteText by remember { mutableStateOf("") }
  AlertDialog(onDismissRequest = onDismiss, title = { Text("New Utility Entry") }, text = {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { UtilityCategory.entries.take(3).forEach { c -> FilterChip(selected = selected == c, onClick = { selected = c }, label = { Text(c.label.substringBefore(" ")) }) } }
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { UtilityCategory.entries.drop(3).forEach { c -> FilterChip(selected = selected == c, onClick = { selected = c }, label = { Text(c.label) }) } }
      OutlinedTextField(value = amtText, onValueChange = { amtText = it }, label = { Text("Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
      OutlinedTextField(value = readText, onValueChange = { readText = it }, label = { Text("Reading / Units (${selected.unit.ifBlank { "opt" }})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
      OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Note") }, singleLine = true)
    }
  }, confirmButton = { TextButton(onClick = { val amt = amtText.toDoubleOrNull(); if (amt != null && amt > 0) onSave(selected, amt, readText.toDoubleOrNull(), noteText) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
