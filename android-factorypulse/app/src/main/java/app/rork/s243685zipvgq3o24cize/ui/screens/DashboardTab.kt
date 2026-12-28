package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.DayStats
import app.rork.s243685zipvgq3o24cize.data.ProductionEntry
import app.rork.s243685zipvgq3o24cize.data.last7Days
import app.rork.s243685zipvgq3o24cize.data.statsByDepartment
import app.rork.s243685zipvgq3o24cize.data.statsForRange
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.ui.components.EfficiencyBar
import app.rork.s243685zipvgq3o24cize.ui.components.SectionTitle
import app.rork.s243685zipvgq3o24cize.ui.components.StatCard
import app.rork.s243685zipvgq3o24cize.ui.components.efficiencyColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal fun displayDate(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("d MMM yyyy"))
} catch (_: Exception) {
    iso
}

internal fun displayRange(from: LocalDate, to: LocalDate): String =
    if (from == to) displayDate(from.format(DateTimeFormatter.ISO_LOCAL_DATE))
    else "${displayDate(from.format(DateTimeFormatter.ISO_LOCAL_DATE))} – ${displayDate(to.format(DateTimeFormatter.ISO_LOCAL_DATE))}"

@Composable
internal fun DashboardTab(state: UiState, viewModel: app.rork.s243685zipvgq3o24cize.ui.AppViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var period by rememberSaveable { mutableStateOf("today") } // today | week | month
    var pickedDept by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }

    val today = LocalDate.now()
    val (from, to) = when (period) {
        "week" -> today.minusDays(6) to today
        "month" -> today.minusDays(29) to today
        else -> LocalDate.parse(selectedDate) to LocalDate.parse(selectedDate)
    }
    val fromIso = from.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val toIso = to.format(DateTimeFormatter.ISO_LOCAL_DATE)

    // A supervisor assigned to one department starts scoped to it; managers default to all.
    val effectiveDept = pickedDept ?: state.allowedDepartments.singleOrNull()?.id
    val scoped = state.entries.filter { effectiveDept == null || it.departmentId == effectiveDept }
    val stats = scoped.statsForRange(fromIso, toIso)
    val byDept = scoped.statsByDepartment(fromIso, toIso)
    val hasData = stats.target > 0 || stats.produced > 0
    val deptNames = state.departments.associate { it.id to it.name }
    val deptLabel = effectiveDept?.let { deptNames[it] }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            FilterBar(
                period = period,
                onPeriodChange = { period = it },
                deptId = effectiveDept,
                onDeptChange = { pickedDept = it },
                departments = state.allowedDepartments,
            )
        }
        if (period == "today") {
            item { DateNavRow(date = from, onDateChange = { selectedDate = it.format(DateTimeFormatter.ISO_LOCAL_DATE) }) }
        } else {
            item {
                Text(
                    displayRange(from, to),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (state.hasDemoData) {
            item { DemoNoteCard() }
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        (deptLabel ?: stringResource(R.string.all_departments)) + " · " +
                            stringResource(R.string.overall_efficiency),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "${stats.efficiency}",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text(
                            " %",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    EfficiencyBar(stats.efficiency, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "${stringResource(R.string.produced)} ${stats.produced} · ${stringResource(R.string.target)} ${stats.target}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    )
                }
            }
        }
        item { StatsGrid(stats) }
        if (period == "today") {
            item {
                Card(shape = MaterialTheme.shapes.large) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(R.string.daily_summary),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            stringResource(R.string.daily_summary_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        BigButton(
                            text = stringResource(R.string.share_whatsapp),
                            onClick = {
                                val text = viewModel.dailySummaryText(fromIso)
                                if (text.isEmpty()) {
                                    android.widget.Toast.makeText(
                                        context,
                                        context.getString(R.string.no_data_day),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                                } else {
                                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, text)
                                    }
                                    context.startActivity(android.content.Intent.createChooser(send, null))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        if (effectiveDept == null) {
            item { SectionTitle(stringResource(R.string.department_breakdown)) }
            if (!hasData) {
                item {
                    Text(
                        stringResource(R.string.no_data_day),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(byDept, key = { it.first.id }) { (dept, dayStats) ->
                    DepartmentRow(
                        name = deptNames[dept.id] ?: "—",
                        isDemo = dept.isDemo,
                        stats = dayStats,
                    )
                }
            }
        }
        item { SectionTitle(stringResource(R.string.last_7_days)) }
        item { WeekChart(state.entries, LocalDate.now()) }
    }
}

/** Period + department selector shared by Dashboard and Reports: two dropdowns, always fits. */
@Composable
internal fun FilterBar(
    period: String,
    onPeriodChange: (String) -> Unit,
    deptId: String?,
    onDeptChange: (String?) -> Unit,
    departments: List<app.rork.s243685zipvgq3o24cize.data.Department>,
    showCustom: Boolean = false,
) {
    var periodMenu by remember { mutableStateOf(false) }
    var deptMenu by remember { mutableStateOf(false) }
    val periodLabel = stringResource(
        when (period) {
            "week" -> R.string.period_7d
            "month" -> R.string.period_30d
            "custom" -> R.string.custom_range
            else -> R.string.period_today
        }
    )
    val deptLabel = departments.firstOrNull { it.id == deptId }?.name
        ?: stringResource(R.string.all_departments)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box {
            FilterChip(
                selected = true,
                onClick = { periodMenu = true },
                label = { Text(periodLabel, fontWeight = FontWeight.SemiBold) },
                trailingIcon = {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                },
            )
            DropdownMenu(expanded = periodMenu, onDismissRequest = { periodMenu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.period_today)) },
                    onClick = { onPeriodChange("today"); periodMenu = false },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.period_7d)) },
                    onClick = { onPeriodChange("week"); periodMenu = false },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.period_30d)) },
                    onClick = { onPeriodChange("month"); periodMenu = false },
                )
                if (showCustom) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.custom_range)) },
                        onClick = { onPeriodChange("custom"); periodMenu = false },
                    )
                }
            }
        }
        if (departments.size > 1) {
            Box {
                FilterChip(
                    selected = true,
                    onClick = { deptMenu = true },
                    label = { Text(deptLabel, maxLines = 1, fontWeight = FontWeight.SemiBold) },
                    trailingIcon = {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                )
                DropdownMenu(expanded = deptMenu, onDismissRequest = { deptMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.all_departments)) },
                        onClick = { onDeptChange(null); deptMenu = false },
                    )
                    departments.forEach { dept ->
                        DropdownMenuItem(
                            text = { Text(dept.name) },
                            onClick = { onDeptChange(dept.id); deptMenu = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DateNavRow(date: LocalDate, onDateChange: (LocalDate) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = { onDateChange(date.minusDays(1)) }) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Text(
            displayDate(date.format(DateTimeFormatter.ISO_LOCAL_DATE)),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        IconButton(onClick = { onDateChange(date.plusDays(1)) }) {
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(4.dp))
        FilterChip(
            selected = date == LocalDate.now(),
            onClick = { onDateChange(LocalDate.now()) },
            label = { Text(stringResource(R.string.today)) },
        )
    }
}

@Composable
internal fun StatsGrid(stats: DayStats) {
    // Narrow phones get 2 columns per row so numbers never shrink or wrap.
    BoxWithConstraints {
        val cols = if (maxWidth < 360.dp) 2 else 3
        val cards = listOf(
            Triple(stringResource(R.string.target), stats.target.toString(), null),
            Triple(stringResource(R.string.produced), stats.produced.toString(), null),
            Triple(stringResource(R.string.good_output), stats.good.toString(), androidx.compose.ui.graphics.Color(0xFF2E7D32)),
            Triple(stringResource(R.string.rejections), stats.rejected.toString(), MaterialTheme.colorScheme.error),
            Triple(stringResource(R.string.downtime), "${stats.downtimeMinutes}m", null),
            Triple(stringResource(R.string.pending), stats.pending.toString(), null),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.chunked(cols).forEach { rowCards ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowCards.forEach { (label, value, tint) ->
                        if (tint != null) {
                            StatCard(label, value, Modifier.weight(1f), tint = tint)
                        } else {
                            StatCard(label, value, Modifier.weight(1f))
                        }
                    }
                    if (rowCards.size < cols) Spacer(Modifier.weight((cols - rowCards.size).toFloat()))
                }
            }
        }
    }
}

@Composable
private fun DepartmentRow(name: String, isDemo: Boolean, stats: DayStats) {
    Card(shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
                if (isDemo) {
                    app.rork.s243685zipvgq3o24cize.ui.components.DemoBadge()
                }
                Text(
                    "${stats.efficiency}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = efficiencyColor(stats.efficiency),
                )
            }
            Text(
                "${stringResource(R.string.produced)} ${stats.produced} / ${stats.target}" +
                    " · ${stringResource(R.string.rejections)} ${stats.rejected}" +
                    " · ${stringResource(R.string.pending)} ${stats.pending}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            EfficiencyBar(stats.efficiency, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun WeekChart(entries: List<ProductionEntry>, today: LocalDate) {
    val week = entries.last7Days(today)
    Card(shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                stringResource(R.string.last_7_days),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                week.forEachIndexed { index, day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "${day.efficiency}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (index == week.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((day.efficiency.coerceIn(0, 100) / 100f * 100f + 4f).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    if (index == week.lastIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                ),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            try { LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("d")) } catch (_: Exception) { day.date },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
