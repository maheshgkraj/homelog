package com.maheshgkraj.homelog.ui

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Nutrition
import androidx.compose.material.icons.filled.PropaneTank
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.maheshgkraj.homelog.data.AppDatabase
import com.maheshgkraj.homelog.data.MIGRATION_1_2
import com.maheshgkraj.homelog.data.UtilityCategory
import com.maheshgkraj.homelog.data.UtilityEntry
import com.maheshgkraj.homelog.util.AttachmentHelper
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
import kotlin.math.max

data class MonthlyPoint(val label: String, val amount: Double)
data class SmartInsight(val title: String, val detail: String, val isAlert: Boolean)

fun categoryColor(cat: UtilityCategory): Color = when (cat) {
    UtilityCategory.ELECTRICITY -> Color(0xFFF59E0B)
    UtilityCategory.GAS -> Color(0xFFF97316)
    UtilityCategory.HOUSE_RENT -> Color(0xFF8B5CF6)
    UtilityCategory.VEGETABLES -> Color(0xFF22C55E)
    UtilityCategory.FRUITS -> Color(0xFFEC4899)
    UtilityCategory.SCHOOL_FEES -> Color(0xFF3B82F6)
    UtilityCategory.AUTO_FEES -> Color(0xFFEAB308)
    UtilityCategory.FUEL -> Color(0xFF10B981)
    UtilityCategory.TRAVEL -> Color(0xFF14B8A6)
    UtilityCategory.COOKING_STAPLES -> Color(0xFFD97706)
    UtilityCategory.WATER -> Color(0xFF06B6D4)
    UtilityCategory.INTERNET -> Color(0xFF6366F1)
    UtilityCategory.HEALTH -> Color(0xFFEF4444)
    UtilityCategory.HOUSEHOLD -> Color(0xFF0EA5E9)
    UtilityCategory.OTHER -> Color(0xFF64748B)
}

fun categoryIcon(cat: UtilityCategory): ImageVector = when (cat) {
    UtilityCategory.ELECTRICITY -> Icons.Default.Bolt
    UtilityCategory.GAS -> Icons.Default.PropaneTank
    UtilityCategory.HOUSE_RENT -> Icons.Default.Home
    UtilityCategory.VEGETABLES -> Icons.Default.Eco
    UtilityCategory.FRUITS -> Icons.Default.Nutrition
    UtilityCategory.SCHOOL_FEES -> Icons.Default.School
    UtilityCategory.AUTO_FEES -> Icons.Default.DirectionsCar
    UtilityCategory.FUEL -> Icons.Default.LocalGasStation
    UtilityCategory.TRAVEL -> Icons.Default.DirectionsBus
    UtilityCategory.COOKING_STAPLES -> Icons.Default.Restaurant
    UtilityCategory.WATER -> Icons.Default.WaterDrop
    UtilityCategory.INTERNET -> Icons.Default.Wifi
    UtilityCategory.HEALTH -> Icons.Default.Favorite
    UtilityCategory.HOUSEHOLD -> Icons.Default.ReceiptLong
    UtilityCategory.OTHER -> Icons.Default.ReceiptLong
}

fun computeReadingDeltasByEntryId(entries: List<UtilityEntry>): Map<Long, Double> {
    val deltas = mutableMapOf<Long, Double>()
    val byCategory = entries.filter { it.reading != null }.groupBy { it.category }
    byCategory.values.forEach { catEntries ->
        val sorted = catEntries.sortedWith(compareBy<UtilityEntry> { it.dateMillis }.thenBy { it.id })
        for (i in 1 until sorted.size) {
            val prevReading = sorted[i - 1].reading ?: continue
            val currReading = sorted[i].reading ?: continue
            deltas[sorted[i].id] = currReading - prevReading
        }
    }
    return deltas
}

fun forecastEndOfMonthSpend(currentMonthTotal: Double, lastMonthTotal: Double, nowMillis: Long = System.currentTimeMillis()): Double {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val day = max(1, cal.get(Calendar.DAY_OF_MONTH))
    val maxDays = max(28, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
    val progress = day.toDouble() / maxDays.toDouble()
    val paceForecast = if (progress >= 0.25) currentMonthTotal / progress else currentMonthTotal
    return if (lastMonthTotal > 0.0) (paceForecast * 0.65) + (lastMonthTotal * 0.35) else paceForecast
}

fun buildLastSixMonthsSeries(entries: List<UtilityEntry>, nowMillis: Long = System.currentTimeMillis()): List<MonthlyPoint> {
    val fmt = SimpleDateFormat("MMM", Locale.getDefault())
    val result = mutableListOf<MonthlyPoint>()
    for (offset in -5..0) {
        val startCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offset)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = startCal.timeInMillis
        val endMs = (startCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
        val sum = entries.filter { it.dateMillis >= startMs && it.dateMillis < endMs }.sumOf { it.amount }
        result.add(MonthlyPoint(label = fmt.format(Date(startMs)), amount = sum))
    }
    return result
}

fun generateSmartInsights(
    entries: List<UtilityEntry>,
    deltas: Map<Long, Double>,
    monthStartMillis: Long,
    currentMonthTotal: Double,
    lastMonthTotal: Double
): List<SmartInsight> {
    val list = mutableListOf<SmartInsight>()
    val forecast = forecastEndOfMonthSpend(currentMonthTotal, lastMonthTotal)
    if (currentMonthTotal > 0.0) {
        val paceLine = if (lastMonthTotal > 0.0) {
            "Projected end-of-month total is ₹%.0f (last month: ₹%.0f).".format(forecast, lastMonthTotal)
        } else {
            "Projected end-of-month total is ₹%.0f based on current spend pace.".format(forecast)
        }
        list.add(SmartInsight("Month-End Forecast", paceLine, isAlert = false))
    }

    val pastEntries = entries.filter { it.dateMillis < monthStartMillis }
    val monthEntries = entries.filter { it.dateMillis >= monthStartMillis }

    UtilityCategory.entries.forEach { cat ->
        val monthCatSum = monthEntries.filter { it.category == cat.name }.sumOf { it.amount }
        val pastCatEntries = pastEntries.filter { it.category == cat.name }
        if (monthCatSum > 0.0 && pastCatEntries.isNotEmpty()) {
            val avgPast = pastCatEntries.sumOf { it.amount } / pastCatEntries.size.toDouble()
            if (avgPast > 0.0 && monthCatSum > avgPast * 1.20) {
                val pct = (((monthCatSum - avgPast) / avgPast) * 100.0).toInt()
                list.add(
                    SmartInsight(
                        "${cat.label} Spend Spike (+$pct%)",
                        "Current ${cat.label.lowercase()} spend (₹%.0f) is above your typical average (₹%.0f).".format(monthCatSum, avgPast),
                        isAlert = true
                    )
                )
            }
        }
    }

    val monthElecDelta = monthEntries.filter { it.category == UtilityCategory.ELECTRICITY.name }.mapNotNull { deltas[it.id] }.sum()
    if (monthElecDelta >= 180.0) {
        list.add(
            SmartInsight(
                "Electricity Slab & Peak Tip",
                "Logged %.0f kWh usage delta. Shift heavy loads to off-peak hours and reduce standby power to stay in lower tariff slabs.".format(monthElecDelta),
                isAlert = false
            )
        )
    }

    val foodAndStaples = monthEntries.filter {
        it.category == UtilityCategory.VEGETABLES.name || it.category == UtilityCategory.FRUITS.name || it.category == UtilityCategory.COOKING_STAPLES.name
    }.sumOf { it.amount }
    if (foodAndStaples > 0.0) {
        list.add(
            SmartInsight(
                "Market & Cooking Staples Tip",
                "Spent ₹%.0f on vegetables, fruits, and cooking staples this month. Buying seasonal local produce and bulk staples cuts unit cost.".format(foodAndStaples),
                isAlert = false
            )
        )
    }

    if (list.isEmpty()) {
        list.add(
            SmartInsight(
                "Start Logging for Smart Advice",
                "Log bills, vegetables, cooking staples, school/auto fees, or fuel—with receipts or PDFs—for forecasts and savings tips.",
                isAlert = false
            )
        )
    }
    return list
}

class HomeLogViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "homelog.db")
        .addMigrations(MIGRATION_1_2)
        .build()
        .utilityDao()
    private val monthStart = startOfMonthOffsetMillis(0)
    private val prevMonthStart = startOfMonthOffsetMillis(-1)

    val entries: StateFlow<List<UtilityEntry>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingDeltas = entries.map { computeReadingDeltasByEntryId(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val monthlyTotal: StateFlow<Double> = dao.observeMonthlyTotal(monthStart)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val lastMonthTotal = entries.map { all ->
        all.filter { it.dateMillis in prevMonthStart until monthStart }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val sixMonthSeries = entries.map { all -> buildLastSixMonthsSeries(all) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryMonthlyTotals = dao.observeSince(monthStart).map { monthEntries ->
        val totals = UtilityCategory.entries.associateWith { 0.0 }.toMutableMap()
        monthEntries.forEach { e ->
            val cat = runCatching { UtilityCategory.valueOf(e.category) }.getOrDefault(UtilityCategory.OTHER)
            totals[cat] = (totals[cat] ?: 0.0) + e.amount
        }
        totals.toMap()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val lastReadingsByCategory = entries.map { all ->
        all.filter { it.reading != null }
            .groupBy { runCatching { UtilityCategory.valueOf(it.category) }.getOrDefault(UtilityCategory.OTHER) }
            .mapValues { (_, list) -> list.maxByOrNull { it.dateMillis }?.reading }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun saveEntry(
        existingId: Long,
        previousAttachment: String?,
        cat: UtilityCategory,
        amt: Double,
        reading: Double?,
        dateMillis: Long,
        note: String,
        attachmentPath: String?
    ) {
        viewModelScope.launch {
            if (previousAttachment != null && previousAttachment != attachmentPath) {
                AttachmentHelper.deleteAttachment(getApplication(), previousAttachment)
            }
            dao.insert(
                UtilityEntry(
                    id = existingId,
                    category = cat.name,
                    amount = amt,
                    reading = reading,
                    dateMillis = dateMillis,
                    note = note.trim(),
                    attachmentPath = attachmentPath
                )
            )
        }
    }

    fun delete(entry: UtilityEntry) {
        viewModelScope.launch {
            AttachmentHelper.deleteAttachment(getApplication(), entry.attachmentPath)
            dao.delete(entry)
        }
    }

    fun exportCsv(context: Context) {
        val current = entries.value
        if (current.isEmpty()) {
            Toast.makeText(context, "No entries to export", Toast.LENGTH_SHORT).show()
            return
        }
        val res = CsvExporter.shareEntriesCsv(context, current, readingDeltas.value)
        if (res.isFailure) {
            val msg = res.exceptionOrNull()?.message ?: "error"
            Toast.makeText(context, "Export failed: $msg", Toast.LENGTH_LONG).show()
        }
    }

    private fun startOfMonthOffsetMillis(monthOffset: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: HomeLogViewModel) {
    val context = LocalContext.current
    val entries by vm.entries.collectAsState()
    val deltas by vm.readingDeltas.collectAsState()
    val total by vm.monthlyTotal.collectAsState()
    val lastMonthTotal by vm.lastMonthTotal.collectAsState()
    val sixMonthSeries by vm.sixMonthSeries.collectAsState()
    val categoryTotals by vm.categoryMonthlyTotals.collectAsState()
    val lastReadings by vm.lastReadingsByCategory.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf<UtilityCategory?>(null) }
    var editingEntry by remember { mutableStateOf<UtilityEntry?>(null) }
    var showNewDialog by remember { mutableStateOf(false) }

    val monthStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val insights = remember(entries, deltas, total, lastMonthTotal) {
        generateSmartInsights(entries, deltas, monthStart, total, lastMonthTotal)
    }

    val filteredEntries = remember(entries, selectedFilter) {
        val f = selectedFilter
        if (f == null) entries else entries.filter { it.category == f.name }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("HomeLog", fontWeight = FontWeight.Bold)
                        val subtitle = when (selectedTab) {
                            0 -> "Overview & Meters"
                            1 -> "Forecast, Alerts & Savings"
                            else -> "Full Ledger"
                        }
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = { vm.exportCsv(context) }) {
                        Icon(Icons.Default.Share, contentDescription = "Export CSV")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Lightbulb, contentDescription = "Insights") },
                    label = { Text("Insights") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("History") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { pad ->
        when (selectedTab) {
            0 -> HomeOverviewTab(
                modifier = Modifier.fillMaxSize().padding(pad),
                total = total,
                lastMonthTotal = lastMonthTotal,
                categoryTotals = categoryTotals,
                selectedFilter = selectedFilter,
                onSelectFilter = { cat -> selectedFilter = if (selectedFilter == cat) null else cat },
                entries = filteredEntries,
                deltas = deltas,
                onOpenAttachment = { name ->
                    val res = AttachmentHelper.openAttachment(context, name)
                    if (res.isFailure) {
                        val msg = res.exceptionOrNull()?.message ?: "Cannot open file"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onEdit = { editingEntry = it },
                onDelete = { vm.delete(it) }
            )
            1 -> InsightsTab(
                modifier = Modifier.fillMaxSize().padding(pad),
                currentMonthTotal = total,
                forecastTotal = forecastEndOfMonthSpend(total, lastMonthTotal),
                series = sixMonthSeries,
                insights = insights
            )
            else -> HistoryTab(
                modifier = Modifier.fillMaxSize().padding(pad),
                entries = entries,
                deltas = deltas,
                onOpenAttachment = { name ->
                    val res = AttachmentHelper.openAttachment(context, name)
                    if (res.isFailure) {
                        val msg = res.exceptionOrNull()?.message ?: "Cannot open file"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onEdit = { editingEntry = it },
                onDelete = { vm.delete(it) }
            )
        }
    }

    if (showNewDialog || editingEntry != null) {
        EntryEditorDialog(
            initialEntry = editingEntry,
            lastReadings = lastReadings,
            onDismiss = {
                showNewDialog = false
                editingEntry = null
            },
            onSave = { id, prevAttach, cat, amt, r, dateMs, note, attachPath ->
                vm.saveEntry(id, prevAttach, cat, amt, r, dateMs, note, attachPath)
                showNewDialog = false
                editingEntry = null
            }
        )
    }
}

@Composable
private fun HomeOverviewTab(
    modifier: Modifier,
    total: Double,
    lastMonthTotal: Double,
    categoryTotals: Map<UtilityCategory, Double>,
    selectedFilter: UtilityCategory?,
    onSelectFilter: (UtilityCategory) -> Unit,
    entries: List<UtilityEntry>,
    deltas: Map<Long, Double>,
    onOpenAttachment: (String) -> Unit,
    onEdit: (UtilityEntry) -> Unit,
    onDelete: (UtilityEntry) -> Unit
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item { HeroSpendCard(total = total, lastMonthTotal = lastMonthTotal, categoryTotals = categoryTotals) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (selectedFilter != null) {
                    TextButton(onClick = { onSelectFilter(selectedFilter) }) { Text("Clear filter") }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UtilityCategory.entries.forEach { cat ->
                    val isSelected = selectedFilter == cat
                    val accent = categoryColor(cat)
                    val catTotal = categoryTotals[cat] ?: 0.0
                    Surface(
                        modifier = Modifier
                            .width(124.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectFilter(cat) },
                        color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(categoryIcon(cat), contentDescription = cat.label, tint = accent, modifier = Modifier.size(18.dp))
                            }
                            Text(cat.label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("₹%.0f".format(catTotal), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            val heading = if (selectedFilter == null) "Recent Entries" else "${selectedFilter.label} Entries"
            Text(heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        if (entries.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No entries yet", style = MaterialTheme.typography.titleSmall)
                        Text("Tap + to log today or a past day with optional receipt/PDF.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(entries, key = { it.id }) { e ->
                EntryRowCard(
                    entry = e,
                    delta = deltas[e.id],
                    onOpenAttachment = onOpenAttachment,
                    onEdit = { onEdit(e) },
                    onDelete = { onDelete(e) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun HeroSpendCard(total: Double, lastMonthTotal: Double, categoryTotals: Map<UtilityCategory, Double>) {
    val trendText = if (lastMonthTotal > 0.0) {
        val pct = ((total - lastMonthTotal) / lastMonthTotal) * 100.0
        if (pct >= 0.0) "↑ ${"%.0f".format(Locale.US, pct)}% vs last mo" else "↓ ${"%.0f".format(Locale.US, -pct)}% vs last mo"
    } else {
        "Current Month"
    }
    val trendColor = if (lastMonthTotal > 0.0 && total > lastMonthTotal) Color(0xFFFCA5A5) else Color(0xFF6EE7B7)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF0F766E))))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("THIS MONTH SPEND", style = MaterialTheme.typography.labelMedium, color = Color(0xFFCBD5E1))
                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                    Text(trendText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = trendColor)
                }
            }
            Text("₹%.2f".format(total), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = Color.White)
            Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.15f))) {
                if (total > 0.0) {
                    UtilityCategory.entries.forEach { cat ->
                        val amt = categoryTotals[cat] ?: 0.0
                        val frac = (amt / total).toFloat()
                        if (frac > 0.01f) {
                            Box(modifier = Modifier.weight(frac).fillMaxHeight().background(categoryColor(cat)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightsTab(
    modifier: Modifier,
    currentMonthTotal: Double,
    forecastTotal: Double,
    series: List<MonthlyPoint>,
    insights: List<SmartInsight>
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Spent So Far", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹%.0f".format(currentMonthTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Est. Month End", style = MaterialTheme.typography.labelMedium)
                        Text("₹%.0f".format(forecastTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { SixMonthTrendCard(series = series) }
        item {
            Text("Smart Alerts & Savings Tips", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        items(insights) { itemInsight ->
            val container = if (itemInsight.isAlert) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            val icon = if (itemInsight.isAlert) Icons.Default.WarningAmber else Icons.Default.Lightbulb
            val tint = if (itemInsight.isAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = container)) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(icon, contentDescription = itemInsight.title, tint = tint, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(itemInsight.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(itemInsight.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun SixMonthTrendCard(series: List<MonthlyPoint>) {
    val maxVal = max(1.0, series.maxOfOrNull { it.amount } ?: 1.0)
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("6-Month Spend Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Peak: ₹%.0f".format(maxVal), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                val count = series.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = slotWidth * 0.52f
                for (i in 0 until count) {
                    val pt = series.getOrNull(i)
                    val ratio = ((pt?.amount ?: 0.0) / maxVal).toFloat().coerceIn(0f, 1f)
                    val left = i * slotWidth + (slotWidth - barWidth) / 2f
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    val barH = size.height * ratio
                    val top = size.height - barH
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                series.forEach { pt ->
                    Text(
                        text = "${pt.label}\n₹%.0f".format(pt.amount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryTab(
    modifier: Modifier,
    entries: List<UtilityEntry>,
    deltas: Map<Long, Double>,
    onOpenAttachment: (String) -> Unit,
    onEdit: (UtilityEntry) -> Unit,
    onDelete: (UtilityEntry) -> Unit
) {
    LazyColumn(modifier = modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Spacer(Modifier.height(4.dp)) }
        if (entries.isEmpty()) {
            item { Text("No history logged yet.", modifier = Modifier.padding(top = 24.dp), style = MaterialTheme.typography.bodyMedium) }
        } else {
            items(entries, key = { it.id }) { e ->
                EntryRowCard(
                    entry = e,
                    delta = deltas[e.id],
                    onOpenAttachment = onOpenAttachment,
                    onEdit = { onEdit(e) },
                    onDelete = { onDelete(e) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun EntryRowCard(
    entry: UtilityEntry,
    delta: Double?,
    onOpenAttachment: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cat = runCatching { UtilityCategory.valueOf(entry.category) }.getOrDefault(UtilityCategory.OTHER)
    val accent = categoryColor(cat)
    val dt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(entry.dateMillis))
    val unitRate = if (delta != null && delta > 0.0 && entry.amount > 0.0) entry.amount / delta else null

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon(cat), contentDescription = cat.label, tint = accent, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(cat.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = buildString {
                        append(dt)
                        entry.reading?.let { append(" • $it ${cat.unit}".trimEnd()) }
                        delta?.let { d ->
                            val sign = if (d >= 0.0) "+" else ""
                            append(" • $sign${"%.1f".format(Locale.US, d)} ${cat.unit}".trimEnd())
                        }
                        unitRate?.let { rate ->
                            if (cat.unit.isNotBlank()) {
                                append(" • ₹${"%.2f".format(Locale.US, rate)}/${cat.unit}")
                            }
                        }
                        if (entry.note.isNotBlank()) append(" • ${entry.note}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("₹%.0f".format(entry.amount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            entry.attachmentPath?.let { name ->
                IconButton(onClick = { onOpenAttachment(name) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.AttachFile, contentDescription = "View Receipt", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun daysAgoMillis(daysBack: Int): Long {
    return Calendar.getInstance().apply {
        add(Calendar.DAY_OF_MONTH, -daysBack)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun parseDateInputOrNull(input: String, fallbackMillis: Long): Long {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return fallbackMillis
    val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { isLenient = false }
    val parsed = runCatching { fmt.parse(trimmed) }.getOrNull() ?: return fallbackMillis
    return Calendar.getInstance().apply {
        time = parsed
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryEditorDialog(
    initialEntry: UtilityEntry?,
    lastReadings: Map<UtilityCategory, Double?>,
    onDismiss: () -> Unit,
    onSave: (Long, String?, UtilityCategory, Double, Double?, Long, String, String?) -> Unit
) {
    val context = LocalContext.current
    val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val initialCat = remember(initialEntry) {
        initialEntry?.let { runCatching { UtilityCategory.valueOf(it.category) }.getOrDefault(UtilityCategory.OTHER) }
            ?: UtilityCategory.ELECTRICITY
    }
    val initialDateMs = remember(initialEntry) { initialEntry?.dateMillis ?: System.currentTimeMillis() }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var selected by remember(initialEntry) { mutableStateOf(initialCat) }
    var amtText by remember(initialEntry) { mutableStateOf(initialEntry?.let { "%.0f".format(Locale.US, it.amount) } ?: "") }
    var readText by remember(initialEntry) { mutableStateOf(initialEntry?.reading?.toString() ?: "") }
    var dateText by remember(initialEntry) { mutableStateOf(dateFmt.format(Date(initialDateMs))) }
    var noteText by remember(initialEntry) { mutableStateOf(initialEntry?.note ?: "") }
    var attachmentName by remember(initialEntry) { mutableStateOf(initialEntry?.attachmentPath) }
    val lastReading = lastReadings[selected]

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            AttachmentHelper.saveAttachment(context, uri)
                .onSuccess { savedName ->
                    attachmentName = savedName
                    Toast.makeText(context, "Receipt attached", Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    Toast.makeText(context, "Failed to attach: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialEntry == null) "New Entry" else "Edit Entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selected.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        UtilityCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label) },
                                onClick = {
                                    selected = cat
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = { dateText = dateFmt.format(Date(daysAgoMillis(0))) },
                        label = { Text("Today") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { dateText = dateFmt.format(Date(daysAgoMillis(1))) },
                        label = { Text("Yesterday") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { dateText = dateFmt.format(Date(daysAgoMillis(2))) },
                        label = { Text("-2d") }
                    )
                }
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date (dd/MM/yyyy - past days ok)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (lastReading != null && selected.unit.isNotBlank()) {
                    Text("Last reading: $lastReading ${selected.unit}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
                    label = { Text("Note (e.g. oil, atta, auto, school)") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { pickerLauncher.launch(arrayOf("image/*", "application/pdf")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        val labelText = if (attachmentName == null) "Attach Receipt / PDF" else "Replace (${if (attachmentName!!.endsWith(".pdf")) "PDF" else "IMG"})"
                        Text(labelText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (attachmentName != null) {
                        IconButton(onClick = { attachmentName = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove Attachment")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amtText.toDoubleOrNull()
                if (amt != null && amt > 0) {
                    val resolvedDate = parseDateInputOrNull(dateText, initialDateMs)
                    onSave(initialEntry?.id ?: 0L, initialEntry?.attachmentPath, selected, amt, readText.toDoubleOrNull(), resolvedDate, noteText, attachmentName)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
