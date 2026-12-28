package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.ProductionEntry
import app.rork.s243685zipvgq3o24cize.data.statsForDate
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.ui.components.DemoBadge
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private data class MainTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val iconSelected: ImageVector,
)

@Composable
fun MainScreen(state: UiState, viewModel: AppViewModel, onLanguageChanged: () -> Unit) {
    val isOwner = state.isOwner
    val tabs = rememberTabs(isOwner)
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val sel = selectedIndex.coerceIn(0, tabs.size - 1)
    var showEntry by rememberSaveable { mutableStateOf(false) }
    var detailClientId by rememberSaveable { mutableStateOf<String?>(null) }
    var previewActive by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(selectedIndex) { previewActive = false }

    if (showEntry) {
        BackHandler { showEntry = false }
        NewEntryScreen(state = state, viewModel = viewModel, onDone = { createdClientId ->
            showEntry = false
            if (createdClientId != null) detailClientId = createdClientId
        })
        return
    }

    detailClientId?.let { clientId ->
        BackHandler { detailClientId = null }
        EntryDetailScreen(state = state, viewModel = viewModel, entryClientId = clientId, onDone = { detailClientId = null })
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = sel == index,
                        onClick = { selectedIndex = index },
                        icon = {
                            Icon(
                                if (sel == index) tab.iconSelected else tab.icon,
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (tabs[sel].route != "settings" && tabs[sel].route != "inventory" && !previewActive && state.departments.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showEntry = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.new_entry), fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (tabs[sel].route) {
                "home" -> HomeTab(state = state, onNewEntry = { showEntry = true }, onOpenEntry = { detailClientId = it })
                "inventory" -> InventoryTab(state = state, viewModel = viewModel, onPreviewActive = { previewActive = it })
                "dashboard" -> DashboardTab(state = state, viewModel = viewModel)
                "reports" -> ReportsTab(state = state, viewModel = viewModel, onOpenEntry = { detailClientId = it }, onPreviewActive = { previewActive = it })
                "departments" -> DepartmentsTab(state = state, viewModel = viewModel)
                "settings" -> SettingsTab(state = state, viewModel = viewModel, onLanguageChanged = onLanguageChanged)
            }
        }
    }
}

private fun rememberTabs(isOwner: Boolean): List<MainTab> = if (isOwner) listOf(
    MainTab("dashboard", R.string.tab_dashboard, Icons.Outlined.SpaceDashboard, Icons.Filled.SpaceDashboard),
    MainTab("inventory", R.string.tab_inventory, Icons.Outlined.Inventory2, Icons.Filled.Inventory2),
    MainTab("reports", R.string.tab_reports, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
    MainTab("departments", R.string.tab_departments, Icons.Outlined.Factory, Icons.Filled.Factory),
    MainTab("settings", R.string.tab_settings, Icons.Outlined.Settings, Icons.Filled.Settings),
) else listOf(
    MainTab("home", R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home),
    MainTab("dashboard", R.string.tab_dashboard, Icons.Outlined.SpaceDashboard, Icons.Filled.SpaceDashboard),
    MainTab("inventory", R.string.tab_inventory, Icons.Outlined.Inventory2, Icons.Filled.Inventory2),
    MainTab("reports", R.string.tab_reports, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
    MainTab("settings", R.string.tab_settings, Icons.Outlined.Settings, Icons.Filled.Settings),
)

@Composable
internal fun HomeTab(state: UiState, onNewEntry: () -> Unit, onOpenEntry: (String) -> Unit) {
    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    val stats = state.entries.statsForDate(today)
    val firstName = state.profile?.fullName?.trim()?.split(" ")?.firstOrNull() ?: ""
    val deptNames = state.departments.associate { it.id to it.name }
    val recent = state.entries.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    stringResource(R.string.greeting_hello, firstName),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                state.factory?.name?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (state.hasDemoData) {
            item { DemoNoteCard() }
        }
        item {
            BigButton(
                text = stringResource(R.string.new_entry),
                onClick = onNewEntry,
                icon = Icons.Filled.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
            )
        }
        item {
            Text(
                stringResource(R.string.quick_stats_today),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        item { StatsGrid(stats) }
        if (recent.isNotEmpty()) {
            item {
                Text(
                    stringResource(R.string.recent_entries),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(recent, key = { it.clientId.ifEmpty { it.id ?: "" } }) { entry ->
                EntryRow(
                    entry = entry,
                    deptName = deptNames[entry.departmentId] ?: "",
                    isPending = entry.clientId in state.pendingIds,
                    showDate = true,
                    onClick = { onOpenEntry(entry.clientId) },
                )
            }
        }
    }
}

@Composable
internal fun DemoNoteCard() {
    androidx.compose.material3.Card(
        shape = MaterialTheme.shapes.medium,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DemoBadge()
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.demo_data_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}
