package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.Department
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.DemoBadge

@Composable
internal fun DepartmentsTab(state: UiState, viewModel: AppViewModel) {
    var newName by rememberSaveable { mutableStateOf("") }
    var hotPress by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Department?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text(stringResource(R.string.department_name)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = hotPress, onCheckedChange = { hotPress = it })
                Text(stringResource(R.string.hot_press_section), style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = {
                    if (newName.isNotBlank()) {
                        viewModel.addDepartment(newName, hotPress) { }
                        newName = ""
                        hotPress = false
                    }
                },
                modifier = Modifier.height(56.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(stringResource(R.string.add_department), fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }

        if (state.departments.isEmpty()) {
            Text(
                stringResource(R.string.no_departments),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.departments, key = { it.id }) { dept ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Factory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            dept.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (dept.isHotPress) {
                            Text(
                                stringResource(R.string.hot_press),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        if (dept.isDemo) DemoBadge()
                        IconButton(onClick = { confirmDelete = dept }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.remove),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    confirmDelete?.let { dept ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.remove)) },
            text = { Text(stringResource(R.string.remove_department_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteDepartment(dept.id)
                    confirmDelete = null
                }) {
                    Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}
